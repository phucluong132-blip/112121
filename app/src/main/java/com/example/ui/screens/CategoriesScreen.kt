package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppCategory
import com.example.data.model.AppDownloadState
import com.example.data.model.AppType
import com.example.data.model.StoreApp
import com.example.ui.components.LiquidGlassEmptyState
import com.example.ui.components.LiquidGlassSegmentedToggle
import com.example.ui.theme.LocalLiquidGlassTokens
import com.example.ui.viewmodel.StoreUiState

@Composable
fun CategoriesScreen(
    uiState: StoreUiState,
    listState: LazyListState,
    topPadding: PaddingValues,
    onSelectType: (AppType) -> Unit,
    onSelectCategory: (AppCategory?) -> Unit,
    onRefresh: () -> Unit,
    onAddFirstAppClick: () -> Unit,
    onAppClick: (StoreApp) -> Unit,
    onInstallClick: (StoreApp) -> Unit,
    onCancelClick: (String) -> Unit,
    onOpenUrlClick: (StoreApp) -> Unit,
    onMarkInstalledClick: (StoreApp) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalLiquidGlassTokens.current
    val availableCategories = remember(uiState.selectedType) {
        AppCategory.entries.filter { it.type == uiState.selectedType }
    }
    val filteredApps = remember(uiState.apps, uiState.selectedType, uiState.selectedCategory) {
        uiState.apps.filter { app ->
            app.type == uiState.selectedType &&
                (uiState.selectedCategory == null || app.category == uiState.selectedCategory)
        }
    }

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .testTag("categories_screen"),
        contentPadding = PaddingValues(
            top = topPadding.calculateTopPadding() + 74.dp,
            bottom = topPadding.calculateBottomPadding() + 114.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Text(
                    text = stringResource(R.string.nav_categories),
                    style = MaterialTheme.typography.headlineMedium,
                    color = tokens.inkPrimary
                )
                Spacer(modifier = Modifier.height(14.dp))

                LiquidGlassSegmentedToggle(
                    items = AppType.entries,
                    selectedItem = uiState.selectedType,
                    labelOf = { it.labelVi },
                    onSelect = onSelectType,
                    height = 52.dp,
                    testTagPrefix = "cat_type"
                )
            }
        }

        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    GlassFilterChip(
                        label = stringResource(R.string.category_all),
                        selected = uiState.selectedCategory == null,
                        onClick = { onSelectCategory(null) },
                        testTag = "chip_cat_all"
                    )
                }
                items(availableCategories, key = { it.name }) { category ->
                    GlassFilterChip(
                        label = category.labelVi,
                        selected = uiState.selectedCategory == category,
                        onClick = { onSelectCategory(category) },
                        testTag = "chip_cat_${category.name.lowercase()}"
                    )
                }
            }
        }

        item {
            AnimatedContent(
                targetState = Pair(uiState.selectedType, uiState.selectedCategory) to filteredApps,
                transitionSpec = {
                    val direction = if (targetState.first.first != initialState.first.first) {
                        if (targetState.first.first == AppType.GAME) 1 else -1
                    } else 1
                    (slideInHorizontally(
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        initialOffsetX = { (it * 0.16f * direction).toInt() }
                    ) + fadeIn()) togetherWith (slideOutHorizontally(
                        animationSpec = spring(stiffness = Spring.StiffnessMedium),
                        targetOffsetX = { (-it * 0.12f * direction).toInt() }
                    ) + fadeOut())
                },
                label = "category_list_transition"
            ) { (selection, apps) ->
                if (apps.isEmpty()) {
                    if (uiState.isAdminUnlocked) {
                        LiquidGlassEmptyState(
                            icon = Icons.Rounded.Apps,
                            title = if (uiState.apps.isEmpty()) {
                                "Chưa có ${selection.first.labelVi.lowercase()} nào"
                            } else {
                                "Không có mục trong danh mục này"
                            },
                            subtitle = "Thêm ứng dụng hoặc trò chơi của riêng bạn để phân loại theo ${selection.second?.labelVi ?: selection.first.labelVi}.",
                            actionLabel = "Thêm ứng dụng đầu tiên",
                            onActionClick = onAddFirstAppClick,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                            actionTestTag = "categories_add_first_app"
                        )
                    } else {
                        LiquidGlassEmptyState(
                            icon = Icons.Rounded.Apps,
                            title = if (uiState.apps.isEmpty()) {
                                "Chưa có ${selection.first.labelVi.lowercase()} nào"
                            } else {
                                "Không có mục trong danh mục này"
                            },
                            subtitle = "Kho ứng dụng đang được cập nhật. Nhấn Làm mới để tải danh sách mới nhất.",
                            actionLabel = "Làm mới",
                            onActionClick = onRefresh,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                            actionTestTag = "categories_refresh_empty"
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "${apps.size} kết quả",
                            style = MaterialTheme.typography.labelMedium,
                            color = tokens.inkSecondary,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                        apps.forEach { app ->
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

@Composable
fun GlassFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    val tokens = LocalLiquidGlassTokens.current
    val bgBrush = if (selected) {
        Brush.linearGradient(listOf(tokens.accentBlue, tokens.accentTeal))
    } else {
        Brush.verticalGradient(listOf(tokens.glassFillTop, tokens.glassFillBottom))
    }

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(40.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(bgBrush)
            .border(
                width = 1.dp,
                color = if (selected) Color.White.copy(alpha = 0.72f) else tokens.glassBorderStart,
                shape = RoundedCornerShape(20.dp)
            )
            .clickable(onClick = onClick)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) Color.White else tokens.inkPrimary
        )
    }
}
