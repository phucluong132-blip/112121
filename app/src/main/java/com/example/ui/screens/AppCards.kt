package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppDownloadState
import com.example.data.model.StoreApp
import com.example.ui.components.AppIconBadge
import com.example.ui.components.InstallActionButton
import com.example.ui.components.LiquidGlassCard
import com.example.ui.theme.AmberStar
import com.example.ui.theme.LocalLiquidGlassTokens
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.viewmodel.formatMb
import java.util.Locale

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    val tokens = LocalLiquidGlassTokens.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = tokens.inkPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (actionLabel != null && onActionClick != null) {
            TextButton(onClick = onActionClick) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = tokens.accentTeal
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = tokens.accentTeal,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun CompactAppCarouselCard(
    app: StoreApp,
    rating: Float?,
    downloadState: AppDownloadState,
    onClick: () -> Unit,
    onInstallClick: () -> Unit,
    onCancelClick: () -> Unit,
    onOpenUrlClick: () -> Unit,
    onMarkInstalledClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalLiquidGlassTokens.current

    LiquidGlassCard(
        modifier = modifier
            .width(176.dp)
            .testTag("app_card_${app.id}"),
        shape = RoundedCornerShape(24.dp),
        tintColor = app.accentPair.start,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                AppIconBadge(
                    appName = app.name,
                    icon = app.fallbackIcon,
                    colorStart = app.accentPair.start,
                    colorEnd = app.accentPair.end,
                    imageModel = app.iconUri,
                    size = 56.dp,
                    cornerRadius = 16.dp
                )
                if (rating != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = AmberStar,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = String.format(Locale.US, "%.1f", rating),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = SpaceGroteskFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = tokens.inkPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = app.name,
                style = MaterialTheme.typography.titleMedium,
                color = tokens.inkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = app.category.labelVi,
                style = MaterialTheme.typography.bodySmall,
                color = tokens.inkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (app.sizeMb > 0f) formatMb(app.sizeMb) else "v${app.version}",
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.inkTertiary
                )
                InstallActionButton(
                    downloadState = downloadState,
                    hasDownloadUrl = app.downloadUrl.isNotBlank(),
                    onInstallClick = onInstallClick,
                    onCancelClick = onCancelClick,
                    onOpenUrlClick = onOpenUrlClick,
                    onMarkInstalledClick = onMarkInstalledClick,
                    compact = true,
                    testTagPrefix = "card_${app.id}"
                )
            }
        }
    }
}

@Composable
fun AppListRowCard(
    app: StoreApp,
    rating: Float?,
    downloadState: AppDownloadState,
    onClick: () -> Unit,
    onInstallClick: () -> Unit,
    onCancelClick: () -> Unit,
    onOpenUrlClick: () -> Unit,
    onMarkInstalledClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitleOverride: String? = null,
    trailingExtra: (@Composable () -> Unit)? = null
) {
    val tokens = LocalLiquidGlassTokens.current

    LiquidGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("app_row_${app.id}"),
        shape = RoundedCornerShape(22.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppIconBadge(
                appName = app.name,
                icon = app.fallbackIcon,
                colorStart = app.accentPair.start,
                colorEnd = app.accentPair.end,
                imageModel = app.iconUri,
                size = 56.dp,
                cornerRadius = 15.dp
            )
            Spacer(modifier = Modifier.width(14.dp))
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
                    text = subtitleOverride ?: listOfNotNull(
                        app.category.labelVi,
                        app.developer.takeIf { it.isNotBlank() }
                    ).joinToString(" • "),
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.inkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (rating != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = AmberStar,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = String.format(Locale.US, "%.1f", rating),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = SpaceGroteskFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = tokens.inkPrimary
                            )
                        }
                        Text("•", style = MaterialTheme.typography.labelSmall, color = tokens.inkTertiary)
                    }
                    Text(
                        text = "v${app.version}",
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.inkSecondary
                    )
                    if (app.sizeMb > 0f) {
                        Text("•", style = MaterialTheme.typography.labelSmall, color = tokens.inkTertiary)
                        Text(
                            text = formatMb(app.sizeMb),
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.inkTertiary
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            if (trailingExtra != null) {
                trailingExtra()
            } else {
                InstallActionButton(
                    downloadState = downloadState,
                    hasDownloadUrl = app.downloadUrl.isNotBlank(),
                    onInstallClick = onInstallClick,
                    onCancelClick = onCancelClick,
                    onOpenUrlClick = onOpenUrlClick,
                    onMarkInstalledClick = onMarkInstalledClick,
                    compact = true,
                    testTagPrefix = "row_${app.id}"
                )
            }
        }
    }
}
