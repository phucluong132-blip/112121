package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppDownloadState
import com.example.data.model.RatingFilter
import com.example.data.model.SortOption
import com.example.data.model.StoreApp
import com.example.ui.components.AmbientMeshBackground
import com.example.ui.components.LiquidGlassEmptyState
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.theme.LocalLiquidGlassTokens
import com.example.ui.viewmodel.StoreUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchOverlay(
    visible: Boolean,
    uiState: StoreUiState,
    onDismiss: () -> Unit,
    onRefresh: () -> Unit,
    onAddFirstAppClick: () -> Unit,
    onQueryChange: (String) -> Unit,
    onCommitQuery: (String) -> Unit,
    onDeleteHistoryItem: (String) -> Unit,
    onClearAllHistory: () -> Unit,
    onOpenFilterSheet: () -> Unit,
    onAppClick: (StoreApp) -> Unit,
    onInstallClick: (StoreApp) -> Unit,
    onCancelClick: (String) -> Unit,
    onOpenUrlClick: (StoreApp) -> Unit,
    onMarkInstalledClick: (StoreApp) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalLiquidGlassTokens.current
    val focusRequester = remember { FocusRequester() }

    if (visible) {
        BackHandler(onBack = onDismiss)
        LaunchedEffect(Unit) {
            runCatching { focusRequester.requestFocus() }
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(
            initialOffsetY = { -it / 6 },
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
        ) + fadeIn(),
        exit = slideOutVertically(
            targetOffsetY = { -it / 8 },
            animationSpec = spring(stiffness = Spring.StiffnessMedium)
        ) + fadeOut(),
        modifier = modifier.fillMaxSize()
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AmbientMeshBackground()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LiquidGlassSurface(
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        shape = RoundedCornerShape(26.dp),
                        strongFrost = true,
                        frostBoost = 0.42f
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier.testTag("search_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = stringResource(R.string.cd_back),
                                    tint = tokens.inkPrimary
                                )
                            }
                            Box(modifier = Modifier.weight(1f)) {
                                if (uiState.searchQuery.isEmpty()) {
                                    Text(
                                        text = stringResource(R.string.search_placeholder),
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = tokens.inkSecondary
                                    )
                                }
                                BasicTextField(
                                    value = uiState.searchQuery,
                                    onValueChange = onQueryChange,
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = tokens.inkPrimary),
                                    cursorBrush = SolidColor(tokens.accentTeal),
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                    keyboardActions = KeyboardActions(
                                        onSearch = { onCommitQuery(uiState.searchQuery) }
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .focusRequester(focusRequester)
                                        .testTag("search_input")
                                )
                            }
                            if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { onQueryChange("") },
                                    modifier = Modifier.testTag("search_clear_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = stringResource(R.string.cd_clear_search),
                                        tint = tokens.inkSecondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    val hasActiveFilter = uiState.ratingFilter != RatingFilter.ALL ||
                        uiState.sortOption != SortOption.NEWEST
                    LiquidGlassSurface(
                        modifier = Modifier
                            .size(52.dp)
                            .testTag("search_filter_button"),
                        shape = CircleShape,
                        strongFrost = true,
                        tintColor = if (hasActiveFilter) tokens.accentTeal else null,
                        onClick = onOpenFilterSheet
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = stringResource(R.string.cd_filter),
                                tint = if (hasActiveFilter) tokens.accentTeal else tokens.inkPrimary
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlassFilterChip(
                        label = uiState.ratingFilter.labelVi,
                        selected = uiState.ratingFilter != RatingFilter.ALL,
                        onClick = onOpenFilterSheet
                    )
                    GlassFilterChip(
                        label = uiState.sortOption.labelVi,
                        selected = uiState.sortOption != SortOption.NEWEST,
                        onClick = onOpenFilterSheet
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (uiState.searchQuery.isEmpty() && uiState.searchHistory.isNotEmpty()) {
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = stringResource(R.string.search_recent),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = tokens.inkPrimary
                                )
                                TextButton(onClick = onClearAllHistory) {
                                    Text(
                                        text = stringResource(R.string.search_clear_all),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = tokens.accentTeal
                                    )
                                }
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                uiState.searchHistory.forEach { term ->
                                    Row(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(tokens.glassFillTop)
                                            .border(1.dp, tokens.glassBorderStart, CircleShape)
                                            .clickable { onQueryChange(term) }
                                            .padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.History,
                                            contentDescription = null,
                                            tint = tokens.inkSecondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = term,
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                            color = tokens.inkPrimary
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = stringResource(R.string.cd_delete_history, term),
                                            tint = tokens.inkTertiary,
                                            modifier = Modifier
                                                .size(18.dp)
                                                .clickable { onDeleteHistoryItem(term) }
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }

                    val results = uiState.searchResults
                    if (results.isEmpty()) {
                        item {
                            val isStoreEmpty = uiState.apps.isEmpty()
                            LiquidGlassEmptyState(
                                icon = Icons.Rounded.SearchOff,
                                title = if (isStoreEmpty) {
                                    "Chưa có ứng dụng để tìm"
                                } else {
                                    stringResource(R.string.search_no_results)
                                },
                                subtitle = when {
                                    isStoreEmpty && !uiState.isAdminUnlocked ->
                                        "Kho ứng dụng đang được cập nhật. Nhấn Làm mới để tải danh sách mới nhất."
                                    isStoreEmpty ->
                                        "Hãy thêm ứng dụng đầu tiên vào kho LDP STORE để bắt đầu tìm kiếm."
                                    else ->
                                        stringResource(R.string.search_no_results_hint)
                                },
                                actionLabel = if (isStoreEmpty) {
                                    if (uiState.isAdminUnlocked) "Thêm ứng dụng đầu tiên" else "Làm mới"
                                } else null,
                                onActionClick = if (isStoreEmpty) {
                                    {
                                        if (uiState.isAdminUnlocked) {
                                            onDismiss()
                                            onAddFirstAppClick()
                                        } else {
                                            onRefresh()
                                        }
                                    }
                                } else null,
                                actionTestTag = if (uiState.isAdminUnlocked) "search_add_first_app" else "search_refresh_empty"
                            )
                        }
                    } else {
                        item {
                            Text(
                                text = "${results.size} kết quả",
                                style = MaterialTheme.typography.labelMedium,
                                color = tokens.inkSecondary,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }
                        items(results, key = { it.id }) { app ->
                            AppListRowCard(
                                app = app,
                                rating = uiState.displayRating(app),
                                downloadState = uiState.downloadStates[app.id] ?: AppDownloadState(totalMb = app.sizeMb),
                                onClick = {
                                    if (uiState.searchQuery.isNotBlank()) {
                                        onCommitQuery(uiState.searchQuery)
                                    }
                                    onAppClick(app)
                                },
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
