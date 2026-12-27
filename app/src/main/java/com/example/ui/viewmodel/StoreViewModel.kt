package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.StoreConfig
import com.example.data.local.InstalledAppEntity
import com.example.data.local.LdpDatabase
import com.example.data.local.PreferencesManager
import com.example.data.model.AppCategory
import com.example.data.model.AppDownloadState
import com.example.data.model.AppReview
import com.example.data.model.AppType
import com.example.data.model.InstallPhase
import com.example.data.model.InstalledDeviceInfo
import com.example.data.model.LibraryTab
import com.example.data.model.RatingFilter
import com.example.data.model.RemoteSyncStatus
import com.example.data.model.SortOption
import com.example.data.model.StoreApp
import com.example.data.model.StorePreferences
import com.example.data.repository.InstalledAppChecker
import com.example.data.repository.RemoteFeedClient
import com.example.data.repository.StoreRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import kotlin.math.roundToInt

@Immutable
data class StoreUiState(
    val apps: List<StoreApp> = emptyList(),
    val downloadStates: Map<String, AppDownloadState> = emptyMap(),
    val userReviews: Map<String, List<AppReview>> = emptyMap(),
    val searchHistory: List<String> = emptyList(),
    val preferences: StorePreferences = StorePreferences(),
    val searchQuery: String = "",
    val ratingFilter: RatingFilter = RatingFilter.ALL,
    val sortOption: SortOption = SortOption.NEWEST,
    val selectedType: AppType = AppType.APP,
    val selectedCategory: AppCategory? = null,
    val selectedLibraryTab: LibraryTab = LibraryTab.DOWNLOADING,
    val syncStatus: RemoteSyncStatus = RemoteSyncStatus.Idle,
    val isRefreshing: Boolean = false,
    val isAdminUnlocked: Boolean = false,
    val adminFailedAttempts: Int = 0,
    val adminLockoutRemainingSec: Int = 0,
    val officialFeedConfigured: Boolean = StoreConfig.isValidConfiguredFeedUrl(StoreConfig.DEFAULT_STORE_FEED_URL),
    val toastMessage: String? = null
) {
    val featuredBanners: List<StoreApp>
        get() = apps.filter { it.isFeaturedBanner }

    val activeDownloads: List<StoreApp>
        get() = apps.filter {
            val phase = downloadStates[it.id]?.phase
            phase == InstallPhase.DOWNLOADING || phase == InstallPhase.PAUSED || phase == InstallPhase.DOWNLOADED
        }

    val updatesAvailable: List<StoreApp>
        get() = apps.filter { downloadStates[it.id]?.phase == InstallPhase.UPDATE_AVAILABLE }

    val installedApps: List<StoreApp>
        get() = apps.filter {
            val phase = downloadStates[it.id]?.phase
            phase == InstallPhase.INSTALLED || phase == InstallPhase.UPDATE_AVAILABLE
        }

    val totalInstalledCount: Int get() = installedApps.size
    val totalUserReviewsCount: Int get() = userReviews.values.sumOf { it.size }

    fun displayRating(app: StoreApp): Float? {
        val list = userReviews[app.id].orEmpty()
        if (list.isEmpty()) return null
        return list.map { it.rating }.average().toFloat().coerceIn(1f, 5f)
    }

    fun totalReviews(app: StoreApp): Int = userReviews[app.id]?.size ?: 0
    fun reviewsFor(app: StoreApp): List<AppReview> = userReviews[app.id].orEmpty()

    val searchResults: List<StoreApp>
        get() {
            val q = searchQuery.trim().lowercase()
            return apps.filter { app ->
                val matchesQuery = q.isEmpty() ||
                    app.name.lowercase().contains(q) ||
                    app.developer.lowercase().contains(q) ||
                    app.packageName.lowercase().contains(q) ||
                    app.category.labelVi.lowercase().contains(q) ||
                    app.description.lowercase().contains(q)
                val rating = displayRating(app) ?: 0f
                val matchesRating = ratingFilter == RatingFilter.ALL || rating >= ratingFilter.minRating
                matchesQuery && matchesRating
            }.let { filtered ->
                when (sortOption) {
                    SortOption.NEWEST -> filtered.sortedByDescending { it.updatedAt }
                    SortOption.NAME_ASC -> filtered.sortedBy { it.name.lowercase() }
                    SortOption.TOP_RATED -> filtered.sortedByDescending { displayRating(it) ?: 0f }
                }
            }
        }
}

