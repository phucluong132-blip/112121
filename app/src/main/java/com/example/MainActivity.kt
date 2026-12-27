package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.StoreApp
import com.example.ui.components.AmbientMeshBackground
import com.example.ui.components.FloatingGlassNavBar
import com.example.ui.components.FloatingTopGlassBar
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.LocalGlassScrollSheen
import com.example.ui.screens.AddEditAppScreen
import com.example.ui.screens.AdminPinBottomSheet
import com.example.ui.screens.AppDetailScreen
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.ConfirmActionBottomSheet
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.FilterSortBottomSheet
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.ManageAppsBottomSheet
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SearchOverlay
import com.example.ui.screens.UpdateVersionBottomSheet
import com.example.ui.screens.WriteReviewBottomSheet
import com.example.ui.theme.LdpStoreTheme
import com.example.ui.theme.LocalLiquidGlassTokens
import com.example.ui.viewmodel.StoreViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LdpStoreRoot()
        }
    }
}

@Composable
fun LdpStoreRoot(viewModel: StoreViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val exportJsonLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            viewModel.exportJsonToUri(context, uri)
        }
    }

    val importJsonLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.importJsonFromUri(context, uri)
        }
    }

    LdpStoreTheme(
        darkTheme = uiState.preferences.darkMode,
        reduceBlur = uiState.preferences.reduceBlur
    ) {
        val tokens = LocalLiquidGlassTokens.current
        val scope = rememberCoroutineScope()
        val pagerState = rememberPagerState(initialPage = 0, pageCount = { 4 })

        val discoverListState = rememberLazyListState()
        val categoriesListState = rememberLazyListState()
        val libraryListState = rememberLazyListState()
        val profileListState = rememberLazyListState()

        var searchVisible by remember { mutableStateOf(false) }
        var selectedAppId by remember { mutableStateOf<String?>(null) }
        var showFilterSheet by remember { mutableStateOf(false) }
        var showManageSheet by remember { mutableStateOf(false) }
        var showAddEditScreen by remember { mutableStateOf(false) }
        var editingApp by remember { mutableStateOf<StoreApp?>(null) }
        var updateVersionTarget by remember { mutableStateOf<StoreApp?>(null) }
        var reviewTargetApp by remember { mutableStateOf<StoreApp?>(null) }
        var uninstallTargetApp by remember { mutableStateOf<StoreApp?>(null) }
        var deleteAppTarget by remember { mutableStateOf<StoreApp?>(null) }
        var showClearHistoryConfirm by remember { mutableStateOf(false) }
        var showAdminPinSheet by remember { mutableStateOf(false) }
        val adminUnlocked = StoreConfig.ENABLE_ADMIN_MODE && uiState.isAdminUnlocked

        LaunchedEffect(adminUnlocked) {
            if (!adminUnlocked) {
                showManageSheet = false
                showAddEditScreen = false
                editingApp = null
                updateVersionTarget = null
                deleteAppTarget = null
            }
        }

        val selectedApp = remember(selectedAppId, uiState.apps) {
            selectedAppId?.let { id -> uiState.apps.find { it.id == id } }
        }

        val scrollFrostFraction by remember {
            derivedStateOf {
                val activeList = when (pagerState.currentPage) {
                    0 -> discoverListState
                    1 -> categoriesListState
                    2 -> libraryListState
                    else -> profileListState
                }
                if (activeList.firstVisibleItemIndex > 0) 1f
                else (activeList.firstVisibleItemScrollOffset / 180f).coerceIn(0f, 1f)
            }
        }

        // Smooth scroll-linked sliding specular sheen phase across glass surfaces
        val scrollSheenPhase by remember {
            derivedStateOf {
                val activeList = when (pagerState.currentPage) {
                    0 -> discoverListState
                    1 -> categoriesListState
                    2 -> libraryListState
                    else -> profileListState
                }
                val raw = activeList.firstVisibleItemIndex * 0.35f +
                    (activeList.firstVisibleItemScrollOffset / 480f)
                (raw % 1f).coerceIn(0f, 1f)
            }
        }

        val libraryBadgeCount = uiState.activeDownloads.size + uiState.updatesAvailable.size
        val openAddApp = {
            editingApp = null
            showAddEditScreen = true
        }
        val openEditApp: (StoreApp) -> Unit = { app ->
            editingApp = app
            showAddEditScreen = true
        }

        CompositionLocalProvider(LocalGlassScrollSheen provides scrollSheenPhase) {
            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets(0, 0, 0, 0)
            ) { _ ->
                Box(modifier = Modifier.fillMaxSize()) {
                    AmbientMeshBackground()

                    val density = LocalDensity.current
                    val safeInsetsPadding = PaddingValues(
                        top = with(density) { WindowInsets.statusBars.getTop(density).toDp() },
                        bottom = with(density) { WindowInsets.navigationBars.getBottom(density).toDp() }
                    )

                    HorizontalPager(
                        state = pagerState,
                        beyondViewportPageCount = 1,
                        modifier = Modifier.fillMaxSize()
                    ) { page ->
                        when (page) {
                            0 -> DiscoverScreen(
                                uiState = uiState,
                                listState = discoverListState,
                                topPadding = safeInsetsPadding,
                                onRefresh = viewModel::refreshStore,
                                onAddFirstAppClick = openAddApp,
                                onAppClick = { selectedAppId = it.id },
                                onInstallClick = viewModel::startRealDownload,
                                onCancelClick = viewModel::cancelDownload,
                                onOpenUrlClick = { viewModel.openDownloadUrlInBrowser(context, it) },
                                onMarkInstalledClick = viewModel::markAppInstalled,
                                onSeeAllCategories = { type ->
                                    viewModel.selectType(type)
                                    scope.launch { pagerState.animateScrollToPage(1) }
                                }
                            )
                            1 -> CategoriesScreen(
                                uiState = uiState,
                                listState = categoriesListState,
                                topPadding = safeInsetsPadding,
                                onSelectType = viewModel::selectType,
                                onSelectCategory = viewModel::selectCategory,
                                onRefresh = viewModel::refreshStore,
                                onAddFirstAppClick = openAddApp,
                                onAppClick = { selectedAppId = it.id },
                                onInstallClick = viewModel::startRealDownload,
                                onCancelClick = viewModel::cancelDownload,
                                onOpenUrlClick = { viewModel.openDownloadUrlInBrowser(context, it) },
                                onMarkInstalledClick = viewModel::markAppInstalled
                            )
                            2 -> LibraryScreen(
                                uiState = uiState,
                                listState = libraryListState,
                                topPadding = safeInsetsPadding,
                                onRefresh = viewModel::refreshStore,
                                onSelectTab = viewModel::selectLibraryTab,
                                onAddFirstAppClick = openAddApp,
                                onAppClick = { selectedAppId = it.id },
                                onInstallClick = viewModel::startRealDownload,
                                onCancelClick = viewModel::cancelDownload,
                                onOpenUrlClick = { viewModel.openDownloadUrlInBrowser(context, it) },
                                onMarkInstalledClick = viewModel::markAppInstalled,
                                onUninstallRequest = { uninstallTargetApp = it }
                            )
                            3 -> ProfileScreen(
                                uiState = uiState,
                                listState = profileListState,
                                topPadding = safeInsetsPadding,
                                onToggleDarkMode = viewModel::setDarkMode,
                                onToggleReduceBlur = viewModel::setReduceBlur,
                                onToggleAutoUpdate = viewModel::setAutoUpdate,
                                onSaveRemoteFeedUrl = viewModel::setRemoteFeedUrl,
                                onSyncRemoteNow = { url -> viewModel.syncRemoteFeed(urlOverride = url, manualTrigger = true) },
                                onOpenManageApps = { if (adminUnlocked) showManageSheet = true },
                                onExportJsonClick = {
                                    if (adminUnlocked) exportJsonLauncher.launch("ldp_store_apps.json")
                                },
                                onImportJsonClick = {
                                    if (adminUnlocked) importJsonLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                                },
                                onRequestAdminPin = {
                                    if (StoreConfig.ENABLE_ADMIN_MODE) showAdminPinSheet = true
                                },
                                onLockAdmin = viewModel::lockAdmin,
                                onRequestClearHistory = { showClearHistoryConfirm = true }
                            )
                        }
                    }

                    // Floating Top Glass Bar (+ button only visible in unlocked Admin mode)
                    FloatingTopGlassBar(
                        scrollFrostFraction = scrollFrostFraction,
                        showAddButton = adminUnlocked,
                        onSearchClick = { searchVisible = true },
                        onAddClick = { if (adminUnlocked) openAddApp() },
                        onLogoClick = {
                            scope.launch {
                                pagerState.animateScrollToPage(0)
                                discoverListState.animateScrollToItem(0)
                            }
                        },
                        modifier = Modifier.align(Alignment.TopCenter)
                    )

                    // Floating Glass Bottom Navigation Bar
                    FloatingGlassNavBar(
                        pagerState = pagerState,
                        badgeCount = libraryBadgeCount,
                        onTabSelected = { target ->
                            scope.launch {
                                pagerState.animateScrollToPage(
                                    page = target,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioLowBouncy,
                                        stiffness = Spring.StiffnessMediumLow
                                    )
                                )
                            }
                        },
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )

                    // Search Overlay
                    SearchOverlay(
                        visible = searchVisible,
                        uiState = uiState,
                        onDismiss = { searchVisible = false },
                        onRefresh = viewModel::refreshStore,
                        onAddFirstAppClick = openAddApp,
                        onQueryChange = viewModel::updateSearchQuery,
                        onCommitQuery = viewModel::commitSearchHistory,
                        onDeleteHistoryItem = viewModel::deleteSearchHistoryItem,
                        onClearAllHistory = { showClearHistoryConfirm = true },
                        onOpenFilterSheet = { showFilterSheet = true },
                        onAppClick = { selectedAppId = it.id },
                        onInstallClick = viewModel::startRealDownload,
                        onCancelClick = viewModel::cancelDownload,
                        onOpenUrlClick = { viewModel.openDownloadUrlInBrowser(context, it) },
                        onMarkInstalledClick = viewModel::markAppInstalled
                    )

                    // App Detail Screen
                    AppDetailScreen(
                        app = selectedApp,
                        uiState = uiState,
                        onBack = { selectedAppId = null },
                        onInstallClick = viewModel::startRealDownload,
                        onCancelClick = viewModel::cancelDownload,
                        onOpenUrlClick = { viewModel.openDownloadUrlInBrowser(context, it) },
                        onMarkInstalledClick = viewModel::markAppInstalled,
                        onUninstallRequest = { uninstallTargetApp = it },
                        onEditClick = openEditApp,
                        onUpdateVersionClick = { updateVersionTarget = it },
                        onDeleteAppRequest = { deleteAppTarget = it },
                        onWriteReviewClick = { reviewTargetApp = it }
                    )

                    // Add / Edit App Screen (Admin only)
                    if (adminUnlocked) {
                        AddEditAppScreen(
                            visible = showAddEditScreen,
                            editingApp = editingApp,
                            onCopyImage = viewModel::copyImageUri,
                            onSave = viewModel::saveApp,
                            onDismiss = { showAddEditScreen = false }
                        )

                        // Liquid Glass Bottom Sheets
                        ManageAppsBottomSheet(
                            visible = showManageSheet,
                            apps = uiState.apps,
                            onAddClick = openAddApp,
                            onEditClick = { app ->
                                showManageSheet = false
                                openEditApp(app)
                            },
                            onUpdateVersionClick = { app ->
                                showManageSheet = false
                                updateVersionTarget = app
                            },
                            onDeleteRequest = { app ->
                                deleteAppTarget = app
                            },
                            onDismiss = { showManageSheet = false }
                        )

                        UpdateVersionBottomSheet(
                            visible = updateVersionTarget != null,
                            app = updateVersionTarget,
                            onConfirm = { newVer, newCode, newSize, newUrl, newWhatsNew ->
                                updateVersionTarget?.let { target ->
                                    viewModel.updateAppVersion(target, newVer, newCode, newSize, newUrl, newWhatsNew)
                                }
                            },
                            onDismiss = { updateVersionTarget = null }
                        )
                    }

                    if (StoreConfig.ENABLE_ADMIN_MODE) {
                        AdminPinBottomSheet(
                            visible = showAdminPinSheet,
                            failedAttempts = uiState.adminFailedAttempts,
                            lockoutRemainingSec = uiState.adminLockoutRemainingSec,
                            onVerifyPin = viewModel::unlockAdminWithPin,
                            onDismiss = { showAdminPinSheet = false }
                        )
                    }

                    FilterSortBottomSheet(
                        visible = showFilterSheet,
                        currentRating = uiState.ratingFilter,
                        currentSort = uiState.sortOption,
                        onApply = viewModel::updateFilters,
                        onDismiss = { showFilterSheet = false }
                    )

                    WriteReviewBottomSheet(
                        visible = reviewTargetApp != null,
                        appName = reviewTargetApp?.name.orEmpty(),
                        onSubmit = { author, rating, comment ->
                            reviewTargetApp?.let { target ->
                                viewModel.submitReview(target.id, author, rating, comment)
                            }
                        },
                        onDismiss = { reviewTargetApp = null }
                    )

                    ConfirmActionBottomSheet(
                        visible = uninstallTargetApp != null,
                        title = stringResource(R.string.dialog_uninstall_title, uninstallTargetApp?.name.orEmpty()),
                        body = "Ứng dụng sẽ được gỡ khỏi tab Đã cài trong Thư viện. Bạn vẫn giữ ứng dụng trong kho LDP STORE.",
                        confirmLabel = stringResource(R.string.dialog_confirm_uninstall),
                        cancelLabel = stringResource(R.string.dialog_keep),
                        isDestructive = true,
                        onConfirm = { uninstallTargetApp?.let { viewModel.uninstallApp(it) } },
                        onDismiss = { uninstallTargetApp = null }
                    )

                    ConfirmActionBottomSheet(
                        visible = deleteAppTarget != null,
                        title = "Xóa ${deleteAppTarget?.name.orEmpty()} khỏi kho?",
                        body = "Toàn bộ thông tin, lịch sử cài đặt và đánh giá của ứng dụng này sẽ bị xóa vĩnh viễn khỏi LDP STORE.",
                        confirmLabel = "Xóa vĩnh viễn",
                        cancelLabel = stringResource(R.string.action_cancel),
                        isDestructive = true,
                        onConfirm = {
                            deleteAppTarget?.let { target ->
                                viewModel.deleteApp(target)
                                if (selectedAppId == target.id) selectedAppId = null
                            }
                        },
                        onDismiss = { deleteAppTarget = null }
                    )

                    ConfirmActionBottomSheet(
                        visible = showClearHistoryConfirm,
                        title = stringResource(R.string.dialog_clear_history_title),
                        body = stringResource(R.string.dialog_clear_history_body),
                        confirmLabel = stringResource(R.string.dialog_confirm),
                        cancelLabel = stringResource(R.string.action_cancel),
                        isDestructive = true,
                        onConfirm = viewModel::clearSearchHistory,
                        onDismiss = { showClearHistoryConfirm = false }
                    )

                    // Floating Glass Toast Banner
                    AnimatedVisibility(
                        visible = uiState.toastMessage != null,
                        enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .padding(top = 68.dp, start = 20.dp, end = 20.dp)
                    ) {
                        LiquidGlassSurface(
                            shape = CircleShape,
                            strongFrost = true,
                            frostBoost = 0.62f,
                            tintColor = tokens.accentTeal,
                            onClick = viewModel::dismissToast
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = tokens.accentTeal,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = uiState.toastMessage.orEmpty(),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = tokens.inkPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
