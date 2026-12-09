package com.taha.cinescout.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

@Composable
fun NeonFavoriteButton(
    isFavorite: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(stiffness = 520f, dampingRatio = 0.55f),
        label = "favScale"
    )

    val glowAlpha by animateFloatAsState(
        targetValue = if (isFavorite) 0.85f else 0.35f,
        animationSpec = spring(stiffness = 420f, dampingRatio = 0.75f),
        label = "glowAlpha"
    )

    val containerColor by animateColorAsState(
        targetValue = if (isFavorite)
            MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
        else
            Color.Black.copy(alpha = 0.30f),
        label = "favContainer"
    )

    val borderColor by animateColorAsState(
        targetValue = if (isFavorite)
            MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
        else
            Color.White.copy(alpha = 0.35f),
        label = "favBorder"
    )

    val iconTint by animateColorAsState(
        targetValue = if (isFavorite)
            MaterialTheme.colorScheme.primary
        else
            Color.White.copy(alpha = 0.92f),
        label = "favTint"
    )

    val glowStrong = MaterialTheme.colorScheme.primary.copy(alpha = glowAlpha * 0.35f)
    val glowSoft = MaterialTheme.colorScheme.primary.copy(alpha = glowAlpha * 0.18f)

    Surface(
        modifier = modifier
            .size(52.dp)
            .graphicsLayer(scaleX = scale, scaleY = scale)
            .drawBehind {
                val r = size.minDimension / 2f
                drawCircle(color = glowStrong, radius = r * 1.35f)
                drawCircle(color = glowSoft, radius = r * 1.75f)
            },
        color = containerColor,
        shape = CircleShape,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 0.dp,
        shadowElevation = 10.dp
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.clickable(
                interactionSource = interaction,
                indication = null
            ) { onClick() }
        ) {
            Icon(
                imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = "Favorite",
                tint = iconTint
            )
        }
    }
}
