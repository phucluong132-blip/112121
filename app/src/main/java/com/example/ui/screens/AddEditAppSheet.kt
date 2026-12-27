package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AppCategory
import com.example.data.model.AppType
import com.example.data.model.StoreAccentPalettes
import com.example.data.model.StoreApp
import com.example.ui.components.AmbientMeshBackground
import com.example.ui.components.AppIconBadge
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassPrimaryButton
import com.example.ui.components.LiquidGlassSegmentedToggle
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.LiquidGlassSwitch
import com.example.ui.theme.LocalLiquidGlassTokens
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID

@Composable
fun AddEditAppScreen(
    visible: Boolean,
    editingApp: StoreApp?,
    onCopyImage: suspend (android.content.Context, Uri) -> String?,
    onSave: (app: StoreApp, isEditing: Boolean) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalLiquidGlassTokens.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    if (visible) {
        BackHandler(onBack = onDismiss)
    }

    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(
            initialOffsetY = { it / 5 },
            animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow)
        ) + fadeIn(),
        exit = slideOutVertically(
            targetOffsetY = { it / 5 },
            animationSpec = spring(stiffness = Spring.StiffnessMedium)
        ) + fadeOut(),
        modifier = modifier.fillMaxSize()
    ) {
        val key = editingApp?.id ?: "new_app"
        var name by remember(visible, key) { mutableStateOf(editingApp?.name ?: "") }
        var developer by remember(visible, key) { mutableStateOf(editingApp?.developer ?: "") }
        var appType by remember(visible, key) { mutableStateOf(editingApp?.type ?: AppType.APP) }
        var category by remember(visible, key) {
            mutableStateOf(editingApp?.category ?: AppCategory.UTILITIES)
        }
        var packageName by remember(visible, key) { mutableStateOf(editingApp?.packageName ?: "") }
        var version by remember(visible, key) { mutableStateOf(editingApp?.version ?: "1.0.0") }
        var versionCodeText by remember(visible, key) {
            mutableStateOf((editingApp?.versionCode ?: 1).toString())
        }
        var sizeText by remember(visible, key) {
            mutableStateOf(if ((editingApp?.sizeMb ?: 0f) > 0f) editingApp?.sizeMb.toString() else "")
        }
        var description by remember(visible, key) { mutableStateOf(editingApp?.description ?: "") }
        var whatsNew by remember(visible, key) { mutableStateOf(editingApp?.whatsNew ?: "") }
        var downloadUrl by remember(visible, key) { mutableStateOf(editingApp?.downloadUrl ?: "") }
        var iconUri by remember(visible, key) { mutableStateOf(editingApp?.iconUri ?: "") }
        var isFeatured by remember(visible, key) { mutableStateOf(editingApp?.isFeaturedBanner ?: false) }
        var accentIndex by remember(visible, key) { mutableIntStateOf(editingApp?.accentColorIndex ?: 0) }
        var newShotUrl by remember(visible, key) { mutableStateOf("") }
        val screenshots = remember(visible, key) {
            mutableStateListOf<String>().apply {
                editingApp?.screenshotUris?.let { addAll(it) }
            }
        }

        val iconPickerLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.PickVisualMedia()
        ) { uri ->
            if (uri != null) {
                scope.launch {
                    val savedPath = onCopyImage(context, uri)
                    if (savedPath != null) {
                        iconUri = savedPath
                    }
                }
            }
        }

        val screenshotsPickerLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.PickMultipleVisualMedia(maxItems = 6)
        ) { uris ->
            if (uris.isNotEmpty()) {
                scope.launch {
                    uris.forEach { uri ->
                        val savedPath = onCopyImage(context, uri)
                        if (savedPath != null) screenshots.add(savedPath)
                    }
                }
            }
        }

        val fieldColors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = tokens.accentTeal,
            unfocusedBorderColor = tokens.glassBorderStart,
            focusedLabelColor = tokens.accentTeal,
            unfocusedLabelColor = tokens.inkSecondary,
            focusedTextColor = tokens.inkPrimary,
            unfocusedTextColor = tokens.inkPrimary,
            cursorColor = tokens.accentTeal
        )

        val categoriesForType = remember(appType) {
            AppCategory.entries.filter { it.type == appType }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            AmbientMeshBackground()

            Column(modifier = Modifier.fillMaxSize()) {
                // Opaque-frosted Liquid Glass Header with statusBarsPadding so fields never overlap
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    tokens.canvasTop.copy(alpha = 0.94f),
                                    tokens.canvasMid.copy(alpha = 0.88f)
                                )
                            )
                        )
                        .statusBarsPadding()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        LiquidGlassSurface(
                            modifier = Modifier.size(48.dp),
                            shape = CircleShape,
                            strongFrost = true,
                            frostBoost = 0.55f
                        ) {
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("form_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = stringResource(R.string.cd_back),
                                    tint = tokens.inkPrimary
                                )
                            }
                        }
                        Text(
                            text = if (editingApp != null) "Chỉnh sửa ứng dụng" else "Thêm ứng dụng mới",
                            style = MaterialTheme.typography.titleLarge,
                            color = tokens.inkPrimary
                        )
                    }
                    HorizontalDivider(color = tokens.dividerColor)
                }

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clipToBounds()
                        .imePadding()
                        .navigationBarsPadding()
                        .testTag("add_edit_app_screen"),
                    contentPadding = PaddingValues(
                        top = 14.dp,
                        bottom = 36.dp,
                        start = 16.dp,
                        end = 16.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                // Live Icon Preview & Color Accent Picker
                item {
                    LiquidGlassCard(shape = RoundedCornerShape(26.dp)) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                val palette = StoreAccentPalettes[accentIndex.mod(StoreAccentPalettes.size)]
                                AppIconBadge(
                                    appName = name.ifBlank { "App" },
                                    icon = category.defaultIcon,
                                    colorStart = palette.start,
                                    colorEnd = palette.end,
                                    imageModel = iconUri,
                                    size = 64.dp,
                                    cornerRadius = 18.dp
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (editingApp != null) "Chỉnh sửa ứng dụng" else "Thêm ứng dụng mới",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = tokens.inkPrimary
                                    )
                                    Text(
                                        text = "Chọn ảnh icon từ thư viện hoặc nhập URL",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = tokens.inkSecondary
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .height(40.dp)
                                        .clip(CircleShape)
                                        .background(tokens.accentBlue.copy(alpha = 0.2f))
                                        .border(1.dp, tokens.accentTeal.copy(alpha = 0.55f), CircleShape)
                                        .clickable {
                                            iconPickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        }
                                        .testTag("pick_icon_button")
                                        .padding(horizontal = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.AddPhotoAlternate,
                                            contentDescription = null,
                                            tint = tokens.accentTeal,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Chọn ảnh",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = tokens.inkPrimary
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = iconUri,
                                onValueChange = { iconUri = it },
                                label = { Text("URL ảnh Icon (hoặc dùng ảnh vừa chọn)") },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Màu nhấn:", style = MaterialTheme.typography.labelMedium, color = tokens.inkSecondary)
                                StoreAccentPalettes.forEachIndexed { idx, pair ->
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(Brush.linearGradient(listOf(pair.start, pair.end)))
                                            .border(
                                                width = if (idx == accentIndex) 2.5.dp else 1.dp,
                                                color = if (idx == accentIndex) Color.White else Color.White.copy(alpha = 0.35f),
                                                shape = CircleShape
                                            )
                                            .clickable { accentIndex = idx }
                                    )
                                }
                            }
                        }
                    }
                }

                // Core Info Form
                item {
                    LiquidGlassCard(shape = RoundedCornerShape(26.dp)) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                label = { Text("Tên ứng dụng *") },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                colors = fieldColors,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("form_app_name")
                            )
                            OutlinedTextField(
                                value = developer,
                                onValueChange = { developer = it },
                                label = { Text("Nhà phát triển") },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )

                            LiquidGlassSegmentedToggle(
                                items = AppType.entries,
                                selectedItem = appType,
                                labelOf = { it.labelVi },
                                onSelect = { newType ->
                                    appType = newType
                                    if (category.type != newType) {
                                        category = AppCategory.entries.first { it.type == newType }
                                    }
                                },
                                height = 46.dp,
                                testTagPrefix = "form_type"
                            )

                            Text("Danh mục", style = MaterialTheme.typography.labelMedium, color = tokens.inkSecondary)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(categoriesForType) { cat ->
                                    GlassFilterChip(
                                        label = cat.labelVi,
                                        selected = category == cat,
                                        onClick = { category = cat }
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = packageName,
                                onValueChange = { packageName = it },
                                label = { Text("Package Name (vd: com.ldp.myapp)") },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = version,
                                    onValueChange = { version = it },
                                    label = { Text("Phiên bản *") },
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
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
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
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                shape = RoundedCornerShape(16.dp),
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // APK Link & Featured Banner Switch
                item {
                    LiquidGlassCard(shape = RoundedCornerShape(26.dp)) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = downloadUrl,
                                onValueChange = { downloadUrl = it },
                                label = { Text("Link tải APK trực tiếp (URL GitHub Releases…)") },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                colors = fieldColors,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("form_download_url")
                            )
                            OutlinedTextField(
                                value = description,
                                onValueChange = { description = it },
                                label = { Text("Mô tả chi tiết") },
                                minLines = 3,
                                maxLines = 5,
                                shape = RoundedCornerShape(16.dp),
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = whatsNew,
                                onValueChange = { whatsNew = it },
                                label = { Text("Có gì mới") },
                                minLines = 2,
                                maxLines = 4,
                                shape = RoundedCornerShape(16.dp),
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { isFeatured = !isFeatured }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Hiển thị lên Banner nổi bật",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = tokens.inkPrimary
                                    )
                                    Text(
                                        text = "Đưa ứng dụng lên Carousel lớn ở màn hình Khám phá",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = tokens.inkSecondary
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                LiquidGlassSwitch(
                                    checked = isFeatured,
                                    onCheckedChange = { isFeatured = it },
                                    testTag = "form_featured_switch"
                                )
                            }
                        }
                    }
                }

                // Screenshots Picker (URL + Android Photo Picker)
                item {
                    LiquidGlassCard(shape = RoundedCornerShape(26.dp)) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Ảnh chụp màn hình (${screenshots.size})",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = tokens.inkPrimary
                                )
                                Box(
                                    modifier = Modifier
                                        .height(36.dp)
                                        .clip(CircleShape)
                                        .background(tokens.accentBlue.copy(alpha = 0.2f))
                                        .border(1.dp, tokens.accentTeal.copy(alpha = 0.5f), CircleShape)
                                        .clickable {
                                            screenshotsPickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        }
                                        .padding(horizontal = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "+ Thư viện ảnh",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = tokens.accentTeal
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = newShotUrl,
                                    onValueChange = { newShotUrl = it },
                                    placeholder = { Text("Dán URL ảnh rồi nhấn Thêm") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(16.dp),
                                    colors = fieldColors,
                                    modifier = Modifier.weight(1f)
                                )
                                Box(
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clip(CircleShape)
                                        .background(tokens.glassFillTop)
                                        .border(1.dp, tokens.glassBorderStart, CircleShape)
                                        .clickable {
                                            val url = newShotUrl.trim()
                                            if (url.isNotEmpty()) {
                                                screenshots.add(url)
                                                newShotUrl = ""
                                            }
                                        }
                                        .padding(horizontal = 14.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Thêm",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = tokens.inkPrimary
                                    )
                                }
                            }

                            if (screenshots.isNotEmpty()) {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    itemsIndexed(screenshots) { idx, uriStr ->
                                        val model: Any? = uriStr.trim().takeIf { it.isNotEmpty() }?.let { raw ->
                                            if (raw.startsWith("http://") || raw.startsWith("https://") || raw.startsWith("content://")) {
                                                raw
                                            } else File(raw).takeIf { it.exists() }
                                        }
                                        Box(
                                            modifier = Modifier
                                                .width(120.dp)
                                                .height(82.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(tokens.glassFillTop)
                                                .border(1.dp, tokens.glassBorderStart, RoundedCornerShape(14.dp))
                                        ) {
                                            if (model != null) {
                                                AsyncImage(
                                                    model = model,
                                                    contentDescription = "Screenshot ${idx + 1}",
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(4.dp)
                                                    .size(24.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(0xAA000000))
                                                    .clickable { screenshots.removeAt(idx) },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Close,
                                                    contentDescription = "Xóa ảnh",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Save Button
                item {
                    val canSave = name.trim().isNotEmpty() && version.trim().isNotEmpty()
                    LiquidGlassPrimaryButton(
                        text = if (editingApp != null) "Lưu thay đổi" else "Thêm vào LDP STORE",
                        icon = Icons.Rounded.Save,
                        enabled = canSave,
                        height = 54.dp,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            val now = System.currentTimeMillis()
                            val parsedSize = sizeText.trim().replace(",", ".").toFloatOrNull() ?: 0f
                            val parsedVersionCode = versionCodeText.trim().toIntOrNull()?.coerceAtLeast(1) ?: 1
                            val model = StoreApp(
                                id = editingApp?.id ?: UUID.randomUUID().toString(),
                                name = name.trim(),
                                developer = developer.trim(),
                                type = appType,
                                category = category,
                                packageName = packageName.trim(),
                                version = version.trim().ifBlank { "1.0.0" },
                                versionCode = parsedVersionCode,
                                sizeMb = parsedSize.coerceAtLeast(0f),
                                description = description.trim(),
                                whatsNew = whatsNew.trim(),
                                downloadUrl = downloadUrl.trim(),
                                iconUri = iconUri.trim(),
                                screenshotUris = screenshots.toList(),
                                isFeaturedBanner = isFeatured,
                                accentColorIndex = accentIndex,
                                isRemote = editingApp?.isRemote ?: false,
                                createdAt = editingApp?.createdAt ?: now,
                                updatedAt = now
                            )
                            onSave(model, editingApp != null)
                            onDismiss()
                        },
                        testTag = "form_save_app_button"
                    )
                }
                }
            }
        }
    }
}
