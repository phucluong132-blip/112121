package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.LocalLiquidGlassTokens
import com.example.ui.theme.SapphireBright
import com.example.ui.theme.SapphireDeep
import com.example.ui.theme.VioletSoft

/**
 * Reusable morphing liquid glass segmented control with spring-sliding pill indicator.
 */
@Composable
fun <T> LiquidGlassSegmentedToggle(
    items: List<T>,
    selectedItem: T,
    labelOf: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 50.dp,
    testTagPrefix: String = "seg"
) {
    val tokens = LocalLiquidGlassTokens.current
    val selectedIndex = items.indexOf(selectedItem).coerceAtLeast(0)

    LiquidGlassSurface(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        shape = CircleShape,
        strongFrost = true,
        elevation = 10.dp
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp)
        ) {
            val slotWidth = maxWidth / items.size.coerceAtLeast(1)
            val indicatorOffset by animateDpAsState(
                targetValue = slotWidth * selectedIndex,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "seg_pill_offset"
            )

            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(slotWidth)
                    .fillMaxHeight()
                    .shadow(
                        elevation = 4.dp,
                        shape = CircleShape,
                        ambientColor = tokens.accentTeal.copy(alpha = 0.3f),
                        spotColor = tokens.accentBlue.copy(alpha = 0.3f)
                    )
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(listOf(tokens.pillHighlightTop, tokens.pillHighlightBottom))
                    )
                    .border(1.dp, tokens.pillBorder, CircleShape)
            )

            Row(modifier = Modifier.fillMaxSize()) {
                items.forEachIndexed { idx, item ->
                    val isSelected = idx == selectedIndex
                    val textColor by animateColorAsState(
                        targetValue = if (isSelected) {
                            if (tokens.isDark) Color.White else tokens.accentBlue
                        } else {
                            tokens.inkSecondary
                        },
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "seg_text_$idx"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = tokens.accentTeal.copy(alpha = 0.25f)),
                                onClick = { onSelect(item) }
                            )
                            .testTag("${testTagPrefix}_$idx"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = labelOf(item),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = textColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

/**
 * Custom sliding liquid-glass droplet toggle switch with elastic bounce.
 */
@Composable
fun LiquidGlassSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    val tokens = LocalLiquidGlassTokens.current
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 24.dp else 2.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "glass_switch_thumb"
    )
    val thumbScale by animateFloatAsState(
        targetValue = if (checked) 1.04f else 0.94f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "glass_switch_scale"
    )

    val trackBrush = if (checked) {
        Brush.horizontalGradient(listOf(SapphireBright, CyanGlow, VioletSoft))
    } else {
        Brush.horizontalGradient(
            listOf(
                if (tokens.isDark) Color(0x38FFFFFF) else Color(0x280B1629),
                if (tokens.isDark) Color(0x24FFFFFF) else Color(0x1E0B1629)
            )
        )
    }

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .width(54.dp)
            .height(32.dp)
            .clip(CircleShape)
            .background(trackBrush)
            .border(
                width = 1.dp,
                color = if (checked) Color.White.copy(alpha = 0.7f) else tokens.glassBorderStart,
                shape = CircleShape
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = tokens.accentTeal.copy(alpha = 0.3f)),
                onClick = { onCheckedChange(!checked) }
            )
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(28.dp)
                .graphicsLayer {
                    scaleX = thumbScale
                    scaleY = thumbScale
                }
                .shadow(
                    elevation = 4.dp,
                    shape = CircleShape,
                    ambientColor = if (checked) CyanGlow else Color.Black
                )
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color.White,
                            if (checked) Color(0xFFE3FBFF) else Color(0xFFF0F4FA)
                        )
                    )
                )
                .border(1.dp, Color.White.copy(alpha = 0.9f), CircleShape)
        )
    }
}

/**
 * Glossy pill button with primary liquid gradient fill and water-drop press bounce.
 */
@Composable
fun LiquidGlassPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    height: Dp = 48.dp,
    gradientColors: List<Color> = listOf(SapphireDeep, SapphireBright, VioletSoft),
    testTag: String = ""
) {
    val tokens = LocalLiquidGlassTokens.current
    val bgBrush = if (enabled) {
        Brush.linearGradient(gradientColors)
    } else {
        Brush.linearGradient(listOf(tokens.dividerColor, tokens.dividerColor))
    }

    Box(
        modifier = modifier
            .height(height)
            .shadow(
                elevation = if (enabled) 10.dp else 0.dp,
                shape = CircleShape,
                ambientColor = SapphireBright.copy(alpha = 0.4f),
                spotColor = VioletSoft.copy(alpha = 0.4f)
            )
            .clip(CircleShape)
            .background(bgBrush)
            .border(
                width = 1.dp,
                color = if (enabled) Color.White.copy(alpha = 0.65f) else tokens.dividerColor,
                shape = CircleShape
            )
            .clickable(enabled = enabled, onClick = onClick)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            .padding(horizontal = 22.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (enabled) Color.White else tokens.inkTertiary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = if (enabled) Color.White else tokens.inkTertiary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Reusable Clear Liquid Glass Empty State card shown across Discover, Categories, Library, and Search.
 */
@Composable
fun LiquidGlassEmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    actionTestTag: String = "empty_state_action"
) {
    val tokens = LocalLiquidGlassTokens.current
    LiquidGlassCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        tintColor = tokens.accentTeal,
        elevation = 14.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 26.dp, vertical = 38.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(
                                tokens.accentBlue.copy(alpha = if (tokens.isDark) 0.36f else 0.18f),
                                tokens.accentTeal.copy(alpha = if (tokens.isDark) 0.32f else 0.18f)
                            )
                        )
                    )
                    .border(
                        1.2.dp,
                        Brush.linearGradient(listOf(Color.White.copy(alpha = 0.8f), tokens.accentTeal.copy(alpha = 0.4f))),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tokens.accentTeal,
                    modifier = Modifier.size(36.dp)
                )
            }
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = tokens.inkPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = tokens.inkSecondary,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onActionClick != null) {
                Spacer(modifier = Modifier.height(22.dp))
                LiquidGlassPrimaryButton(
                    text = actionLabel,
                    icon = Icons.Rounded.Add,
                    onClick = onActionClick,
                    testTag = actionTestTag
                )
            }
        }
    }
}
