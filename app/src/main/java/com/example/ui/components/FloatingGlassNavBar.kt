package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.DownloadForOffline
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.DownloadForOffline
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Person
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.LocalLiquidGlassTokens
import kotlin.math.abs
import kotlin.math.roundToInt

data class NavTabItem(
    val index: Int,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

val StoreNavTabs = listOf(
    NavTabItem(0, R.string.nav_discover, Icons.Rounded.Explore, Icons.Outlined.Explore, "nav_discover"),
    NavTabItem(1, R.string.nav_categories, Icons.Rounded.Apps, Icons.Outlined.Apps, "nav_categories"),
    NavTabItem(2, R.string.nav_library, Icons.Rounded.DownloadForOffline, Icons.Outlined.DownloadForOffline, "nav_library"),
    NavTabItem(3, R.string.nav_profile, Icons.Rounded.Person, Icons.Outlined.Person, "nav_profile")
)

@Composable
fun FloatingGlassNavBar(
    pagerState: PagerState,
    badgeCount: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalLiquidGlassTokens.current
    val tabCount = StoreNavTabs.size

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        LiquidGlassSurface(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .height(68.dp),
            shape = RoundedCornerShape(34.dp),
            strongFrost = true,
            frostBoost = 0.25f,
            elevation = 16.dp,
            blurRadius = 32f
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp, vertical = 6.dp)
            ) {
                val innerWidthPx = constraints.maxWidth.toFloat()
                val slotWidthPx = innerWidthPx / tabCount
                val pagePosition = (pagerState.currentPage + pagerState.currentPageOffsetFraction)
                    .coerceIn(0f, (tabCount - 1).toFloat())

                // Elastic liquid stretch when transitioning mid-way between tabs
                val frac = abs(pagePosition - pagePosition.roundToInt()) * 2f // 0 at rest, 1 mid-swipe
                val stretchExtra = frac * (slotWidthPx * 0.22f)
                val pillWidthPx = slotWidthPx + stretchExtra
                val pillStartX = (pagePosition * slotWidthPx - stretchExtra / 2f)
                    .coerceIn(0f, (innerWidthPx - pillWidthPx).coerceAtLeast(0f))

                // Sliding Morphing Glass Pill Indicator
                Box(
                    modifier = Modifier
                        .offset { IntOffset(pillStartX.roundToInt(), 0) }
                        .width(with(androidx.compose.ui.platform.LocalDensity.current) { pillWidthPx.toDp() })
                        .fillMaxHeight()
                        .shadow(
                            elevation = if (tokens.isDark) 6.dp else 4.dp,
                            shape = RoundedCornerShape(28.dp),
                            ambientColor = tokens.accentTeal.copy(alpha = 0.35f),
                            spotColor = tokens.accentBlue.copy(alpha = 0.35f)
                        )
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(tokens.pillHighlightTop, tokens.pillHighlightBottom)
                            )
                        )
                        .border(
                            width = 1.dp,
                            color = tokens.pillBorder,
                            shape = RoundedCornerShape(28.dp)
                        )
                )

                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StoreNavTabs.forEach { tab ->
                        val distance = abs(pagePosition - tab.index).coerceIn(0f, 1f)
                        val isSelected = distance < 0.5f
                        val tint by animateColorAsState(
                            targetValue = if (isSelected) {
                                if (tokens.isDark) Color.White else tokens.accentBlue
                            } else {
                                tokens.inkSecondary
                            },
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            label = "nav_tint_${tab.index}"
                        )
                        val interactionSource = remember { MutableInteractionSource() }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(28.dp))
                                .clickable(
                                    interactionSource = interactionSource,
                                    indication = ripple(
                                        bounded = true,
                                        color = tokens.accentTeal.copy(alpha = 0.25f)
                                    ),
                                    onClick = { onTabSelected(tab.index) }
                                )
                                .testTag(tab.testTag),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(contentAlignment = Alignment.TopEnd) {
                                Icon(
                                    imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = stringResource(tab.labelRes),
                                    tint = tint,
                                    modifier = Modifier
                                        .size(22.dp)
                                        .graphicsLayer {
                                            val scale = 1f + (1f - distance) * 0.12f
                                            scaleX = scale
                                            scaleY = scale
                                        }
                                )
                                if (tab.index == 2 && badgeCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .offset(x = 6.dp, y = (-3).dp)
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(tokens.accentBlue)
                                            .border(1.dp, Color.White, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (badgeCount > 9) "9+" else badgeCount.toString(),
                                            color = Color.White,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            lineHeight = 10.sp
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = stringResource(tab.labelRes),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 10.5.sp
                                ),
                                color = tint,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
