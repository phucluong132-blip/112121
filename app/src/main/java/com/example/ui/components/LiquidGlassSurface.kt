package com.example.ui.components

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalLiquidGlassTokens

/**
 * Provides subtle continuous scroll-linked phase (0f..1f) so diagonal specular sheen
 * glides gently across glass cards and floating bars while scrolling.
 */
val LocalGlassScrollSheen = compositionLocalOf { 0f }

@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    strongFrost: Boolean = false,
    frostBoost: Float = 0f,
    borderWidth: Dp = 1.1.dp,
    elevation: Dp = 10.dp,
    blurRadius: Float = 30f,
    tintColor: Color? = null,
    sheenPhaseOverride: Float? = null,
    onClick: (() -> Unit)? = null,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    content: @Composable BoxScope.() -> Unit
) {
    val tokens = LocalLiquidGlassTokens.current
    val scrollSheen = sheenPhaseOverride ?: LocalGlassScrollSheen.current
    val isPressed by interactionSource.collectIsPressedAsState()

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && onClick != null) 0.962f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "glass_press_scale"
    )
    val pressSheen by animateFloatAsState(
        targetValue = if (isPressed) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "glass_press_sheen"
    )

    val clampedBoost = frostBoost.coerceIn(0f, 1f)
    val fillTopBase = if (strongFrost) tokens.glassStrongTop else tokens.glassFillTop
    val fillBottomBase = if (strongFrost) tokens.glassStrongBottom else tokens.glassFillBottom

    val fillTop = lerpColor(fillTopBase, tokens.glassStrongTop, clampedBoost)
    val fillBottom = lerpColor(fillBottomBase, tokens.glassStrongBottom, clampedBoost)

    val borderBrush = Brush.linearGradient(
        0f to tokens.glassBorderStart.copy(
            alpha = (tokens.glassBorderStart.alpha + clampedBoost * 0.16f).coerceAtMost(0.96f)
        ),
        0.48f to tokens.glassBorderMid,
        1f to tokens.glassBorderEnd.copy(
            alpha = (tokens.glassBorderEnd.alpha + clampedBoost * 0.22f).coerceAtMost(0.88f)
        )
    )

    val clickModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = ripple(
                bounded = true,
                color = if (tokens.isDark) tokens.accentTeal.copy(alpha = 0.36f) else tokens.accentBlue.copy(alpha = 0.24f)
            ),
            onClick = onClick
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .shadow(
                elevation = if (tokens.reduceBlur) elevation / 2 else elevation,
                shape = shape,
                ambientColor = tokens.shadowColor,
                spotColor = tokens.shadowColor
            )
            .clip(shape)
            .then(clickModifier)
    ) {
        // Dedicated glass refraction backdrop layer so text & icons stay razor sharp
        Box(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer {
                    if (!tokens.reduceBlur && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurRadius > 0f) {
                        val effectiveBlur = (blurRadius + clampedBoost * 18f).coerceAtMost(50f)
                        renderEffect = RenderEffect.createBlurEffect(
                            effectiveBlur,
                            effectiveBlur,
                            Shader.TileMode.CLAMP
                        ).asComposeRenderEffect()
                    }
                }
                .background(
                    brush = Brush.verticalGradient(colors = listOf(fillTop, fillBottom))
                )
        ) {
            if (tintColor != null) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    tintColor.copy(alpha = if (tokens.isDark) 0.28f else 0.18f),
                                    Color.Transparent
                                )
                            )
                        )
                )
            }
        }

        // Specular top film + sliding scroll/press light sheen + reflective gradient border
        Box(
            modifier = Modifier
                .matchParentSize()
                .drawBehind {
                    val w = size.width
                    val h = size.height

                    // Top glossy rim highlight
                    drawRect(
                        brush = Brush.verticalGradient(
                            0f to tokens.specularSheen.copy(alpha = tokens.specularSheen.alpha * 0.72f),
                            0.36f to Color.Transparent
                        )
                    )

                    // Subtle sliding specular sheen driven by scroll
                    if (!tokens.reduceBlur && scrollSheen > 0.001f) {
                        val gx = -w * 0.5f + (w * 2.0f) * (scrollSheen % 1f)
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = if (tokens.isDark) 0.09f else 0.20f),
                                    Color.Transparent
                                ),
                                start = Offset(gx - w * 0.28f, 0f),
                                end = Offset(gx + w * 0.28f, h)
                            )
                        )
                    }

                    // Dynamic water-drop light sweep on press
                    if (pressSheen > 0.01f) {
                        val xOffset = -w * 0.35f + w * 1.45f * pressSheen
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = if (tokens.isDark) 0.22f else 0.42f),
                                    Color.Transparent
                                ),
                                start = Offset(xOffset - w * 0.38f, 0f),
                                end = Offset(xOffset + w * 0.38f, h)
                            )
                        )
                    }
                }
                .border(width = borderWidth, brush = borderBrush, shape = shape)
        )

        content()
    }
}

@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    strongFrost: Boolean = false,
    tintColor: Color? = null,
    elevation: Dp = 10.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    LiquidGlassSurface(
        modifier = modifier,
        shape = shape,
        strongFrost = strongFrost,
        elevation = elevation,
        blurRadius = 26f,
        tintColor = tintColor,
        onClick = onClick,
        content = content
    )
}

private fun lerpColor(start: Color, end: Color, fraction: Float): Color {
    return Color(
        red = start.red + (end.red - start.red) * fraction,
        green = start.green + (end.green - start.green) * fraction,
        blue = start.blue + (end.blue - start.blue) * fraction,
        alpha = start.alpha + (end.alpha - start.alpha) * fraction
    )
}
