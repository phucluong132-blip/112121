package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.LocalLiquidGlassTokens

@Composable
fun FloatingTopGlassBar(
    scrollFrostFraction: Float,
    showAddButton: Boolean,
    onSearchClick: () -> Unit,
    onAddClick: () -> Unit,
    onLogoClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalLiquidGlassTokens.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        LiquidGlassSurface(
            modifier = Modifier
                .height(50.dp)
                .testTag("top_logo_button"),
            shape = RoundedCornerShape(25.dp),
            frostBoost = scrollFrostFraction,
            elevation = 10.dp,
            blurRadius = 28f,
            onClick = onLogoClick
        ) {
            Row(
                modifier = Modifier
                    .height(50.dp)
                    .padding(horizontal = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LdpLogoMark(badgeSize = 32.dp, showStoreText = false)
            }
        }

        LiquidGlassSurface(
            modifier = Modifier
                .weight(1f)
                .height(50.dp)
                .testTag("top_search_bar"),
            shape = RoundedCornerShape(25.dp),
            frostBoost = scrollFrostFraction,
            elevation = 10.dp,
            blurRadius = 28f,
            onClick = onSearchClick
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = stringResource(R.string.cd_search),
                    tint = tokens.accentTeal,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.search_placeholder),
                    style = MaterialTheme.typography.bodyMedium,
                    color = tokens.inkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (showAddButton) {
            LiquidGlassSurface(
                modifier = Modifier
                    .size(50.dp)
                    .testTag("top_add_app_button"),
                shape = CircleShape,
                frostBoost = scrollFrostFraction,
                tintColor = tokens.accentTeal,
                elevation = 12.dp,
                blurRadius = 28f,
                onClick = onAddClick
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Thêm ứng dụng",
                        tint = tokens.accentTeal,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}
