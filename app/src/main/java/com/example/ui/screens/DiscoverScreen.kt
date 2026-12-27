package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AppDownloadState
import com.example.data.model.AppType
import com.example.data.model.StoreApp
import com.example.ui.components.AppIconBadge
import com.example.ui.components.LdpLogoMark
import com.example.ui.components.LiquidGlassEmptyState
import com.example.ui.theme.LocalLiquidGlassTokens
import com.example.ui.theme.SapphireBright
import com.example.ui.theme.SapphireDeep
import com.example.ui.theme.VioletSoft
import com.example.ui.viewmodel.StoreUiState
import java.io.File
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoverScreen(
    uiState: StoreUiState,
    listState: LazyListState,
    topPadding: PaddingValues,
    onRefresh: () -> Unit,
    onAddFirstAppClick: () -> Unit,
    onAppClick: (StoreApp) -> Unit,
    onInstallClick: (StoreApp) -> Unit,
    onCancelClick: (String) -> Unit,
    onOpenUrlClick: (StoreApp) -> Unit,
    onMarkInstalledClick: (StoreApp) -> Unit,
    onSeeAllCategories: (AppType) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalLiquidGlassTokens.current
    val featured = uiState.featuredBanners
    val allApps = uiState.apps
    val appsOnly = allApps.filter { it.type == AppType.APP }
    val gamesOnly = allApps.filter { it.type == AppType.GAME }

    PullToRefreshBox(
        isRefreshing = uiState.isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier.fillMaxSize()
    ) {
    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .testTag("discover_screen"),
        contentPadding = PaddingValues(
            top = topPadding.calculateTopPadding() + 74.dp,
            bottom = topPadding.calculateBottomPadding() + 114.dp
        ),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                LdpLogoMark(badgeSize = 30.dp, showStoreText = true)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Kho ứng dụng của bạn",
                    style = MaterialTheme.typography.headlineMedium,
                    color = tokens.inkPrimary
                )
            }
        }

        if (allApps.isEmpty()) {
            item {
                if (uiState.isAdminUnlocked) {
                    LiquidGlassEmptyState(
                        icon = Icons.Rounded.AutoAwesome,
                        title = "Kho LDP STORE đang trống",
                        subtitle = "Hãy thêm ứng dụng hoặc trò chơi của riêng bạn để hiển thị lên màn hình Khám phá, Banner nổi bật và xuất JSON lên GitHub.",
                        actionLabel = "Thêm ứng dụng đầu tiên",
                        onActionClick = onAddFirstAppClick,
                        modifier = Modifier.padding(horizontal = 20.dp),
                        actionTestTag = "discover_add_first_app"
                    )
                } else {
                    LiquidGlassEmptyState(
                        icon = Icons.Rounded.AutoAwesome,
                        title = "Kho LDP STORE đang trống",
                        subtitle = "Kho ứng dụng đang được cập nhật. Nhấn Làm mới để tải danh sách mới nhất.",
                        actionLabel = "Làm mới",
                        onActionClick = onRefresh,
                        modifier = Modifier.padding(horizontal = 20.dp),
                        actionTestTag = "discover_refresh_empty"
                    )
                }
            }
        } else {
            if (featured.isNotEmpty()) {
                item {
                    UserBannerCarousel(
                        banners = featured,
                        onBannerClick = onAppClick
                    )
                }
            }

            if (appsOnly.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionHeader(
                            title = "Ứng dụng của bạn",
                            actionLabel = stringResource(R.string.see_all),
                            onActionClick = { onSeeAllCategories(AppType.APP) }
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            items(appsOnly, key = { it.id }) { app ->
                                CompactAppCarouselCard(
                                    app = app,
                                    rating = uiState.displayRating(app),
                                    downloadState = uiState.downloadStates[app.id] ?: AppDownloadState(totalMb = app.sizeMb),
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

            if (gamesOnly.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionHeader(
                            title = "Trò chơi của bạn",
                            actionLabel = stringResource(R.string.see_all),
                            onActionClick = { onSeeAllCategories(AppType.GAME) }
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            items(gamesOnly, key = { it.id }) { app ->
                                CompactAppCarouselCard(
                                    app = app,
                                    rating = uiState.displayRating(app),
                                    downloadState = uiState.downloadStates[app.id] ?: AppDownloadState(totalMb = app.sizeMb),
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

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = "Mới cập nhật gần đây")
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        allApps.sortedByDescending { it.updatedAt }.take(8).forEach { app ->
                            AppListRowCard(
                                app = app,
                                rating = uiState.displayRating(app),
                                downloadState = uiState.downloadStates[app.id] ?: AppDownloadState(totalMb = app.sizeMb),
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

@Composable
private fun UserBannerCarousel(
    banners: List<StoreApp>,
    onBannerClick: (StoreApp) -> Unit
) {
    val tokens = LocalLiquidGlassTokens.current
    val pagerState = rememberPagerState(pageCount = { banners.size })

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 22.dp),
            pageSpacing = 14.dp,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            val app = banners[page]
            val pageOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
            val absOffset = abs(pageOffset).coerceIn(0f, 1f)
            val cardScale = 1f - (absOffset * 0.06f)

            val heroSource = app.screenshotUris.firstOrNull().orEmpty().ifBlank { app.iconUri }
            val resolvedHero: Any? = heroSource.trim().takeIf { it.isNotEmpty() }?.let { raw ->
                if (raw.startsWith("http://") || raw.startsWith("https://") || raw.startsWith("content://")) {
                    raw
                } else {
                    File(raw).takeIf { it.exists() }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9.4f)
                    .graphicsLayer {
                        scaleX = cardScale
                        scaleY = cardScale
                    }
                    .shadow(
                        elevation = 16.dp,
                        shape = RoundedCornerShape(28.dp),
                        ambientColor = app.accentPair.start.copy(alpha = 0.45f),
                        spotColor = app.accentPair.end.copy(alpha = 0.45f)
                    )
                    .clip(RoundedCornerShape(28.dp))
                    .background(
                        Brush.linearGradient(listOf(app.accentPair.start, app.accentPair.end))
                    )
                    .clickable { onBannerClick(app) }
                    .testTag("banner_card_${app.id}")
            ) {
                if (resolvedHero != null) {
                    AsyncImage(
                        model = resolvedHero,
                        contentDescription = app.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                translationX = pageOffset * 72f
                                scaleX = 1.14f
                                scaleY = 1.14f
                            }
                    )
                }

                // Readability scrim & crisp liquid glass border
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to Color(0x22040C1A),
                                0.5f to Color(0x66040C1A),
                                1f to Color(0xD9040C1A)
                            )
                        )
                        .border(
                            width = 1.25.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.85f),
                                    Color.White.copy(alpha = 0.14f),
                                    tokens.accentTeal.copy(alpha = 0.55f)
                                )
                            ),
                            shape = RoundedCornerShape(28.dp)
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0x660B1C36))
                                .border(0.75.dp, Color.White.copy(alpha = 0.65f), CircleShape)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "NỔI BẬT",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp
                                ),
                                color = Color(0xFF7CF0FA)
                            )
                        }
                        AppIconBadge(
                            appName = app.name,
                            icon = app.fallbackIcon,
                            colorStart = app.accentPair.start,
                            colorEnd = app.accentPair.end,
                            imageModel = app.iconUri,
                            size = 44.dp,
                            cornerRadius = 12.dp,
                            modifier = Modifier.graphicsLayer { translationX = -pageOffset * 28f }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = app.name,
                                style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = app.description.ifBlank { "${app.category.labelVi} • v${app.version}" },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFE0ECFF),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(SapphireDeep, SapphireBright, VioletSoft)))
                                .border(1.dp, Color.White.copy(alpha = 0.6f), CircleShape)
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "Xem",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        if (banners.size > 1) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                banners.indices.forEach { idx ->
                    val isSelected = pagerState.currentPage == idx
                    val dotWidth by animateDpAsState(
                        targetValue = if (isSelected) 22.dp else 7.dp,
                        animationSpec = spring(),
                        label = "banner_dot_width"
                    )
                    val dotColor by animateColorAsState(
                        targetValue = if (isSelected) tokens.accentTeal else tokens.inkTertiary.copy(alpha = 0.45f),
                        label = "banner_dot_color"
                    )
                    Box(
                        modifier = Modifier
                            .height(7.dp)
                            .width(dotWidth)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                }
            }
        }
    }
}
