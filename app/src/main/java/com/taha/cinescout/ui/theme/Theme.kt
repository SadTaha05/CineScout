package com.taha.cinescout.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = NeonPurple,
    onPrimary = Color.White,
    secondary = NeonBlue,
    onSecondary = Color.Black,
    background = CosmicBg,
    onBackground = CosmicText,
    surface = CosmicSurface,
    onSurface = CosmicText,
    surfaceVariant = CosmicSurface2,
    onSurfaceVariant = CosmicTextMuted,
    outline = CosmicTextMuted.copy(alpha = 0.4f),
    error = Color(0xFFFF5C7A)
)

private val LightColorScheme = lightColorScheme(
    primary = DaylightPrimary,
    onPrimary = Color.White,
    secondary = DaylightSecondary,
    onSecondary = Color.Black,
    background = Color(0xFFFFE6CC),
    onBackground = DaylightText,
    surface = Color(0xFFFFF1E8),
    onSurface = DaylightText,
    surfaceVariant = Color(0xFFF3E5D8),
    onSurfaceVariant = DaylightTextMuted,
    outline = DaylightTextMuted.copy(alpha = 0.35f),
    error = Color(0xFFD32F2F)
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

private val AppTypography = Typography()

@Composable
fun CineScoutTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