private data class TransientControls(
    val searchQuery: String = "",
    val ratingFilter: RatingFilter = RatingFilter.ALL,
    val sortOption: SortOption = SortOption.NEWEST,
    val selectedType: AppType = AppType.APP,
    val selectedCategory: AppCategory? = null,
    val selectedLibraryTab: LibraryTab = LibraryTab.DOWNLOADING,
    val syncStatus: RemoteSyncStatus = RemoteSyncStatus.Idle,
    val isRefreshing: Boolean = false,
    val isAdminUnlocked: Boolean = false,
    val adminFailedAttempts: Int = 0,
    val adminLockoutRemainingSec: Int = 0,
    val toastMessage: String? = null
)

class StoreViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: StoreRepository
    private val feedClient = RemoteFeedClient(application)
    private val installedChecker = InstalledAppChecker(application)
    private val activeDownloadJobs = mutableMapOf<String, Job>()
    private val transientDownloads = MutableStateFlow<Map<String, AppDownloadState>>(emptyMap())
    private val deviceInstalledFlow = MutableStateFlow<Map<String, InstalledDeviceInfo>>(emptyMap())
    private val controls = MutableStateFlow(TransientControls())
    private var toastJob: Job? = null
    private var syncJob: Job? = null
    private var lockoutJob: Job? = null
    private var adminLockoutUntilMillis: Long = 0L

    val uiState: StateFlow<StoreUiState>

    init {
        val db = LdpDatabase.getInstance(application)
        val prefs = PreferencesManager(application)
        repository = StoreRepository(db.storeDao(), prefs)

        viewModelScope.launch {
            repository.ensureCleanV2State()
            // Re-scan PackageManager whenever the Room app catalog updates
            repository.appsFlow.collect { apps ->
                deviceInstalledFlow.value = installedChecker.checkInstalledVersions(apps)
            }
        }

        // Auto-sync from official GitHub feed URL on startup (never crash if unconfigured)
        viewModelScope.launch {
            val startupUrl = StoreConfig.DEFAULT_STORE_FEED_URL.trim()
            if (StoreConfig.isValidConfiguredFeedUrl(startupUrl)) {
                syncRemoteFeed(urlOverride = startupUrl, manualTrigger = false)
            }
        }

        val combinedDb = combine(
            repository.appsFlow,
            repository.installedAppsFlow,
            repository.userReviewsFlow,
            repository.searchHistoryFlow,
            repository.preferencesFlow
        ) { apps, installedMap, reviews, history, preferences ->
            DbSnapshot(apps, installedMap, reviews, history, preferences)
        }

        uiState = combine(
            combinedDb,
            transientDownloads,
            deviceInstalledFlow,
            controls
        ) { dbSnap, activeMap, deviceMap, ctrl ->
            val mergedStates = dbSnap.apps.associate { app ->
                val active = activeMap[app.id]
                val deviceInfo = deviceMap[app.id]
                val entity = dbSnap.installedMap[app.id]

                val state = if (active != null) {
                    active.copy(
                        installedVersionCode = deviceInfo?.versionCode,
                        isDetectedOnDevice = deviceInfo != null
                    )
                } else {
                    when {
                        // Real PackageManager detection takes top priority
                        deviceInfo != null && app.versionCode.toLong() > deviceInfo.versionCode -> {
                            AppDownloadState(
                                phase = InstallPhase.UPDATE_AVAILABLE,
                                totalMb = app.sizeMb,
                                installedVersion = deviceInfo.versionName,
                                installedVersionCode = deviceInfo.versionCode,
                                isDetectedOnDevice = true
                            )
                        }
                        deviceInfo != null -> {
                            AppDownloadState(
                                phase = InstallPhase.INSTALLED,
                                progress = 1f,
                                downloadedMb = app.sizeMb,
                                totalMb = app.sizeMb,
                                installedVersion = deviceInfo.versionName,
                                installedVersionCode = deviceInfo.versionCode,
                                isDetectedOnDevice = true
                            )
                        }
                        // Fallback to manual Room record when not physically installed
                        entity != null && entity.hasUpdate -> {
                            AppDownloadState(
                                phase = InstallPhase.UPDATE_AVAILABLE,
                                totalMb = app.sizeMb,
                                installedVersion = entity.installedVersion
                            )
                        }
                        entity != null -> {
                            AppDownloadState(
                                phase = InstallPhase.INSTALLED,
                                progress = 1f,
                                downloadedMb = app.sizeMb,
                                totalMb = app.sizeMb,
                                installedVersion = entity.installedVersion
                            )
                        }
                        else -> AppDownloadState(
                            phase = InstallPhase.NOT_INSTALLED,
                            totalMb = app.sizeMb
                        )
                    }
                }
                app.id to state
            }

            StoreUiState(
                apps = dbSnap.apps,
                downloadStates = mergedStates,
                userReviews = dbSnap.reviews,
                searchHistory = dbSnap.history,
                preferences = dbSnap.preferences,
                searchQuery = ctrl.searchQuery,
                ratingFilter = ctrl.ratingFilter,
                sortOption = ctrl.sortOption,
                selectedType = ctrl.selectedType,
                selectedCategory = ctrl.selectedCategory,
                selectedLibraryTab = ctrl.selectedLibraryTab,
                syncStatus = ctrl.syncStatus,
                isRefreshing = ctrl.isRefreshing,
                isAdminUnlocked = StoreConfig.ENABLE_ADMIN_MODE && ctrl.isAdminUnlocked,
                adminFailedAttempts = ctrl.adminFailedAttempts,
                adminLockoutRemainingSec = ctrl.adminLockoutRemainingSec,
                officialFeedConfigured = StoreConfig.isValidConfiguredFeedUrl(StoreConfig.DEFAULT_STORE_FEED_URL),
                toastMessage = ctrl.toastMessage
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = StoreUiState()
        )
    }

    private val isAdminActive: Boolean
        get() = StoreConfig.ENABLE_ADMIN_MODE && controls.value.isAdminUnlocked

    fun unlockAdminWithPin(candidatePin: String): Boolean {
        if (!StoreConfig.ENABLE_ADMIN_MODE) return false

        val now = System.currentTimeMillis()
        if (adminLockoutUntilMillis > now) {
            return false
        }

        return if (StoreConfig.verifyAdminPin(candidatePin)) {
            lockoutJob?.cancel()
            adminLockoutUntilMillis = 0L
            controls.update {
                it.copy(
                    isAdminUnlocked = true,
                    adminFailedAttempts = 0,
                    adminLockoutRemainingSec = 0
                )
            }
            showToast("Đã mở khóa chế độ Quản trị viên")
            true
        } else {
            val nextFailures = controls.value.adminFailedAttempts + 1
            if (nextFailures >= StoreConfig.ADMIN_MAX_FAILED_ATTEMPTS) {
                adminLockoutUntilMillis = now + (StoreConfig.ADMIN_LOCKOUT_SECONDS * 1000L)
                controls.update {
                    it.copy(
                        adminFailedAttempts = nextFailures,
                        adminLockoutRemainingSec = StoreConfig.ADMIN_LOCKOUT_SECONDS
                    )
                }
                startAdminLockoutCountdown()
            } else {
                controls.update { it.copy(adminFailedAttempts = nextFailures) }
            }
            false
        }
    }

    private fun startAdminLockoutCountdown() {
        lockoutJob?.cancel()
        lockoutJob = viewModelScope.launch {
            while (isActive) {
                val remainingMs = adminLockoutUntilMillis - System.currentTimeMillis()
                if (remainingMs <= 0L) {
                    adminLockoutUntilMillis = 0L
                    controls.update {
                        it.copy(
                            adminFailedAttempts = 0,
                            adminLockoutRemainingSec = 0
                        )
                    }
                    break
                }
                val sec = ((remainingMs + 999L) / 1000L).toInt()
                controls.update { it.copy(adminLockoutRemainingSec = sec) }
                delay(500L)
            }
        }
    }

    fun lockAdmin() {
        controls.update { it.copy(isAdminUnlocked = false) }
        showToast("Đã khóa quyền Quản trị viên")
    }

    fun setRemoteFeedUrl(url: String) {
        if (!isAdminActive) return
        viewModelScope.launch {
            repository.setRemoteFeedUrl(url.trim())
        }
    }

    private suspend fun resolveEffectiveFeedUrl(urlOverride: String?): String {
        return if (isAdminActive) {
            (urlOverride ?: repository.preferencesFlow.first().remoteFeedUrl
                .ifBlank { StoreConfig.DEFAULT_STORE_FEED_URL }).trim()
        } else {
            StoreConfig.DEFAULT_STORE_FEED_URL.trim()
        }
    }

    fun syncRemoteFeed(urlOverride: String? = null, manualTrigger: Boolean = true) {
        if (syncJob?.isActive == true) return
        syncJob = viewModelScope.launch {
            val adminMode = isAdminActive
            val targetUrl = resolveEffectiveFeedUrl(urlOverride)
            if (adminMode && urlOverride != null) {
                repository.setRemoteFeedUrl(targetUrl)
            }
            if (!StoreConfig.isValidConfiguredFeedUrl(targetUrl)) {
                controls.update { it.copy(syncStatus = RemoteSyncStatus.Idle, isRefreshing = false) }
                if (manualTrigger) {
                    showToast(
                        if (adminMode) "Chưa nhập URL kho ứng dụng (JSON) hợp lệ"
                        else "Kho ứng dụng đang chờ chủ cửa hàng cập nhật nguồn dữ liệu"
                    )
                }
                return@launch
            }

            controls.update { it.copy(syncStatus = RemoteSyncStatus.Syncing) }
            val fetchResult = feedClient.fetchFeedJson(targetUrl)
            fetchResult.fold(
                onSuccess = { json ->
                    // In read-only user mode, prune stale apps so only the owner's official feed shows
                    val mergeResult = repository.syncRemoteFeedJson(json, pruneMissing = !adminMode)
                    mergeResult.fold(
                        onSuccess = { summary ->
                            val latestApps = repository.appsFlow.first()
                            deviceInstalledFlow.value = installedChecker.checkInstalledVersions(latestApps)
                            controls.update {
                                it.copy(
                                    syncStatus = RemoteSyncStatus.Success(
                                        addedCount = summary.addedCount,
                                        updatedCount = summary.updatedCount,
                                        totalRemote = summary.totalRemote,
                                        timestamp = System.currentTimeMillis()
                                    ),
                                    isRefreshing = false
                                )
                            }
                            if (manualTrigger) {
                                showToast("Đã đồng bộ ${summary.totalRemote} ứng dụng (${summary.addedCount} mới, ${summary.updatedCount} cập nhật)")
                            }
                        },
                        onFailure = { err ->
                            val msg = "Lỗi đọc JSON: ${err.localizedMessage ?: "Định dạng không hợp lệ"}"
                            controls.update { it.copy(syncStatus = RemoteSyncStatus.Error(msg), isRefreshing = false) }
                            if (manualTrigger) showToast(msg)
                        }
                    )
                },
                onFailure = { err ->
                    val msg = err.localizedMessage ?: "Không thể tải danh sách từ xa — giữ nguyên dữ liệu offline"
                    controls.update { it.copy(syncStatus = RemoteSyncStatus.Error(msg), isRefreshing = false) }
                    if (manualTrigger) showToast(msg)
                }
            )
        }
    }

    /**
     * Pull-to-refresh handler for Discover & Library tabs:
     * Re-scans real installed apps via PackageManager and syncs the official remote feed if configured.
     */
    fun refreshStore() {
        viewModelScope.launch {
            controls.update { it.copy(isRefreshing = true) }
            val currentApps = repository.appsFlow.first()
            deviceInstalledFlow.value = installedChecker.checkInstalledVersions(currentApps)

            val effectiveUrl = resolveEffectiveFeedUrl(null)
            if (StoreConfig.isValidConfiguredFeedUrl(effectiveUrl)) {
                syncRemoteFeed(urlOverride = effectiveUrl, manualTrigger = true)
            } else {
                delay(350L)
                controls.update { it.copy(isRefreshing = false) }
                showToast("Kho ứng dụng đang chờ chủ cửa hàng cập nhật nguồn dữ liệu")
            }
        }
    }

    fun startRealDownload(app: StoreApp) {
        val urlStr = app.downloadUrl.trim()
        if (urlStr.isEmpty()) {
            showToast("Chưa có liên kết tải APK")
            return
        }
        if (!urlStr.startsWith("http://") && !urlStr.startsWith("https://")) {
            showToast("Liên kết tải không hợp lệ (cần bắt đầu bằng https:// hoặc http://)")
            return
        }
        if (activeDownloadJobs[app.id]?.isActive == true) return

        transientDownloads.update { map ->
            map + (
                app.id to AppDownloadState(
                    phase = InstallPhase.DOWNLOADING,
                    progress = 0f,
                    speedLabel = "Đang kết nối…",
                    downloadedMb = 0f,
                    totalMb = app.sizeMb
                )
            )
        }

        val job = viewModelScope.launch(Dispatchers.IO) {
            var connection: HttpURLConnection? = null
            try {
                val url = URL(urlStr)
                connection = (url.openConnection() as HttpURLConnection).apply {
                    connectTimeout = 10_000
                    readTimeout = 15_000
                    instanceFollowRedirects = true
                    requestMethod = "GET"
                }
                val code = connection.responseCode
                if (code !in 200..299) {
                    throw IllegalStateException("HTTP $code")
                }
                val totalBytes = connection.contentLengthLong.coerceAtLeast(0L)
                val totalMb = if (totalBytes > 0L) totalBytes / (1024f * 1024f) else app.sizeMb
                val downloadsDir = File(getApplication<Application>().cacheDir, "downloads").apply { mkdirs() }
                val safeName = app.packageName.ifBlank { app.id }.replace(Regex("[^a-zA-Z0-9._-]"), "_")
                val destFile = File(downloadsDir, "$safeName.apk")

                var readBytes = 0L
                val startTime = System.currentTimeMillis()
                var lastEmit = 0L

                connection.inputStream.use { input ->
                    destFile.outputStream().use { output ->
                        val buffer = ByteArray(16 * 1024)
                        while (isActive) {
                            val count = input.read(buffer)
                            if (count == -1) break
                            output.write(buffer, 0, count)
                            readBytes += count

                            val now = System.currentTimeMillis()
                            if (now - lastEmit >= 120L) {
                                lastEmit = now
                                val elapsedSec = ((now - startTime).coerceAtLeast(100L)) / 1000f
                                val mbDone = readBytes / (1024f * 1024f)
                                val speedMb = mbDone / elapsedSec
                                val progress = if (totalBytes > 0L) {
                                    (readBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
                                } else 0f
                                transientDownloads.update { map ->
                                    map + (
                                        app.id to AppDownloadState(
                                            phase = InstallPhase.DOWNLOADING,
                                            progress = progress,
                                            speedLabel = String.format(Locale.US, "%.2f MB/s", speedMb),
                                            downloadedMb = mbDone,
                                            totalMb = totalMb
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                if (!isActive) {
                    destFile.delete()
                    return@launch
                }

                val finalMb = readBytes / (1024f * 1024f)
                repository.markInstalled(app.id, app.version)
                transientDownloads.update { map ->
                    map + (
                        app.id to AppDownloadState(
                            phase = InstallPhase.DOWNLOADED,
                            progress = 1f,
                            downloadedMb = finalMb,
                            totalMb = finalMb,
                            downloadedFilePath = destFile.absolutePath,
                            installedVersion = app.version
                        )
                    )
                }
                showToast("Đã tải xong ${app.name} (${formatMb(finalMb)})")
            } catch (_: Exception) {
                transientDownloads.update { map -> map - app.id }
                showToast("Không tải được trực tiếp — hãy mở liên kết trong trình duyệt")
            } finally {
                connection?.disconnect()
                activeDownloadJobs.remove(app.id)
            }
        }
        activeDownloadJobs[app.id] = job
    }

    fun cancelDownload(appId: String) {
        activeDownloadJobs[appId]?.cancel()
        activeDownloadJobs.remove(appId)
        transientDownloads.update { map -> map - appId }
    }

    fun openDownloadUrlInBrowser(context: Context, app: StoreApp) {
        val urlStr = app.downloadUrl.trim()
        if (urlStr.isEmpty()) {
            showToast("Chưa có liên kết tải APK")
            return
        }
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(urlStr)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.onFailure {
            showToast("Không thể mở liên kết tải")
        }
    }

    fun markAppInstalled(app: StoreApp) {
        viewModelScope.launch {
            repository.markInstalled(app.id, app.version)
            transientDownloads.update { it - app.id }
            showToast("Đã đánh dấu cài đặt ${app.name}")
        }
    }

    fun uninstallApp(app: StoreApp) {
        cancelDownload(app.id)
        viewModelScope.launch {
            repository.uninstall(app.id)
            showToast("Đã gỡ ${app.name} khỏi Thư viện")
        }
    }

    fun saveApp(app: StoreApp, isEditing: Boolean) {
        if (!isAdminActive) return
        viewModelScope.launch {
            repository.saveApp(app)
            showToast(if (isEditing) "Đã cập nhật ${app.name}" else "Đã thêm ${app.name} vào LDP STORE")
        }
    }

    fun updateAppVersion(
        app: StoreApp,
        newVersion: String,
        newVersionCode: Int,
        newSizeMb: Float,
        newDownloadUrl: String,
        newWhatsNew: String
    ) {
        if (!isAdminActive) return
        viewModelScope.launch {
            repository.updateAppVersion(app.id, newVersion, newVersionCode, newSizeMb, newDownloadUrl, newWhatsNew)
            showToast("Đã phát hành $newVersion (code $newVersionCode) cho ${app.name}")
        }
    }

    fun deleteApp(app: StoreApp) {
        if (!isAdminActive) return
        cancelDownload(app.id)
        viewModelScope.launch {
            repository.deleteApp(app.id)
            showToast("Đã xóa ${app.name} khỏi kho ứng dụng")
        }
    }

    suspend fun copyImageUri(context: Context, uri: Uri): String? {
        if (!isAdminActive) return null
        return repository.copyPickedImageToInternal(context, uri)
    }

    fun exportJsonToUri(context: Context, uri: Uri) {
        if (!isAdminActive) return
        viewModelScope.launch {
            runCatching {
                val json = repository.exportAppsToJson()
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    } ?: error("Không mở được tệp để ghi")
                }
            }.onSuccess {
                showToast("Đã xuất danh sách ứng dụng ra tệp JSON")
            }.onFailure {
                showToast("Xuất JSON thất bại: ${it.localizedMessage ?: "Lỗi ghi tệp"}")
            }
        }
    }

    fun importJsonFromUri(context: Context, uri: Uri) {
        if (!isAdminActive) return
        viewModelScope.launch {
            val raw = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                }.getOrNull()
            }
            if (raw.isNullOrBlank()) {
                showToast("Không đọc được nội dung tệp JSON")
                return@launch
            }
            val result = repository.importAppsFromJson(raw)
            result.onSuccess { count ->
                showToast(
                    if (count > 0) "Đã nhập $count ứng dụng từ JSON"
                    else "Tệp JSON không có ứng dụng hợp lệ"
                )
            }.onFailure {
                showToast("Tệp JSON không đúng định dạng")
            }
        }
    }

    fun submitReview(appId: String, author: String, rating: Int, comment: String) {
        if (comment.isBlank()) return
        viewModelScope.launch {
            repository.submitReview(appId, author, rating, comment)
            showToast("Cảm ơn bạn đã gửi đánh giá!")
        }
    }

    fun updateSearchQuery(query: String) {
        controls.update { it.copy(searchQuery = query) }
    }

    fun commitSearchHistory(query: String) {
        viewModelScope.launch { repository.addSearchQuery(query) }
    }

    fun deleteSearchHistoryItem(query: String) {
        viewModelScope.launch { repository.deleteSearchQuery(query) }
    }

    fun clearSearchHistory() {
        viewModelScope.launch {
            repository.clearSearchHistory()
            showToast("Đã xóa toàn bộ lịch sử tìm kiếm")
        }
    }

    fun updateFilters(ratingFilter: RatingFilter, sortOption: SortOption) {
        controls.update { it.copy(ratingFilter = ratingFilter, sortOption = sortOption) }
    }

    fun selectType(type: AppType) {
        controls.update { it.copy(selectedType = type, selectedCategory = null) }
    }

    fun selectCategory(category: AppCategory?) {
        controls.update { it.copy(selectedCategory = category) }
    }

    fun selectLibraryTab(tab: LibraryTab) {
        controls.update { it.copy(selectedLibraryTab = tab) }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch { repository.setDarkMode(enabled) }
    }

    fun setAutoUpdate(enabled: Boolean) {
        viewModelScope.launch { repository.setAutoUpdate(enabled) }
    }

    fun setReduceBlur(enabled: Boolean) {
        viewModelScope.launch { repository.setReduceBlur(enabled) }
    }

    fun dismissToast() {
        controls.update { it.copy(toastMessage = null) }
    }

    fun showToast(message: String) {
        toastJob?.cancel()
        controls.update { it.copy(toastMessage = message) }
        toastJob = viewModelScope.launch {
            delay(3000L)
            controls.update { it.copy(toastMessage = null) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        activeDownloadJobs.values.forEach { it.cancel() }
    }

    private data class DbSnapshot(
        val apps: List<StoreApp>,
        val installedMap: Map<String, InstalledAppEntity>,
        val reviews: Map<String, List<AppReview>>,
        val history: List<String>,
        val preferences: StorePreferences
    )
}

fun formatMb(value: Float): String {
    if (value <= 0f) return "Chưa rõ"
    return if (value >= 100f) {
        "${value.roundToInt()} MB"
    } else {
        String.format(Locale.US, "%.1f MB", value)
    }
}
