package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.LocalLiquidGlassTokens
import com.example.ui.theme.SapphireBright
import com.example.ui.theme.VioletSoft

@Composable
fun LiquidProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 10.dp,
    isIndeterminate: Boolean = false
) {
    val tokens = LocalLiquidGlassTokens.current
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = 220f, dampingRatio = 0.85f),
        label = "liquid_progress"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "liquid_wave")
    val shimmerShift by infiniteTransition.animateFloat(
        initialValue = -0.3f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_shift"
    )

    val trackColor = if (tokens.isDark) Color(0x38FFFFFF) else Color(0x280A4CC4)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(CircleShape)
            .background(trackColor)
            .border(
                width = 0.75.dp,
                color = if (tokens.isDark) Color(0x4DFFFFFF) else Color(0x88FFFFFF),
                shape = CircleShape
            )
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            val radius = CornerRadius(h / 2f, h / 2f)

            if (isIndeterminate) {
                val barW = w * 0.42f
                val startX = (w + barW) * shimmerShift - barW
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(SapphireBright, CyanGlow, VioletSoft),
                        startX = startX,
                        endX = startX + barW
                    ),
                    topLeft = Offset(startX, 0f),
                    size = Size(barW, h),
                    cornerRadius = radius
                )
            } else {
                val fillW = (w * animatedProgress).coerceAtLeast(if (animatedProgress > 0f) h else 0f)
                if (fillW > 0f) {
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(SapphireBright, CyanGlow, VioletSoft),
                            startX = 0f,
                            endX = w
                        ),
                        size = Size(fillW, h),
                        cornerRadius = radius
                    )
                    // Specular glossy crest running through the liquid fill
                    val sheenCenter = fillW * shimmerShift
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.65f),
                                Color.Transparent
                            ),
                            startX = sheenCenter - h * 3f,
                            endX = sheenCenter + h * 3f
                        ),
                        size = Size(fillW, h),
                        cornerRadius = radius
                    )
                    // Top bright refraction line
                    drawLine(
                        color = Color.White.copy(alpha = 0.55f),
                        start = Offset(h * 0.5f, h * 0.25f),
                        end = Offset((fillW - h * 0.5f).coerceAtLeast(h * 0.5f), h * 0.25f),
                        strokeWidth = (h * 0.16f).coerceAtLeast(1.2f)
                    )
                }
            }
        }
    }
}
