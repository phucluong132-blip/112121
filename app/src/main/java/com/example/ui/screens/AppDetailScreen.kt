package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SystemUpdateAlt
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AppDownloadState
import com.example.data.model.AppReview
import com.example.data.model.InstallPhase
import com.example.data.model.StoreApp
import com.example.ui.components.AmbientMeshBackground
import com.example.ui.components.AppIconBadge
import com.example.ui.components.InstallActionButton
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.LiquidProgressBar
import com.example.ui.theme.AmberStar
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.LocalLiquidGlassTokens
import com.example.ui.theme.SapphireBright
import com.example.ui.theme.SapphireDeep
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.viewmodel.StoreUiState
import com.example.ui.viewmodel.formatMb
import java.io.File
import java.util.Locale

@Composable
fun AppDetailScreen(
    app: StoreApp?,
    uiState: StoreUiState,
    onBack: () -> Unit,
    onInstallClick: (StoreApp) -> Unit,
    onCancelClick: (String) -> Unit,
    onOpenUrlClick: (StoreApp) -> Unit,
    onMarkInstalledClick: (StoreApp) -> Unit,
    onUninstallRequest: (StoreApp) -> Unit,
    onEditClick: (StoreApp) -> Unit,
    onUpdateVersionClick: (StoreApp) -> Unit,
    onDeleteAppRequest: (StoreApp) -> Unit,
    onWriteReviewClick: (StoreApp) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalLiquidGlassTokens.current

    if (app != null) {
        BackHandler(onBack = onBack)
    }

    AnimatedVisibility(
        visible = app != null,
        enter = slideInHorizontally(
            initialOffsetX = { it / 4 },
            animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow)
        ) + scaleIn(initialScale = 0.94f) + fadeIn(),
        exit = slideOutHorizontally(
            targetOffsetX = { it / 4 },
            animationSpec = spring(stiffness = Spring.StiffnessMedium)
        ) + scaleOut(targetScale = 0.96f) + fadeOut(),
        modifier = modifier.fillMaxSize()
    ) {
        val currentApp = app ?: return@AnimatedVisibility
        val state = uiState.downloadStates[currentApp.id] ?: AppDownloadState(totalMb = currentApp.sizeMb)
        val rating = uiState.displayRating(currentApp)
        val totalReviews = uiState.totalReviews(currentApp)
        val reviews = uiState.reviewsFor(currentApp)
        val hasUrl = currentApp.downloadUrl.isNotBlank()

        Box(modifier = Modifier.fillMaxSize()) {
            AmbientMeshBackground()

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .testTag("app_detail_screen"),
                contentPadding = PaddingValues(top = 86.dp, bottom = 42.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Hero Header Card
                item {
                    LiquidGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(28.dp),
                        tintColor = currentApp.accentPair.start
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AppIconBadge(
                                    appName = currentApp.name,
                                    icon = currentApp.fallbackIcon,
                                    colorStart = currentApp.accentPair.start,
                                    colorEnd = currentApp.accentPair.end,
                                    imageModel = currentApp.iconUri,
                                    size = 78.dp,
                                    cornerRadius = 22.dp
                                )
                                Spacer(modifier = Modifier.width(16.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = currentApp.name,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = tokens.inkPrimary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (currentApp.developer.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = currentApp.developer,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = tokens.accentTeal
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = listOfNotNull(
                                            currentApp.category.labelVi,
                                            currentApp.packageName.takeIf { it.isNotBlank() }
                                        ).joinToString(" • "),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = tokens.inkSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                InstallActionButton(
                                    downloadState = state,
                                    hasDownloadUrl = hasUrl,
                                    onInstallClick = { onInstallClick(currentApp) },
                                    onCancelClick = { onCancelClick(currentApp.id) },
                                    onOpenUrlClick = { onOpenUrlClick(currentApp) },
                                    onMarkInstalledClick = { onMarkInstalledClick(currentApp) },
                                    compact = false,
                                    testTagPrefix = "detail_${currentApp.id}",
                                    modifier = Modifier.weight(1f)
                                )
                                if (hasUrl) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(tokens.glassFillTop)
                                            .border(1.dp, tokens.glassBorderStart, CircleShape)
                                            .clickable { onOpenUrlClick(currentApp) }
                                            .testTag("detail_open_browser"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.OpenInNew,
                                            contentDescription = "Mở liên kết trong trình duyệt",
                                            tint = tokens.accentTeal,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }

                            // Quick Mark Installed / Uninstall secondary actions
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val isInstalled = state.phase == InstallPhase.INSTALLED || state.phase == InstallPhase.UPDATE_AVAILABLE
                                if (!isInstalled) {
                                    SmallGlassActionPill(
                                        label = "Đánh dấu đã cài",
                                        icon = Icons.Rounded.CheckCircle,
                                        tint = EmeraldSuccess,
                                        onClick = { onMarkInstalledClick(currentApp) },
                                        modifier = Modifier.weight(1f)
                                    )
                                } else {
                                    SmallGlassActionPill(
                                        label = "Gỡ khỏi thư viện",
                                        icon = Icons.Rounded.DeleteOutline,
                                        tint = CoralDanger,
                                        onClick = { onUninstallRequest(currentApp) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (uiState.isAdminUnlocked) {
                                    SmallGlassActionPill(
                                        label = "Cập nhật bản mới",
                                        icon = Icons.Rounded.SystemUpdateAlt,
                                        tint = tokens.accentTeal,
                                        onClick = { onUpdateVersionClick(currentApp) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            // Real Download Progress Bar
                            if (state.phase == InstallPhase.DOWNLOADING) {
                                val pct = (state.progress * 100).toInt().coerceIn(0, 100)
                                Spacer(modifier = Modifier.height(14.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${formatMb(state.downloadedMb)} • ${state.speedLabel}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = tokens.inkSecondary
                                    )
                                    Text(
                                        text = if (state.progress > 0f) "$pct%" else "…",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = SpaceGroteskFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = tokens.accentTeal
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                LiquidProgressBar(
                                    progress = state.progress,
                                    isIndeterminate = state.progress <= 0f,
                                    height = 11.dp
                                )
                            }
                        }
                    }
                }

                // 3-Metric Real Glass Strip
                item {
                    LiquidGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(22.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 14.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            DetailMetricItem(
                                value = if (rating != null) String.format(Locale.US, "%.1f ★", rating) else "—",
                                label = if (totalReviews > 0) "$totalReviews đánh giá" else "Chưa đánh giá",
                                highlightColor = if (rating != null) AmberStar else null
                            )
                            DetailMetricItem(
                                value = formatMb(currentApp.sizeMb),
                                label = stringResource(R.string.detail_size)
                            )
                            DetailMetricItem(
                                value = "${currentApp.version} (c${currentApp.versionCode})",
                                label = stringResource(R.string.detail_version)
                            )
                        }
                    }
                }

                // Real PackageManager installed status banner
                if (state.isDetectedOnDevice && state.installedVersionCode != null) {
                    val hasRealUpdate = currentApp.versionCode.toLong() > state.installedVersionCode
                    item {
                        LiquidGlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            shape = RoundedCornerShape(20.dp),
                            tintColor = if (hasRealUpdate) tokens.accentTeal else EmeraldSuccess
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (hasRealUpdate) Icons.Rounded.SystemUpdateAlt else Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = if (hasRealUpdate) tokens.accentTeal else EmeraldSuccess,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = if (hasRealUpdate) {
                                        "Đã phát hiện bản cũ trên máy: v${state.installedVersion ?: ""} (code ${state.installedVersionCode}) → Có bản mới v${currentApp.version} (code ${currentApp.versionCode})"
                                    } else {
                                        "Đã cài trên thiết bị: v${state.installedVersion ?: ""} (code ${state.installedVersionCode}) — Đang ở bản mới nhất"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = tokens.inkPrimary
                                )
                            }
                        }
                    }
                }

                // APK Link Info Card
                if (hasUrl) {
                    item {
                        LiquidGlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            shape = RoundedCornerShape(20.dp),
                            onClick = { onOpenUrlClick(currentApp) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.OpenInNew,
                                    contentDescription = null,
                                    tint = tokens.accentTeal,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Liên kết tải APK",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = tokens.inkSecondary
                                    )
                                    Text(
                                        text = currentApp.downloadUrl,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = tokens.accentTeal,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                // Real Screenshots Gallery
                if (currentApp.screenshotUris.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = stringResource(R.string.detail_screenshots),
                                style = MaterialTheme.typography.titleLarge,
                                color = tokens.inkPrimary,
                                modifier = Modifier.padding(horizontal = 20.dp)
                            )
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                itemsIndexed(currentApp.screenshotUris) { index, uriStr ->
                                    val model: Any? = uriStr.trim().takeIf { it.isNotEmpty() }?.let { raw ->
                                        if (raw.startsWith("http://") || raw.startsWith("https://") || raw.startsWith("content://")) {
                                            raw
                                        } else {
                                            File(raw).takeIf { it.exists() }
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .width(230.dp)
                                            .height(150.dp)
                                            .clip(RoundedCornerShape(22.dp))
                                            .background(tokens.glassFillTop)
                                            .border(1.dp, tokens.glassBorderStart, RoundedCornerShape(22.dp))
                                    ) {
                                        if (model != null) {
                                            AsyncImage(
                                                model = model,
                                                contentDescription = stringResource(R.string.cd_screenshot, index + 1, currentApp.name),
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Description & What's New
                if (currentApp.description.isNotBlank() || currentApp.whatsNew.isNotBlank()) {
                    item {
                        LiquidGlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            shape = RoundedCornerShape(24.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                if (currentApp.description.isNotBlank()) {
                                    Text(
                                        text = stringResource(R.string.detail_about),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = tokens.inkPrimary
                                    )
                                    Text(
                                        text = currentApp.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = tokens.inkSecondary
                                    )
                                }
                                if (currentApp.description.isNotBlank() && currentApp.whatsNew.isNotBlank()) {
                                    HorizontalDivider(color = tokens.dividerColor)
                                }
                                if (currentApp.whatsNew.isNotBlank()) {
                                    Text(
                                        text = stringResource(R.string.detail_whats_new),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = tokens.inkPrimary
                                    )
                                    Text(
                                        text = currentApp.whatsNew,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = tokens.inkSecondary
                                    )
                                }
                            }
                        }
                    }
                }

                // Reviews
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(R.string.detail_reviews),
                                style = MaterialTheme.typography.titleLarge,
                                color = tokens.inkPrimary
                            )
                            Box(
                                modifier = Modifier
                                    .height(40.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(SapphireDeep, SapphireBright)))
                                    .border(1.dp, Color.White.copy(alpha = 0.55f), CircleShape)
                                    .clickable { onWriteReviewClick(currentApp) }
                                    .testTag("write_review_button")
                                    .padding(horizontal = 14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.RateReview,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.detail_write_review),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        if (reviews.isEmpty()) {
                            LiquidGlassCard(shape = RoundedCornerShape(20.dp)) {
                                Text(
                                    text = stringResource(R.string.detail_no_reviews),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = tokens.inkSecondary,
                                    modifier = Modifier.padding(18.dp)
                                )
                            }
                        } else {
                            reviews.forEach { review ->
                                ReviewCard(review = review)
                            }
                        }
                    }
                }
            }

            // Floating Glass Top Bar for Detail Screen with Edit & Delete
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                LiquidGlassSurface(
                    modifier = Modifier.size(48.dp),
                    shape = CircleShape,
                    strongFrost = true,
                    frostBoost = 0.45f
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("detail_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = tokens.inkPrimary
                        )
                    }
                }

                if (uiState.isAdminUnlocked) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        LiquidGlassSurface(
                            modifier = Modifier.size(48.dp),
                            shape = CircleShape,
                            strongFrost = true,
                            frostBoost = 0.45f
                        ) {
                            IconButton(
                                onClick = { onEditClick(currentApp) },
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("detail_edit_app")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = "Chỉnh sửa ứng dụng",
                                    tint = tokens.accentTeal,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        LiquidGlassSurface(
                            modifier = Modifier.size(48.dp),
                            shape = CircleShape,
                            strongFrost = true,
                            frostBoost = 0.45f
                        ) {
                            IconButton(
                                onClick = { onDeleteAppRequest(currentApp) },
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("detail_delete_app")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Xóa ứng dụng khỏi kho",
                                    tint = CoralDanger,
                                    modifier = Modifier.size(20.dp)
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
private fun SmallGlassActionPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalLiquidGlassTokens.current
    Box(
        modifier = modifier
            .height(40.dp)
            .clip(CircleShape)
            .background(tokens.glassFillTop)
            .border(1.dp, tint.copy(alpha = 0.45f), CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = tokens.inkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DetailMetricItem(
    value: String,
    label: String,
    highlightColor: Color? = null
) {
    val tokens = LocalLiquidGlassTokens.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold
            ),
            color = highlightColor ?: tokens.inkPrimary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = tokens.inkSecondary
        )
    }
}

@Composable
private fun ReviewCard(review: AppReview) {
    val tokens = LocalLiquidGlassTokens.current
    LiquidGlassCard(shape = RoundedCornerShape(20.dp)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(tokens.accentTeal.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = review.author.firstOrNull()?.uppercase() ?: "U",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = tokens.accentTeal
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = review.author,
                            style = MaterialTheme.typography.titleSmall,
                            color = tokens.inkPrimary
                        )
                        Text(
                            text = review.dateLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.inkTertiary
                        )
                    }
                }
                Row {
                    repeat(5) { idx ->
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = if (idx < review.rating) AmberStar else tokens.dividerColor,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = review.comment,
                style = MaterialTheme.typography.bodyMedium,
                color = tokens.inkSecondary
            )
        }
    }
}
