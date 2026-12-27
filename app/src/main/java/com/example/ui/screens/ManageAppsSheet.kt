package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.SystemUpdateAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.StoreApp
import com.example.ui.components.AppIconBadge
import com.example.ui.components.LiquidGlassBottomSheet
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassEmptyState
import com.example.ui.components.LiquidGlassPrimaryButton
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.LocalLiquidGlassTokens

@Composable
fun ManageAppsBottomSheet(
    visible: Boolean,
    apps: List<StoreApp>,
    onAddClick: () -> Unit,
    onEditClick: (StoreApp) -> Unit,
    onUpdateVersionClick: (StoreApp) -> Unit,
    onDeleteRequest: (StoreApp) -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalLiquidGlassTokens.current

    LiquidGlassBottomSheet(visible = visible, onDismiss = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Quản lý kho ứng dụng",
                        style = MaterialTheme.typography.titleLarge,
                        color = tokens.inkPrimary
                    )
                    Text(
                        text = "${apps.size} ứng dụng đã lưu",
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.inkSecondary
                    )
                }
                LiquidGlassPrimaryButton(
                    text = "Thêm",
                    icon = Icons.Rounded.Add,
                    height = 40.dp,
                    onClick = {
                        onDismiss()
                        onAddClick()
                    },
                    testTag = "manage_add_btn"
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (apps.isEmpty()) {
                LiquidGlassEmptyState(
                    icon = Icons.Rounded.Inventory2,
                    title = "Kho ứng dụng trống",
                    subtitle = "Bắt đầu thêm ứng dụng hoặc trò chơi của bạn ngay bây giờ.",
                    actionLabel = "Thêm ứng dụng đầu tiên",
                    onActionClick = {
                        onDismiss()
                        onAddClick()
                    }
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(apps, key = { it.id }) { app ->
                        LiquidGlassCard(shape = RoundedCornerShape(20.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AppIconBadge(
                                    appName = app.name,
                                    icon = app.fallbackIcon,
                                    colorStart = app.accentPair.start,
                                    colorEnd = app.accentPair.end,
                                    imageModel = app.iconUri,
                                    size = 46.dp,
                                    cornerRadius = 13.dp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = app.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = tokens.inkPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "v${app.version} (c${app.versionCode}) • ${app.category.labelVi}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = tokens.inkSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = { onUpdateVersionClick(app) },
                                    modifier = Modifier.testTag("manage_bump_${app.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.SystemUpdateAlt,
                                        contentDescription = "Cập nhật phiên bản",
                                        tint = tokens.accentTeal,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onEditClick(app) },
                                    modifier = Modifier.testTag("manage_edit_${app.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = "Chỉnh sửa",
                                        tint = tokens.inkPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteRequest(app) },
                                    modifier = Modifier.testTag("manage_delete_${app.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Xóa",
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
}

@Composable
fun UpdateVersionBottomSheet(
    visible: Boolean,
    app: StoreApp?,
    onConfirm: (newVersion: String, newVersionCode: Int, newSizeMb: Float, newUrl: String, newWhatsNew: String) -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalLiquidGlassTokens.current
    var version by remember(visible, app?.id) { mutableStateOf(app?.version ?: "") }
    var versionCodeText by remember(visible, app?.id) {
        mutableStateOf(((app?.versionCode ?: 1) + 1).toString())
    }
    var sizeText by remember(visible, app?.id) {
        mutableStateOf(if ((app?.sizeMb ?: 0f) > 0f) app?.sizeMb.toString() else "")
    }
    var url by remember(visible, app?.id) { mutableStateOf(app?.downloadUrl ?: "") }
    var whatsNew by remember(visible, app?.id) { mutableStateOf(app?.whatsNew ?: "") }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = tokens.accentTeal,
        unfocusedBorderColor = tokens.glassBorderStart,
        focusedTextColor = tokens.inkPrimary,
        unfocusedTextColor = tokens.inkPrimary
    )

    LiquidGlassBottomSheet(visible = visible && app != null, onDismiss = onDismiss) {
        val current = app ?: return@LiquidGlassBottomSheet
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Cập nhật phiên bản: ${current.name}",
                style = MaterialTheme.typography.titleLarge,
                color = tokens.inkPrimary
            )
            Text(
                text = "Phiên bản hiện tại: ${current.version} (code ${current.versionCode})",
                style = MaterialTheme.typography.bodySmall,
                color = tokens.inkSecondary
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = version,
                    onValueChange = { version = it },
                    label = { Text("Phiên bản mới *") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = fieldColors,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = versionCodeText,
                    onValueChange = { input -> versionCodeText = input.filter { it.isDigit() } },
                    label = { Text("Version Code *") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = fieldColors,
                    modifier = Modifier.weight(1f)
                )
            }
            OutlinedTextField(
                value = sizeText,
                onValueChange = { sizeText = it },
                label = { Text("Dung lượng (MB)") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = url,
                onValueChange = { url = it },
                label = { Text("Link tải APK mới") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = whatsNew,
                onValueChange = { whatsNew = it },
                label = { Text("Có gì mới trong bản này") },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(16.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(6.dp))
            LiquidGlassPrimaryButton(
                text = "Phát hành phiên bản mới",
                enabled = version.trim().isNotEmpty(),
                onClick = {
                    val parsedSize = sizeText.trim().replace(",", ".").toFloatOrNull() ?: current.sizeMb
                    val parsedCode = versionCodeText.trim().toIntOrNull()?.coerceAtLeast(1) ?: (current.versionCode + 1)
                    onConfirm(version.trim(), parsedCode, parsedSize.coerceAtLeast(0f), url.trim(), whatsNew.trim())
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "confirm_update_version"
            )
        }
    }
}
