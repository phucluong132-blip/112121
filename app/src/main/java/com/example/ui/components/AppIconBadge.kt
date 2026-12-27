package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import java.io.File

@Composable
fun AppIconBadge(
    appName: String,
    icon: ImageVector,
    colorStart: Color,
    colorEnd: Color,
    modifier: Modifier = Modifier,
    imageModel: String? = null,
    size: Dp = 58.dp,
    cornerRadius: Dp = 16.dp
) {
    val shape = RoundedCornerShape(cornerRadius)
    val resolvedModel: Any? = imageModel?.trim()?.takeIf { it.isNotEmpty() }?.let { raw ->
        if (raw.startsWith("http://") || raw.startsWith("https://") || raw.startsWith("content://")) {
            raw
        } else {
            val file = File(raw)
            if (file.exists()) file else null
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = 8.dp,
                shape = shape,
                ambientColor = colorStart.copy(alpha = 0.42f),
                spotColor = colorEnd.copy(alpha = 0.42f)
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(colorStart, colorEnd),
                    start = Offset(0f, 0f),
                    end = Offset(180f, 180f)
                )
            )
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.42f), Color.Transparent),
                        center = Offset(this.size.width * 0.22f, this.size.height * 0.16f),
                        radius = this.size.width * 0.72f
                    ),
                    center = Offset(this.size.width * 0.22f, this.size.height * 0.16f),
                    radius = this.size.width * 0.72f
                )
            }
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.78f),
                        Color.White.copy(alpha = 0.14f),
                        Color.White.copy(alpha = 0.45f)
                    )
                ),
                shape = shape
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = stringResource(R.string.cd_app_icon, appName),
            tint = Color.White,
            modifier = Modifier.size(size * 0.50f)
        )
        if (resolvedModel != null) {
            AsyncImage(
                model = resolvedModel,
                contentDescription = stringResource(R.string.cd_app_icon, appName),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
