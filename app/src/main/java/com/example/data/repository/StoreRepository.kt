package com.example.data.repository

import android.content.Context
import android.net.Uri
import com.example.data.local.InstalledAppEntity
import com.example.data.local.PreferencesManager
import com.example.data.local.SearchHistoryEntity
import com.example.data.local.StoreAppEntity
import com.example.data.local.StoreDao
import com.example.data.local.UserReviewEntity
import com.example.data.model.AppCategory
import com.example.data.model.AppReview
import com.example.data.model.AppType
import com.example.data.model.StoreApp
import com.example.data.model.StorePreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class SyncMergeSummary(
    val addedCount: Int,
    val updatedCount: Int,
    val totalRemote: Int
)

class StoreRepository(
    private val dao: StoreDao,
    private val prefs: PreferencesManager
) {
    val appsFlow: Flow<List<StoreApp>> =
        dao.observeAllApps().map { list -> list.map { it.toDomain() } }

    val installedAppsFlow: Flow<Map<String, InstalledAppEntity>> =
        dao.observeInstalledApps().map { list -> list.associateBy { it.appId } }

    val userReviewsFlow: Flow<Map<String, List<AppReview>>> =
        dao.observeAllReviews().map { entities ->
            val fmt = SimpleDateFormat("dd/MM/yyyy", Locale("vi", "VN"))
            entities.groupBy { it.appId }.mapValues { (_, items) ->
                items.map { entity ->
                    AppReview(
                        id = "review_${entity.id}",
                        appId = entity.appId,
                        author = entity.author.ifBlank { "Người dùng LDP" },
                        rating = entity.rating,
                        comment = entity.comment,
                        dateLabel = fmt.format(Date(entity.createdAt))
                    )
                }
            }
        }

    val searchHistoryFlow: Flow<List<String>> =
        dao.observeSearchHistory().map { list -> list.map { it.query } }

    val preferencesFlow: Flow<StorePreferences> = prefs.preferencesFlow

    suspend fun ensureCleanV2State() {
        val purged = prefs.isLegacyPurgedFlow.first()
        if (!purged) {
            dao.clearSearchHistory()
            prefs.markLegacyPurged()
        }
        val vpnSeeded = prefs.isOfficialVpnSeededFlow.first()
        if (!vpnSeeded) {
            val officialVpn = com.example.StoreConfig.buildOfficialLdpVpn()
            val existingApps = dao.observeAllApps().first()
            val alreadyExists = existingApps.any {
                it.id == officialVpn.id ||
                    (it.packageName.isNotBlank() && it.packageName.equals(officialVpn.packageName, ignoreCase = true)) ||
                    it.name.equals(officialVpn.name, ignoreCase = true)
            }
            if (!alreadyExists) {
                dao.upsertApp(officialVpn.toEntity())
            }
            prefs.markOfficialVpnSeeded()
        }
    }

    suspend fun saveApp(app: StoreApp) {
        dao.upsertApp(app.toEntity())
    }

    suspend fun updateAppVersion(
        appId: String,
        newVersion: String,
        newVersionCode: Int,
        newSizeMb: Float,
        newDownloadUrl: String,
        newWhatsNew: String
    ) {
        val existing = dao.getAppById(appId) ?: return
        val updated = existing.copy(
            version = newVersion.trim(),
            versionCode = newVersionCode.coerceAtLeast(1),
            sizeMb = newSizeMb,
            downloadUrl = newDownloadUrl.trim(),
            whatsNew = newWhatsNew.trim(),
            updatedAt = System.currentTimeMillis()
        )
        dao.upsertApp(updated)

        val installed = dao.getInstalledApp(appId)
        if (installed != null && (installed.installedVersion != newVersion.trim() || newVersionCode > existing.versionCode)) {
            dao.upsertInstalledApp(installed.copy(hasUpdate = true))
        }
    }

    suspend fun deleteApp(appId: String) {
        dao.deleteAppById(appId)
        dao.deleteInstalledApp(appId)
        dao.deleteReviewsForApp(appId)
    }

    suspend fun markInstalled(appId: String, version: String) {
        dao.upsertInstalledApp(
            InstalledAppEntity(
                appId = appId,
                installedVersion = version,
                hasUpdate = false,
                installedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun uninstall(appId: String) {
        dao.deleteInstalledApp(appId)
    }

    suspend fun submitReview(appId: String, author: String, rating: Int, comment: String) {
        dao.insertReview(
            UserReviewEntity(
                appId = appId,
                author = author.trim().ifBlank { "Bạn" },
                rating = rating.coerceIn(1, 5),
                comment = comment.trim(),
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun addSearchQuery(query: String) {
        val trimmed = query.trim()
        if (trimmed.length >= 2) {
            dao.upsertSearchQuery(SearchHistoryEntity(trimmed, System.currentTimeMillis()))
        }
    }

    suspend fun deleteSearchQuery(query: String) = dao.deleteSearchQuery(query)
    suspend fun clearSearchHistory() = dao.clearSearchHistory()

    suspend fun setDarkMode(enabled: Boolean) = prefs.setDarkMode(enabled)
    suspend fun setAutoUpdate(enabled: Boolean) = prefs.setAutoUpdate(enabled)
    suspend fun setReduceBlur(enabled: Boolean) = prefs.setReduceBlur(enabled)
    suspend fun setRemoteFeedUrl(url: String) = prefs.setRemoteFeedUrl(url)
    suspend fun setLastSyncTime(timestamp: Long) = prefs.setLastSyncTime(timestamp)

    suspend fun exportAppsToJson(): String = withContext(Dispatchers.Default) {
        val currentApps = dao.observeAllApps().first()
        val array = JSONArray()
        currentApps.forEach { entity ->
            val obj = JSONObject().apply {
                put("id", entity.id)
                put("name", entity.name)
                put("developer", entity.developer)
                put("type", entity.type)
                put("category", entity.category)
                put("packageName", entity.packageName)
                put("version", entity.version)
                put("versionCode", entity.versionCode)
                put("sizeMb", entity.sizeMb.toDouble())
                put("description", entity.description)
                put("whatsNew", entity.whatsNew)
                put("downloadUrl", entity.downloadUrl)
                put("iconUri", entity.iconUri)
                put("screenshotUris", JSONArray(entity.screenshotUrisJson))
                put("isFeaturedBanner", entity.isFeaturedBanner)
                put("accentColorIndex", entity.accentColorIndex)
            }
            array.put(obj)
        }
        array.toString(2)
    }

    suspend fun importAppsFromJson(rawJson: String): Result<Int> = withContext(Dispatchers.IO) {
        mergeJsonApps(rawJson, source = "MANUAL", pruneMissing = false)
            .map { it.addedCount + it.updatedCount }
    }

    /**
     * Merges remote JSON feed into Room DB.
     * In read-only user mode ([pruneMissing] = true), keeps only apps from the owner's official feed.
     * In admin mode ([pruneMissing] = false), preserves locally added apps with different packageNames.
     */
    suspend fun syncRemoteFeedJson(
        rawJson: String,
        pruneMissing: Boolean = false
    ): Result<SyncMergeSummary> = withContext(Dispatchers.IO) {
        mergeJsonApps(rawJson, source = "REMOTE", pruneMissing = pruneMissing).onSuccess {
            prefs.setLastSyncTime(System.currentTimeMillis())
        }
    }

    private suspend fun mergeJsonApps(
        rawJson: String,
        source: String,
        pruneMissing: Boolean
    ): Result<SyncMergeSummary> =
        runCatching {
            val trimmed = rawJson.trim()
            val array = if (trimmed.startsWith("[")) {
                JSONArray(trimmed)
            } else {
                val root = JSONObject(trimmed)
                root.optJSONArray("apps") ?: error("Không tìm thấy mảng ứng dụng hợp lệ trong JSON")
            }

            val existingApps = dao.observeAllApps().first()
            val existingByPackage = existingApps
                .filter { it.packageName.isNotBlank() }
                .associateBy { it.packageName.trim().lowercase() }
            val existingById = existingApps.associateBy { it.id }

            val now = System.currentTimeMillis()
            val toUpsert = mutableListOf<StoreAppEntity>()
            val keptIds = mutableSetOf<String>()
            var addedCount = 0
            var updatedCount = 0

            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val name = obj.optString("name").trim()
                if (name.isEmpty()) continue

                val pkg = obj.optString("packageName", "").trim()
                val rawId = obj.optString("id", "").trim()
                val typeEnum = resolveAppType(obj.optString("type", "APP"))
                val categoryEnum = resolveAppCategory(obj.optString("category", ""), typeEnum)
                val shotsArray = obj.optJSONArray("screenshotUris")
                    ?: obj.optJSONArray("screenshots")
                    ?: JSONArray()
                val versionName = obj.optFirstNonBlank("version", "versionName").ifBlank { "1.0.0" }
                val versionCode = obj.optInt("versionCode", 1).coerceAtLeast(1)
                val parsedSizeMb = parseSizeMb(obj)
                val downloadUrl = obj.optFirstNonBlank("downloadUrl", "apkUrl")
                val iconUri = obj.optFirstNonBlank("iconUri", "iconUrl")
                val isFeatured = when {
                    obj.has("isFeaturedBanner") -> obj.optBoolean("isFeaturedBanner", false)
                    obj.has("isFeatured") -> obj.optBoolean("isFeatured", false)
                    else -> null
                }

                val matchedExisting = when {
                    pkg.isNotBlank() -> existingByPackage[pkg.lowercase()]
                    rawId.isNotBlank() -> existingById[rawId]
                    else -> existingApps.firstOrNull { it.name.equals(name, ignoreCase = true) }
                }

                if (matchedExisting != null) {
                    // Only merge into existing entry if package matches (or same ID for manual import)
                    val isDifferentManualPkg = source == "REMOTE" &&
                        !pruneMissing &&
                        matchedExisting.source == "MANUAL" &&
                        !matchedExisting.packageName.equals(pkg, ignoreCase = true)
                    if (isDifferentManualPkg) continue

                    keptIds += matchedExisting.id
                    val merged = matchedExisting.copy(
                        name = name,
                        developer = obj.optString("developer", matchedExisting.developer).trim(),
                        type = typeEnum.name,
                        category = categoryEnum.name,
                        packageName = pkg.ifBlank { matchedExisting.packageName },
                        version = versionName,
                        versionCode = versionCode,
                        sizeMb = parsedSizeMb ?: matchedExisting.sizeMb,
                        description = obj.optString("description", matchedExisting.description).trim(),
                        whatsNew = obj.optString("whatsNew", matchedExisting.whatsNew).trim(),
                        downloadUrl = downloadUrl.ifBlank { matchedExisting.downloadUrl },
                        iconUri = iconUri.ifBlank { matchedExisting.iconUri },
                        screenshotUrisJson = if (shotsArray.length() > 0) shotsArray.toString() else matchedExisting.screenshotUrisJson,
                        isFeaturedBanner = isFeatured ?: matchedExisting.isFeaturedBanner,
                        accentColorIndex = obj.optInt("accentColorIndex", matchedExisting.accentColorIndex),
                        source = if (pruneMissing) "REMOTE" else matchedExisting.source,
                        updatedAt = now + i
                    )
                    toUpsert += merged
                    updatedCount++

                    // Flag update in installed_apps if remote versionCode increased
                    val installed = dao.getInstalledApp(matchedExisting.id)
                    if (installed != null && (versionCode > matchedExisting.versionCode || installed.installedVersion != versionName)) {
                        dao.upsertInstalledApp(installed.copy(hasUpdate = true))
                    }
                } else {
                    val newId = rawId.ifBlank {
                        if (pkg.isNotBlank()) "pkg_${pkg.lowercase().replace(Regex("[^a-z0-9._-]"), "_")}"
                        else UUID.randomUUID().toString()
                    }
                    keptIds += newId
                    toUpsert += StoreAppEntity(
                        id = newId,
                        name = name,
                        developer = obj.optString("developer", "").trim(),
                        type = typeEnum.name,
                        category = categoryEnum.name,
                        packageName = pkg,
                        version = versionName,
                        versionCode = versionCode,
                        sizeMb = parsedSizeMb ?: 0f,
                        description = obj.optString("description", "").trim(),
                        whatsNew = obj.optString("whatsNew", "").trim(),
                        downloadUrl = downloadUrl,
                        iconUri = iconUri,
                        screenshotUrisJson = shotsArray.toString(),
                        isFeaturedBanner = isFeatured ?: false,
                        accentColorIndex = obj.optInt("accentColorIndex", i % 6),
                        source = source,
                        createdAt = now + i,
                        updatedAt = now + i
                    )
                    addedCount++
                }
            }

            if (toUpsert.isNotEmpty()) {
                dao.upsertApps(toUpsert)
            }
            if (pruneMissing) {
                existingApps.filter { it.id !in keptIds }.forEach { stale ->
                    dao.deleteAppById(stale.id)
                    dao.deleteInstalledApp(stale.id)
                }
            }
            SyncMergeSummary(
                addedCount = addedCount,
                updatedCount = updatedCount,
                totalRemote = array.length()
            )
        }

    suspend fun copyPickedImageToInternal(context: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val mediaDir = File(context.filesDir, "media").apply { mkdirs() }
            val destFile = File(mediaDir, "ldp_${UUID.randomUUID()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            if (destFile.exists() && destFile.length() > 0L) destFile.absolutePath else null
        }.getOrNull()
    }

    private fun StoreAppEntity.toDomain(): StoreApp {
        val typeEnum = runCatching { AppType.valueOf(type) }.getOrDefault(AppType.APP)
        val catEnum = runCatching { AppCategory.valueOf(category) }
            .getOrDefault(if (typeEnum == AppType.GAME) AppCategory.ACTION else AppCategory.UTILITIES)
        val shots = runCatching {
            val arr = JSONArray(screenshotUrisJson)
            List(arr.length()) { idx -> arr.optString(idx) }.filter { it.isNotBlank() }
        }.getOrDefault(emptyList())

        return StoreApp(
            id = id,
            name = name,
            developer = developer,
            type = typeEnum,
            category = catEnum,
            packageName = packageName,
            version = version,
            versionCode = versionCode,
            sizeMb = sizeMb,
            description = description,
            whatsNew = whatsNew,
            downloadUrl = downloadUrl,
            iconUri = iconUri,
            screenshotUris = shots,
            isFeaturedBanner = isFeaturedBanner,
            accentColorIndex = accentColorIndex,
            isRemote = source == "REMOTE",
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }

    private fun StoreApp.toEntity(): StoreAppEntity {
        val arr = JSONArray().apply {
            screenshotUris.forEach { put(it) }
        }
        return StoreAppEntity(
            id = id,
            name = name,
            developer = developer,
            type = type.name,
            category = category.name,
            packageName = packageName,
            version = version,
            versionCode = versionCode.coerceAtLeast(1),
            sizeMb = sizeMb,
            description = description,
            whatsNew = whatsNew,
            downloadUrl = downloadUrl,
            iconUri = iconUri,
            screenshotUrisJson = arr.toString(),
            isFeaturedBanner = isFeaturedBanner,
            accentColorIndex = accentColorIndex,
            source = if (isRemote) "REMOTE" else "MANUAL",
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }

    private fun JSONObject.optFirstNonBlank(vararg keys: String): String {
        for (key in keys) {
            if (has(key) && !isNull(key)) {
                val value = optString(key, "").trim()
                if (value.isNotEmpty()) return value
            }
        }
        return ""
    }

    private fun resolveAppType(raw: String): AppType {
        val cleaned = raw.trim()
        if (cleaned.equals("Trò chơi", ignoreCase = true) || cleaned.equals("GAME", ignoreCase = true)) {
            return AppType.GAME
        }
        return runCatching { AppType.valueOf(cleaned.uppercase(Locale.ROOT)) }
            .getOrDefault(AppType.APP)
    }

    private fun resolveAppCategory(raw: String, type: AppType): AppCategory {
        val cleaned = raw.trim()
        if (cleaned.isNotEmpty()) {
            AppCategory.entries.firstOrNull {
                it.name.equals(cleaned, ignoreCase = true) ||
                    it.labelVi.equals(cleaned, ignoreCase = true)
            }?.let { return it }
        }
        return if (type == AppType.GAME) AppCategory.ACTION else AppCategory.UTILITIES
    }

    private fun parseSizeMb(obj: JSONObject): Float? {
        if (obj.has("sizeMb") && !obj.isNull("sizeMb")) {
            val numeric = obj.optDouble("sizeMb", Double.NaN)
            if (!numeric.isNaN() && numeric >= 0.0) return numeric.toFloat()
        }
        if (obj.has("size") && !obj.isNull("size")) {
            val raw = obj.optString("size", "").trim().uppercase(Locale.ROOT).replace(',', '.')
            val match = Regex("""(\d+(?:\.\d+)?)\s*(GB|MB|KB|B)?""").find(raw) ?: return null
            val number = match.groupValues[1].toFloatOrNull() ?: return null
            return when (match.groupValues[2]) {
                "GB" -> number * 1024f
                "KB" -> number / 1024f
                "B" -> number / (1024f * 1024f)
                else -> number
            }.coerceAtLeast(0f)
        }
        return null
    }
}

