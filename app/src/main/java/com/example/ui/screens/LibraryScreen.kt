package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DownloadForOffline
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppDownloadState
import com.example.data.model.InstallPhase
import com.example.data.model.LibraryTab
import com.example.data.model.StoreApp
import com.example.ui.components.AppIconBadge
import com.example.ui.components.InstallActionButton
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassEmptyState
import com.example.ui.components.LiquidGlassSegmentedToggle
import com.example.ui.components.LiquidProgressBar
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.LocalLiquidGlassTokens
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.viewmodel.StoreUiState
import com.example.ui.viewmodel.formatMb

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    uiState: StoreUiState,
    listState: LazyListState,
    topPadding: PaddingValues,
    onRefresh: () -> Unit,
    onSelectTab: (LibraryTab) -> Unit,
    onAddFirstAppClick: () -> Unit,
    onAppClick: (StoreApp) -> Unit,
    onInstallClick: (StoreApp) -> Unit,
    onCancelClick: (String) -> Unit,
    onOpenUrlClick: (StoreApp) -> Unit,
    onMarkInstalledClick: (StoreApp) -> Unit,
    onUninstallRequest: (StoreApp) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalLiquidGlassTokens.current
    val active = uiState.activeDownloads
    val updates = uiState.updatesAvailable
    val installedOnly = uiState.installedApps.filter {
        uiState.downloadStates[it.id]?.phase == InstallPhase.INSTALLED
    }

    PullToRefreshBox(
        isRefreshing = uiState.isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier.fillMaxSize()
    ) {
    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .testTag("library_screen"),
        contentPadding = PaddingValues(
            top = topPadding.calculateTopPadding() + 74.dp,
            bottom = topPadding.calculateBottomPadding() + 114.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Text(
                    text = stringResource(R.string.nav_library),
                    style = MaterialTheme.typography.headlineMedium,
                    color = tokens.inkPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${installedOnly.size} đã cài • ${updates.size} bản cập nhật • ${active.size} đang tải",
                    style = MaterialTheme.typography.bodyMedium,
                    color = tokens.inkSecondary
                )
                Spacer(modifier = Modifier.height(14.dp))

                LiquidGlassSegmentedToggle(
                    items = LibraryTab.entries,
                    selectedItem = uiState.selectedLibraryTab,
                    labelOf = { tab ->
                        val count = when (tab) {
                            LibraryTab.DOWNLOADING -> active.size
                            LibraryTab.INSTALLED -> installedOnly.size
                            LibraryTab.UPDATES -> updates.size
                        }
                        if (count > 0) "${tab.labelVi} ($count)" else tab.labelVi
                    },
                    onSelect = onSelectTab,
                    height = 50.dp,
                    testTagPrefix = "lib_tab"
                )
            }
        }

        item {
            AnimatedContent(
                targetState = uiState.selectedLibraryTab,
                transitionSpec = {
                    val dir = if (targetState.ordinal >= initialState.ordinal) 1 else -1
                    (slideInHorizontally(
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        initialOffsetX = { (it * 0.2f * dir).toInt() }
                    ) + fadeIn()) togetherWith (slideOutHorizontally(
                        animationSpec = spring(stiffness = Spring.StiffnessMedium),
                        targetOffsetX = { (-it * 0.14f * dir).toInt() }
                    ) + fadeOut())
                },
                label = "library_tab_transition"
            ) { tab ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (tab) {
                        LibraryTab.DOWNLOADING -> {
                            if (active.isEmpty()) {
                                LiquidGlassEmptyState(
                                    icon = Icons.Rounded.DownloadForOffline,
                                    title = "Không có lượt tải đang chạy",
                                    subtitle = when {
                                        uiState.apps.isEmpty() && !uiState.isAdminUnlocked ->
                                            "Kho ứng dụng đang được cập nhật. Nhấn Làm mới để tải danh sách mới nhất."
                                        uiState.apps.isEmpty() ->
                                            "Thêm ứng dụng đầu tiên có gắn liên kết APK để tải xuống trực tiếp."
                                        else ->
                                            "Chọn một ứng dụng có gắn liên kết APK để theo dõi tiến độ tải tại đây."
                                    },
                                    actionLabel = if (uiState.apps.isEmpty()) {
                                        if (uiState.isAdminUnlocked) "Thêm ứng dụng đầu tiên" else "Làm mới"
                                    } else null,
                                    onActionClick = if (uiState.apps.isEmpty()) {
                                        if (uiState.isAdminUnlocked) onAddFirstAppClick else onRefresh
                                    } else null,
                                    actionTestTag = if (uiState.isAdminUnlocked) "lib_add_first_app" else "lib_refresh_empty"
                                )
                            } else {
                                active.forEach { app ->
                                    val state = uiState.downloadStates[app.id] ?: AppDownloadState(totalMb = app.sizeMb)
                                    RealDownloadCard(
                                        app = app,
                                        state = state,
                                        onClick = { onAppClick(app) },
                                        onCancelClick = { onCancelClick(app.id) },
                                        onOpenUrlClick = { onOpenUrlClick(app) }
                                    )
                                }
                            }
                        }

                        LibraryTab.INSTALLED -> {
                            if (installedOnly.isEmpty()) {
                                LiquidGlassEmptyState(
                                    icon = Icons.Rounded.DownloadForOffline,
                                    title = "Chưa có ứng dụng đã cài",
                                    subtitle = when {
                                        uiState.apps.isEmpty() && !uiState.isAdminUnlocked ->
                                            "Kho ứng dụng đang được cập nhật. Nhấn Làm mới để tải danh sách mới nhất."
                                        uiState.apps.isEmpty() ->
                                            "Kho LDP STORE hiện đang trống. Hãy thêm ứng dụng của riêng bạn ngay!"
                                        else ->
                                            "Các ứng dụng bạn tải xong hoặc đánh dấu đã cài sẽ xuất hiện ở đây."
                                    },
                                    actionLabel = if (uiState.apps.isEmpty()) {
                                        if (uiState.isAdminUnlocked) "Thêm ứng dụng đầu tiên" else "Làm mới"
                                    } else null,
                                    onActionClick = if (uiState.apps.isEmpty()) {
                                        if (uiState.isAdminUnlocked) onAddFirstAppClick else onRefresh
                                    } else null
                                )
                            } else {
                                installedOnly.forEach { app ->
                                    val state = uiState.downloadStates[app.id] ?: AppDownloadState(totalMb = app.sizeMb)
                                    AppListRowCard(
                                        app = app,
                                        rating = uiState.displayRating(app),
                                        downloadState = state,
                                        subtitleOverride = "v${state.installedVersion ?: app.version} • ${app.category.labelVi}",
                                        onClick = { onAppClick(app) },
                                        onInstallClick = { onInstallClick(app) },
                                        onCancelClick = { onCancelClick(app.id) },
                                        onOpenUrlClick = { onOpenUrlClick(app) },
                                        onMarkInstalledClick = { onMarkInstalledClick(app) },
                                        trailingExtra = {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                InstallActionButton(
                                                    downloadState = state,
                                                    hasDownloadUrl = app.downloadUrl.isNotBlank(),
                                                    onInstallClick = { onInstallClick(app) },
                                                    onCancelClick = { onCancelClick(app.id) },
                                                    onOpenUrlClick = { onOpenUrlClick(app) },
                                                    onMarkInstalledClick = { onMarkInstalledClick(app) },
                                                    compact = true,
                                                    testTagPrefix = "lib_${app.id}"
                                                )
                                                IconButton(
                                                    onClick = { onUninstallRequest(app) },
                                                    modifier = Modifier.testTag("uninstall_${app.id}")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.DeleteOutline,
                                                        contentDescription = stringResource(R.string.action_uninstall),
                                                        tint = CoralDanger,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }
                                        }
                                    )
                                }
                            }
                        }

                        LibraryTab.UPDATES -> {
                            if (updates.isEmpty()) {
                                LiquidGlassEmptyState(
                                    icon = Icons.Rounded.SystemUpdate,
                                    title = "Tất cả đều mới nhất",
                                    subtitle = when {
                                        uiState.apps.isEmpty() && !uiState.isAdminUnlocked ->
                                            "Kho ứng dụng đang được cập nhật. Nhấn Làm mới để tải danh sách mới nhất."
                                        uiState.apps.isEmpty() ->
                                            "Thêm ứng dụng để quản lý và phát hành phiên bản cập nhật mới."
                                        else ->
                                            "Khi có phiên bản mới cho ứng dụng đã cài, thông báo sẽ hiện tại đây."
                                    },
                                    actionLabel = if (uiState.apps.isEmpty()) {
                                        if (uiState.isAdminUnlocked) "Thêm ứng dụng đầu tiên" else "Làm mới"
                                    } else null,
                                    onActionClick = if (uiState.apps.isEmpty()) {
                                        if (uiState.isAdminUnlocked) onAddFirstAppClick else onRefresh
                                    } else null
                                )
                            } else {
                                updates.forEach { app ->
                                    val state = uiState.downloadStates[app.id] ?: AppDownloadState(totalMb = app.sizeMb)
                                    val installedLabel = if (state.installedVersionCode != null) {
                                        "Đã cài ${state.installedVersion ?: ""} (c${state.installedVersionCode}) → Mới ${app.version} (c${app.versionCode})"
                                    } else {
                                        "Bản mới ${app.version} (c${app.versionCode})"
                                    }
                                    AppListRowCard(
                                        app = app,
                                        rating = uiState.displayRating(app),
                                        downloadState = state,
                                        subtitleOverride = installedLabel,
                                        onClick = { onAppClick(app) },
                                        onInstallClick = { onInstallClick(app) },
                                        onCancelClick = { onCancelClick(app.id) },
                                        onOpenUrlClick = { onOpenUrlClick(app) },
                                        onMarkInstalledClick = { onMarkInstalledClick(app) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun RealDownloadCard(
    app: StoreApp,
    state: AppDownloadState,
    onClick: () -> Unit,
    onCancelClick: () -> Unit,
    onOpenUrlClick: () -> Unit
) {
    val tokens = LocalLiquidGlassTokens.current
    val isDone = state.phase == InstallPhase.DOWNLOADED
    val pct = (state.progress * 100).toInt().coerceIn(0, 100)

    LiquidGlassCard(
        shape = RoundedCornerShape(24.dp),
        tintColor = tokens.accentTeal,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AppIconBadge(
                    appName = app.name,
                    icon = app.fallbackIcon,
                    colorStart = app.accentPair.start,
                    colorEnd = app.accentPair.end,
                    imageModel = app.iconUri,
                    size = 52.dp,
                    cornerRadius = 14.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = app.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = tokens.inkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isDone) {
                            "Đã tải xong • ${formatMb(state.downloadedMb)}"
                        } else {
                            "${formatMb(state.downloadedMb)} • ${state.speedLabel}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.inkSecondary
                    )
                }
                if (isDone) {
                    InstallActionButton(
                        downloadState = state,
                        hasDownloadUrl = app.downloadUrl.isNotBlank(),
                        onInstallClick = {},
                        onCancelClick = onCancelClick,
                        onOpenUrlClick = onOpenUrlClick,
                        onMarkInstalledClick = {},
                        compact = true
                    )
                } else {
                    IconButton(onClick = onCancelClick) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_cancel),
                            tint = tokens.inkSecondary
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LiquidProgressBar(
                    progress = state.progress,
                    isIndeterminate = !isDone && state.progress <= 0f,
                    height = 9.dp,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = if (isDone) "100%" else if (state.progress > 0f) "$pct%" else "…",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = tokens.accentTeal
                )
            }
        }
    }
}
