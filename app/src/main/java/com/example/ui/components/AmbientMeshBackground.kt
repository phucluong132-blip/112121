package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.LocalLiquidGlassTokens
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AmbientMeshBackground(
    modifier: Modifier = Modifier
) {
    val tokens = LocalLiquidGlassTokens.current
    val baseGradient = Brush.verticalGradient(
        colors = listOf(tokens.canvasTop, tokens.canvasMid, tokens.canvasBottom)
    )

    if (tokens.reduceBlur) {
        Box(modifier = modifier.fillMaxSize().background(baseGradient)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(tokens.orbBlue.copy(alpha = if (tokens.isDark) 0.42f else 0.38f), Color.Transparent),
                        center = Offset(w * 0.18f, h * 0.14f),
                        radius = w * 0.85f
                    ),
                    center = Offset(w * 0.18f, h * 0.14f),
                    radius = w * 0.85f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(tokens.orbTeal.copy(alpha = if (tokens.isDark) 0.34f else 0.32f), Color.Transparent),
                        center = Offset(w * 0.88f, h * 0.38f),
                        radius = w * 0.78f
                    ),
                    center = Offset(w * 0.88f, h * 0.38f),
                    radius = w * 0.78f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(tokens.orbViolet.copy(alpha = if (tokens.isDark) 0.36f else 0.28f), Color.Transparent),
                        center = Offset(w * 0.30f, h * 0.84f),
                        radius = w * 0.90f
                    ),
                    center = Offset(w * 0.30f, h * 0.84f),
                    radius = w * 0.90f
                )
            }
        }
        return
    }

    val infiniteTransition = rememberInfiniteTransition(label = "ambient_mesh")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 22000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "mesh_phase"
    )
    val secondaryPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 29000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "mesh_phase_secondary"
    )

    Box(modifier = modifier.fillMaxSize().background(baseGradient)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            val blueCenter = Offset(
                x = w * (0.20f + 0.14f * sin(phase)),
                y = h * (0.14f + 0.08f * cos(phase))
            )
            val tealCenter = Offset(
                x = w * (0.86f + 0.11f * cos(secondaryPhase)),
                y = h * (0.38f + 0.12f * sin(phase))
            )
            val violetCenter = Offset(
                x = w * (0.24f + 0.16f * cos(phase + 1.2f)),
                y = h * (0.78f + 0.09f * sin(secondaryPhase + 0.8f))
            )
            val highlightCenter = Offset(
                x = w * (0.72f + 0.12f * sin(secondaryPhase + 2.1f)),
                y = h * (0.88f + 0.06f * cos(phase + 2.4f))
            )

            val alphaMult = if (tokens.isDark) 0.62f else 0.56f

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(tokens.orbBlue.copy(alpha = alphaMult), Color.Transparent),
                    center = blueCenter,
                    radius = w * 0.88f
                ),
                center = blueCenter,
                radius = w * 0.88f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(tokens.orbTeal.copy(alpha = alphaMult * 0.88f), Color.Transparent),
                    center = tealCenter,
                    radius = w * 0.82f
                ),
                center = tealCenter,
                radius = w * 0.82f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(tokens.orbViolet.copy(alpha = alphaMult * 0.85f), Color.Transparent),
                    center = violetCenter,
                    radius = w * 0.92f
                ),
                center = violetCenter,
                radius = w * 0.92f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(tokens.accentTeal.copy(alpha = if (tokens.isDark) 0.22f else 0.18f), Color.Transparent),
                    center = highlightCenter,
                    radius = w * 0.64f
                ),
                center = highlightCenter,
                radius = w * 0.64f
            )
        }
    }
}
