package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.StoreConfig
import com.example.data.model.RemoteSyncStatus
import com.example.ui.components.LdpLogoMark
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassPrimaryButton
import com.example.ui.components.LiquidGlassSwitch
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.LocalLiquidGlassTokens
import com.example.ui.theme.SapphireBright
import com.example.ui.theme.SapphireDeep
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.VioletSoft
import com.example.ui.viewmodel.StoreUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProfileScreen(
    uiState: StoreUiState,
    listState: LazyListState,
    topPadding: PaddingValues,
    onToggleDarkMode: (Boolean) -> Unit,
    onToggleReduceBlur: (Boolean) -> Unit,
    onToggleAutoUpdate: (Boolean) -> Unit,
    onSaveRemoteFeedUrl: (String) -> Unit,
    onSyncRemoteNow: (String) -> Unit,
    onOpenManageApps: () -> Unit,
    onExportJsonClick: () -> Unit,
    onImportJsonClick: () -> Unit,
    onRequestAdminPin: () -> Unit,
    onLockAdmin: () -> Unit,
    onRequestClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalLiquidGlassTokens.current
    val prefs = uiState.preferences
    val isAdmin = StoreConfig.ENABLE_ADMIN_MODE && uiState.isAdminUnlocked
    var feedUrlInput by remember(prefs.remoteFeedUrl, isAdmin) {
        mutableStateOf(
            if (isAdmin) prefs.remoteFeedUrl.ifBlank { StoreConfig.DEFAULT_STORE_FEED_URL }
            else StoreConfig.DEFAULT_STORE_FEED_URL
        )
    }
    var versionTapCount by remember { mutableIntStateOf(0) }
    var lastTapTimeMs by remember { mutableLongStateOf(0L) }

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .testTag("profile_screen"),
        contentPadding = PaddingValues(
            top = topPadding.calculateTopPadding() + 74.dp,
            bottom = topPadding.calculateBottomPadding() + 114.dp,
            start = 16.dp,
            end = 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = stringResource(R.string.profile_title),
                style = MaterialTheme.typography.headlineMedium,
                color = tokens.inkPrimary,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }

        // User Profile & Real Stats Glass Card
        item {
            LiquidGlassCard(
                shape = RoundedCornerShape(28.dp),
                tintColor = SapphireBright
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(SapphireDeep, SapphireBright, CyanGlow, VioletSoft)
                                    )
                                )
                                .border(1.5.dp, Color.White.copy(alpha = 0.8f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isAdmin) "Quản trị viên LDP STORE" else "Thành viên LDP STORE",
                                style = MaterialTheme.typography.titleLarge,
                                color = tokens.inkPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (isAdmin) "Đang mở quyền chỉnh sửa kho" else "Kho ứng dụng chính thức",
                                style = MaterialTheme.typography.bodySmall,
                                color = tokens.inkSecondary
                            )
                        }
                        if (isAdmin) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(tokens.accentTeal.copy(alpha = 0.18f))
                                    .border(1.dp, tokens.accentTeal.copy(alpha = 0.55f), CircleShape)
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = tokens.accentTeal,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "ADMIN",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = SpaceGroteskFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = tokens.accentTeal
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    HorizontalDivider(color = tokens.dividerColor)
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StatMiniItem(value = uiState.apps.size.toString(), label = "Trong kho")
                        StatMiniItem(value = uiState.totalInstalledCount.toString(), label = "Đã cài")
                        StatMiniItem(value = uiState.totalUserReviewsCount.toString(), label = "Đánh giá")
                    }
                }
            }
        }

        // Online Remote Feed Sync Card
        item {
            Text(
                text = "Đồng bộ từ xa (Online Feed)",
                style = MaterialTheme.typography.titleMedium,
                color = tokens.inkSecondary,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            LiquidGlassCard(shape = RoundedCornerShape(24.dp), tintColor = tokens.accentTeal) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(tokens.accentTeal.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CloudSync,
                                contentDescription = null,
                                tint = tokens.accentTeal,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isAdmin) "URL kho ứng dụng (JSON)" else "Nguồn dữ liệu chính thức",
                                style = MaterialTheme.typography.titleSmall,
                                color = tokens.inkPrimary
                            )
                            val lastSyncLabel = remember(prefs.lastSyncTime, uiState.officialFeedConfigured, isAdmin) {
                                when {
                                    prefs.lastSyncTime > 0L ->
                                        "Lần cuối: " + SimpleDateFormat("HH:mm dd/MM", Locale("vi", "VN")).format(Date(prefs.lastSyncTime))
                                    isAdmin -> "Ví dụ link GitHub Raw store.json"
                                    uiState.officialFeedConfigured -> "Đồng bộ trực tiếp từ GitHub của chủ cửa hàng"
                                    else -> "Đang chờ chủ cửa hàng cập nhật nguồn dữ liệu"
                                }
                            }
                            Text(
                                text = lastSyncLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = tokens.inkSecondary
                            )
                        }
                    }

                    if (isAdmin) {
                        OutlinedTextField(
                            value = feedUrlInput,
                            onValueChange = {
                                feedUrlInput = it
                                onSaveRemoteFeedUrl(it)
                            },
                            placeholder = { Text("https://raw.githubusercontent.com/.../store.json") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = tokens.accentTeal,
                                unfocusedBorderColor = tokens.glassBorderStart,
                                focusedTextColor = tokens.inkPrimary,
                                unfocusedTextColor = tokens.inkPrimary,
                                cursorColor = tokens.accentTeal
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("remote_feed_url_input")
                        )
                    } else if (!uiState.officialFeedConfigured) {
                        Text(
                            text = "Kho ứng dụng đang được cập nhật. Nhấn Kiểm tra cập nhật ngay hoặc kéo làm mới sau khi chủ cửa hàng xuất bản danh sách.",
                            style = MaterialTheme.typography.bodySmall,
                            color = tokens.inkSecondary
                        )
                    }

                    when (val st = uiState.syncStatus) {
                        is RemoteSyncStatus.Syncing -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = tokens.accentTeal
                                )
                                Text(
                                    text = "Đang đồng bộ danh sách từ xa…",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = tokens.accentTeal
                                )
                            }
                        }
                        is RemoteSyncStatus.Success -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = EmeraldSuccess,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Đã đồng bộ ${st.totalRemote} app (${st.addedCount} mới, ${st.updatedCount} cập nhật)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EmeraldSuccess
                                )
                            }
                        }
                        is RemoteSyncStatus.Error -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = CoralDanger,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = st.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CoralDanger
                                )
                            }
                        }
                        RemoteSyncStatus.Idle -> Unit
                    }

                    LiquidGlassPrimaryButton(
                        text = if (uiState.syncStatus is RemoteSyncStatus.Syncing) "Đang kiểm tra…" else "Kiểm tra cập nhật ngay",
                        icon = Icons.Rounded.Refresh,
                        enabled = uiState.syncStatus !is RemoteSyncStatus.Syncing,
                        onClick = { onSyncRemoteNow(feedUrlInput) },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "check_updates_now_button"
                    )
                }
            }
        }

        // Kho ứng dụng & Sao lưu JSON (Chỉ hiển thị khi đã mở khóa Admin)
        if (isAdmin) {
            item {
                Text(
                    text = "Quản trị kho ứng dụng",
                    style = MaterialTheme.typography.titleMedium,
                    color = tokens.inkSecondary,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                LiquidGlassCard(shape = RoundedCornerShape(24.dp)) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        SettingActionRow(
                            icon = Icons.Rounded.Inventory2,
                            iconTint = tokens.accentTeal,
                            title = "Quản lý kho ứng dụng",
                            subtitle = "Thêm, sửa, xóa hoặc phát hành bản mới (${uiState.apps.size} app)",
                            onClick = onOpenManageApps,
                            testTag = "manage_apps_row"
                        )
                        HorizontalDivider(color = tokens.dividerColor, modifier = Modifier.padding(horizontal = 16.dp))
                        SettingActionRow(
                            icon = Icons.Rounded.FileDownload,
                            iconTint = SapphireBright,
                            title = "Xuất danh sách JSON",
                            subtitle = "Sao lưu hoặc dán vào store.json trên GitHub",
                            onClick = onExportJsonClick,
                            testTag = "export_json_row"
                        )
                        HorizontalDivider(color = tokens.dividerColor, modifier = Modifier.padding(horizontal = 16.dp))
                        SettingActionRow(
                            icon = Icons.Rounded.FileUpload,
                            iconTint = VioletSoft,
                            title = "Nhập danh sách JSON",
                            subtitle = "Nạp hàng loạt ứng dụng từ tệp JSON sao lưu",
                            onClick = onImportJsonClick,
                            testTag = "import_json_row"
                        )
                        HorizontalDivider(color = tokens.dividerColor, modifier = Modifier.padding(horizontal = 16.dp))
                        SettingActionRow(
                            icon = Icons.Rounded.Lock,
                            iconTint = CoralDanger,
                            title = "Khóa quyền Admin",
                            subtitle = "Quay về chế độ chỉ xem an toàn ngay lập tức",
                            onClick = onLockAdmin,
                            testTag = "lock_admin_row"
                        )
                    }
                }
            }
        }

        // Appearance & Bouncing Liquid Glass Switches
        item {
            Text(
                text = stringResource(R.string.profile_section_appearance),
                style = MaterialTheme.typography.titleMedium,
                color = tokens.inkSecondary,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            LiquidGlassCard(shape = RoundedCornerShape(24.dp)) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    SettingSwitchRow(
                        icon = if (prefs.darkMode) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                        title = stringResource(R.string.profile_dark_mode),
                        subtitle = stringResource(R.string.profile_dark_mode_sub),
                        checked = prefs.darkMode,
                        onCheckedChange = onToggleDarkMode,
                        testTag = "switch_dark_mode"
                    )
                    HorizontalDivider(color = tokens.dividerColor, modifier = Modifier.padding(horizontal = 16.dp))
                    SettingSwitchRow(
                        icon = Icons.Rounded.Speed,
                        title = stringResource(R.string.profile_reduce_blur),
                        subtitle = stringResource(R.string.profile_reduce_blur_sub),
                        checked = prefs.reduceBlur,
                        onCheckedChange = onToggleReduceBlur,
                        testTag = "switch_reduce_blur"
                    )
                    HorizontalDivider(color = tokens.dividerColor, modifier = Modifier.padding(horizontal = 16.dp))
                    SettingSwitchRow(
                        icon = Icons.Rounded.SystemUpdate,
                        title = stringResource(R.string.profile_auto_update),
                        subtitle = stringResource(R.string.profile_auto_update_sub),
                        checked = prefs.autoUpdate,
                        onCheckedChange = onToggleAutoUpdate,
                        testTag = "switch_auto_update"
                    )
                }
            }
        }

        // Data & Info
        item {
            LiquidGlassCard(shape = RoundedCornerShape(24.dp)) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    SettingActionRow(
                        icon = Icons.Rounded.DeleteSweep,
                        iconTint = tokens.accentViolet,
                        title = stringResource(R.string.profile_clear_history),
                        subtitle = stringResource(R.string.profile_clear_history_sub, uiState.searchHistory.size),
                        onClick = onRequestClearHistory,
                        testTag = "clear_search_history_row"
                    )
                    HorizontalDivider(color = tokens.dividerColor, modifier = Modifier.padding(horizontal = 16.dp))
                    val canTapForAdmin = StoreConfig.ENABLE_ADMIN_MODE && !isAdmin
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (canTapForAdmin) {
                                    Modifier.clickable {
                                        val now = System.currentTimeMillis()
                                        versionTapCount = if (now - lastTapTimeMs <= 2500L) versionTapCount + 1 else 1
                                        lastTapTimeMs = now
                                        if (versionTapCount >= StoreConfig.ADMIN_TAP_COUNT_TO_UNLOCK) {
                                            versionTapCount = 0
                                            onRequestAdminPin()
                                        }
                                    }
                                } else Modifier
                            )
                            .testTag("profile_version_row")
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = tokens.accentTeal,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Phiên bản LDP STORE",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = tokens.inkPrimary
                                )
                                Text(
                                    text = "3.0.0 (Clear Liquid Glass)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = tokens.inkSecondary
                                )
                            }
                        }
                        LdpLogoMark(badgeSize = 30.dp, showStoreText = false)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatMiniItem(value: String, label: String) {
    val tokens = LocalLiquidGlassTokens.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold
            ),
            color = tokens.accentTeal
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = tokens.inkSecondary
        )
    }
}

@Composable
private fun SettingSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    val tokens = LocalLiquidGlassTokens.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(tokens.accentBlue.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tokens.accentTeal,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = tokens.inkPrimary)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = tokens.inkSecondary)
        }
        Spacer(modifier = Modifier.width(10.dp))
        LiquidGlassSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            testTag = testTag
        )
    }
}

@Composable
private fun SettingActionRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    val tokens = LocalLiquidGlassTokens.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(testTag)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(iconTint.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = tokens.inkPrimary)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = tokens.inkSecondary)
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = tokens.inkTertiary,
            modifier = Modifier.size(20.dp)
        )
    }
}
