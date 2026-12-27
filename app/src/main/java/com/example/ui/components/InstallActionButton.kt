package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppDownloadState
import com.example.data.model.InstallPhase
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.LocalLiquidGlassTokens
import com.example.ui.theme.SapphireBright
import com.example.ui.theme.SapphireDeep
import com.example.ui.theme.VioletSoft

@Composable
fun InstallActionButton(
    downloadState: AppDownloadState,
    hasDownloadUrl: Boolean,
    onInstallClick: () -> Unit,
    onCancelClick: () -> Unit,
    onOpenUrlClick: () -> Unit,
    onMarkInstalledClick: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = true,
    testTagPrefix: String = "action"
) {
    val tokens = LocalLiquidGlassTokens.current

    AnimatedContent(
        targetState = downloadState.phase,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "install_action_phase",
        modifier = modifier
    ) { phase ->
        when (phase) {
            InstallPhase.NOT_INSTALLED, InstallPhase.UPDATE_AVAILABLE -> {
                val isUpdate = phase == InstallPhase.UPDATE_AVAILABLE
                val label = when {
                    isUpdate -> stringResource(R.string.action_update)
                    hasDownloadUrl -> "Tải APK"
                    else -> "Chưa có link"
                }
                val bgBrush = when {
                    !hasDownloadUrl -> Brush.linearGradient(
                        listOf(
                            tokens.glassFillTop,
                            tokens.glassFillBottom
                        )
                    )
                    isUpdate -> Brush.linearGradient(listOf(tokens.accentTeal, SapphireBright))
                    else -> Brush.linearGradient(listOf(SapphireDeep, SapphireBright, VioletSoft))
                }
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(if (compact) 36.dp else 48.dp)
                        .widthIn(min = if (compact) 84.dp else 132.dp)
                        .clip(CircleShape)
                        .background(bgBrush)
                        .border(
                            width = 1.dp,
                            color = if (hasDownloadUrl) Color.White.copy(alpha = 0.6f) else tokens.glassBorderStart,
                            shape = CircleShape
                        )
                        .clickable(onClick = onInstallClick)
                        .testTag("${testTagPrefix}_install")
                        .padding(horizontal = if (compact) 12.dp else 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (!compact) {
                            Icon(
                                imageVector = if (hasDownloadUrl) Icons.Rounded.Download else Icons.Rounded.LinkOff,
                                contentDescription = null,
                                tint = if (hasDownloadUrl) Color.White else tokens.inkSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = if (hasDownloadUrl) Color.White else tokens.inkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            InstallPhase.DOWNLOADED -> {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(if (compact) 36.dp else 48.dp)
                        .widthIn(min = if (compact) 84.dp else 128.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(tokens.accentTeal, EmeraldSuccess)))
                        .border(1.dp, Color.White.copy(alpha = 0.65f), CircleShape)
                        .clickable(onClick = onOpenUrlClick)
                        .testTag("${testTagPrefix}_open_link")
                        .padding(horizontal = if (compact) 12.dp else 18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.OpenInNew,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (compact) "Mở URL" else "Mở liên kết tải",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                }
            }

            InstallPhase.INSTALLED -> {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(if (compact) 36.dp else 48.dp)
                        .widthIn(min = if (compact) 76.dp else 112.dp)
                        .clip(CircleShape)
                        .background(if (tokens.isDark) Color(0x3310B981) else Color(0x2210B981))
                        .border(1.dp, EmeraldSuccess.copy(alpha = 0.65f), CircleShape)
                        .clickable(onClick = if (hasDownloadUrl) onOpenUrlClick else onMarkInstalledClick)
                        .testTag("${testTagPrefix}_installed")
                        .padding(horizontal = if (compact) 14.dp else 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (compact) "Đã cài" else "Đã cài đặt",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = if (tokens.isDark) Color(0xFF6EF7C8) else Color(0xFF047857),
                        maxLines = 1
                    )
                }
            }

            InstallPhase.DOWNLOADING, InstallPhase.PAUSED -> {
                val pct = (downloadState.progress * 100).toInt().coerceIn(0, 100)
                if (compact) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(
                                progress = { downloadState.progress.coerceAtLeast(0.04f) },
                                modifier = Modifier.size(32.dp),
                                strokeWidth = 3.dp,
                                color = CyanGlow,
                                trackColor = tokens.dividerColor
                            )
                            IconButton(
                                onClick = onCancelClick,
                                modifier = Modifier.testTag("${testTagPrefix}_cancel")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.cd_cancel),
                                    tint = tokens.inkPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Text(
                            text = if (downloadState.progress > 0f) "$pct%" else "…",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = tokens.inkPrimary
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(CircleShape)
                            .background(tokens.glassFillTop)
                            .border(1.dp, tokens.accentTeal.copy(alpha = 0.65f), CircleShape)
                            .clickable(onClick = onCancelClick)
                            .testTag("${testTagPrefix}_cancel")
                            .padding(horizontal = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = null,
                                tint = tokens.inkPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Hủy tải",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = tokens.inkPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}
