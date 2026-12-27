package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.RatingFilter
import com.example.data.model.SortOption
import com.example.ui.components.LiquidGlassBottomSheet
import com.example.ui.components.LiquidGlassPrimaryButton
import com.example.ui.components.LiquidGlassSegmentedToggle
import com.example.ui.theme.AmberStar
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.LocalLiquidGlassTokens
import com.example.ui.theme.SapphireBright
import com.example.ui.theme.SapphireDeep

@Composable
fun FilterSortBottomSheet(
    visible: Boolean,
    currentRating: RatingFilter,
    currentSort: SortOption,
    onApply: (RatingFilter, SortOption) -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalLiquidGlassTokens.current
    var tempRating by remember(visible, currentRating) { mutableStateOf(currentRating) }
    var tempSort by remember(visible, currentSort) { mutableStateOf(currentSort) }

    LiquidGlassBottomSheet(visible = visible, onDismiss = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.filter_title),
                style = MaterialTheme.typography.titleLarge,
                color = tokens.inkPrimary
            )
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.filter_rating),
                style = MaterialTheme.typography.titleSmall,
                color = tokens.inkSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            LiquidGlassSegmentedToggle(
                items = RatingFilter.entries,
                selectedItem = tempRating,
                labelOf = { it.labelVi },
                onSelect = { tempRating = it },
                height = 46.dp,
                testTagPrefix = "filter_rating"
            )

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.filter_sort),
                style = MaterialTheme.typography.titleSmall,
                color = tokens.inkSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            LiquidGlassSegmentedToggle(
                items = SortOption.entries,
                selectedItem = tempSort,
                labelOf = { it.labelVi },
                onSelect = { tempSort = it },
                height = 46.dp,
                testTagPrefix = "filter_sort"
            )

            Spacer(modifier = Modifier.height(22.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(CircleShape)
                        .background(tokens.glassFillTop)
                        .border(1.dp, tokens.glassBorderStart, CircleShape)
                        .clickable {
                            tempRating = RatingFilter.ALL
                            tempSort = SortOption.NEWEST
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.filter_reset),
                        style = MaterialTheme.typography.labelLarge,
                        color = tokens.inkPrimary
                    )
                }
                LiquidGlassPrimaryButton(
                    text = stringResource(R.string.filter_apply),
                    onClick = {
                        onApply(tempRating, tempSort)
                        onDismiss()
                    },
                    modifier = Modifier.weight(1.4f),
                    testTag = "filter_apply_button"
                )
            }
        }
    }
}

@Composable
fun WriteReviewBottomSheet(
    visible: Boolean,
    appName: String,
    onSubmit: (author: String, rating: Int, comment: String) -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalLiquidGlassTokens.current
    var rating by remember(visible) { mutableIntStateOf(5) }
    var author by remember(visible) { mutableStateOf("") }
    var comment by remember(visible) { mutableStateOf("") }

    LiquidGlassBottomSheet(visible = visible, onDismiss = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Đánh giá $appName",
                style = MaterialTheme.typography.titleLarge,
                color = tokens.inkPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                (1..5).forEach { star ->
                    IconButton(
                        onClick = { rating = star },
                        modifier = Modifier.testTag("review_star_$star")
                    ) {
                        Icon(
                            imageVector = if (star <= rating) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                            contentDescription = stringResource(R.string.cd_rate_star, star),
                            tint = if (star <= rating) AmberStar else tokens.inkTertiary,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = author,
                onValueChange = { author = it },
                placeholder = { Text(stringResource(R.string.detail_review_name_placeholder)) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = tokens.accentTeal,
                    unfocusedBorderColor = tokens.glassBorderStart,
                    focusedTextColor = tokens.inkPrimary,
                    unfocusedTextColor = tokens.inkPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = comment,
                onValueChange = { comment = it },
                placeholder = { Text(stringResource(R.string.detail_review_placeholder)) },
                minLines = 3,
                maxLines = 4,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = tokens.accentTeal,
                    unfocusedBorderColor = tokens.glassBorderStart,
                    focusedTextColor = tokens.inkPrimary,
                    unfocusedTextColor = tokens.inkPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("review_comment_input")
            )
            Spacer(modifier = Modifier.height(16.dp))
            LiquidGlassPrimaryButton(
                text = stringResource(R.string.detail_submit_review),
                enabled = comment.trim().isNotEmpty(),
                onClick = {
                    onSubmit(author, rating, comment)
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "submit_review_button"
            )
        }
    }
}

@Composable
fun ConfirmActionBottomSheet(
    visible: Boolean,
    title: String,
    body: String,
    confirmLabel: String,
    cancelLabel: String,
    isDestructive: Boolean = true,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalLiquidGlassTokens.current
    LiquidGlassBottomSheet(visible = visible, onDismiss = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = tokens.inkPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = tokens.inkSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(CircleShape)
                        .background(tokens.glassFillTop)
                        .border(1.dp, tokens.glassBorderStart, CircleShape)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = cancelLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = tokens.inkPrimary
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(CircleShape)
                        .background(
                            if (isDestructive) {
                                Brush.linearGradient(listOf(CoralDanger, Color(0xFFD92D46)))
                            } else {
                                Brush.linearGradient(listOf(SapphireDeep, SapphireBright))
                            }
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.55f), CircleShape)
                        .clickable {
                            onConfirm()
                            onDismiss()
                        }
                        .testTag("confirm_sheet_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = confirmLabel,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
            }
        }
    }
}
