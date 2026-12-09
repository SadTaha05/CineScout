package com.taha.cinescout.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class Star(
    val x: Float,
    val y: Float,
    val radius: Float,
    val alpha: Float,
    val speedFactor: Float
)

private data class Planet(
    val orbitRadius: Float,
    val size: Float,
    val speed: Float,
    val color: Color,
    val phase: Float
)

private enum class CinemaIconKind { CLAPPER, TICKET, POPCORN, REEL }

private data class CinemaIcon(
    val x: Float,
    val y: Float,
    val size: Float,
    val alpha: Float,
    val speedFactor: Float,
    val kind: CinemaIconKind,
    val wobblePhase: Float
)

@Composable
fun CosmicBackgroundV2(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = isSystemInDarkTheme()
    var size by remember { mutableStateOf(IntSize.Zero) }

    val stars = remember(size, isDark) {
        if (size.width == 0 || size.height == 0) emptyList()
        else {
            val w = size.width.toFloat()
            val h = size.height.toFloat()
            val count = if (isDark) 380 else 170

            List(count) {
                Star(
                    x = Random.nextFloat() * w,
                    y = Random.nextFloat() * h,
                    radius = if (isDark) Random.nextFloat() * 1.6f + 0.6f else Random.nextFloat() * 1.2f + 0.4f,
                    alpha = if (isDark) Random.nextFloat() * 0.55f + 0.35f else Random.nextFloat() * 0.18f + 0.06f,
                    speedFactor = Random.nextFloat() * 0.85f + 0.15f
                )
            }
        }
    }

    val planets = remember {
        listOf(
            Planet(0.18f, 46f, 0.010f, Color(0xFF2A3B8F), 0.2f),
            Planet(0.32f, 36f, -0.008f, Color(0xFF0B6A6A), 1.4f),
            Planet(0.48f, 42f, 0.009f, Color(0xFF3A2B6D), 2.1f),
            Planet(0.62f, 34f, -0.007f, Color(0xFF6C4B1D), 3.0f)
        )
    }

    val cinemaIcons = remember(size, isDark) {
        if (isDark || size.width == 0 || size.height == 0) emptyList()
        else {
            val w = size.width.toFloat()
            val h = size.height.toFloat()

            val kinds = listOf(
                CinemaIconKind.CLAPPER,
                CinemaIconKind.TICKET,
                CinemaIconKind.POPCORN,
                CinemaIconKind.REEL
            )

            List(10) {
                CinemaIcon(
                    x = Random.nextFloat() * w,
                    y = Random.nextFloat() * h,
                    size = Random.nextFloat() * 34f + 26f,
                    alpha = Random.nextFloat() * 0.12f + 0.08f,
                    speedFactor = Random.nextFloat() * 0.85f + 0.25f,
                    kind = kinds[Random.nextInt(kinds.size)],
                    wobblePhase = Random.nextFloat() * 6.28f
                )
            }
        }
    }

    val infinite = rememberInfiniteTransition(label = "bg")

    // ✅ Drift loop: controls motion for stars + icons
    val drift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isDark) 26000 else 22000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "drift"
    )

    // ✅ Planet motion driver
    val time by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 160_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "time"
    )

    // ✅ Light spotlights drift
    val spotlightShift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "spotlightShift"
    )

    val background = if (isDark) {
        Brush.verticalGradient(listOf(Color(0xFF01020A), Color(0xFF03041A), Color(0xFF01010A)))
    } else {
        // Cinematic warm base
        Brush.verticalGradient(
            listOf(
                Color(0xFFFFF6E6), // warm ivory
                Color(0xFFFFE2B8), // golden peach
                Color(0xFFFFF1DA)  // soft gold haze
            )
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { size = it }
            .background(background)
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width.toFloat()
            val h = size.height.toFloat()

            // ✅ Stars / Dust motion
            val driftPx = (h + 220f) * drift

            stars.forEach { s ->
                val y = ((s.y + driftPx * (if (isDark) 0.35f else 0.22f) * s.speedFactor) % (h + 220f)) - 110f
                drawCircle(
                    color = if (isDark) Color.White.copy(alpha = s.alpha) else Color(0xFF1E1E2A).copy(alpha = s.alpha),
                    radius = s.radius,
                    center = Offset(s.x, y)
                )
            }

            if (isDark) {
                // ✅ Dark Planets (3D look)
                planets.forEach { p ->
                    val angle = (time * p.speed + p.phase)
                    val cx = w / 2f + cos(angle) * w * p.orbitRadius
                    val cy = h / 2f + sin(angle) * h * p.orbitRadius

                    val highlight = Offset(cx - p.size * 0.35f, cy - p.size * 0.35f)
                    val rim = Offset(cx + p.size * 0.25f, cy + p.size * 0.25f)

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                p.color.copy(alpha = 0.95f),
                                p.color.copy(alpha = 0.85f),
                                Color.Black.copy(alpha = 0.92f)
                            ),
                            center = highlight,
                            radius = p.size * 2.2f
                        ),
                        radius = p.size,
                        center = Offset(cx, cy)
                    )

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.10f),
                                Color.Transparent
                            ),
                            center = rim,
                            radius = p.size * 1.8f
                        ),
                        radius = p.size,
                        center = Offset(cx, cy)
                    )
                }
            } else {
                // ✅ Light mode cinematic motion (icons + spotlights)

                // soft moving spotlights
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFFC66B).copy(alpha = 0.18f), Color.Transparent),
                        center = Offset(w * (0.25f + spotlightShift * 0.20f), h * 0.22f),
                        radius = w * 0.9f
                    ),
                    size = Size(w, h)
                )
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFFB24D).copy(alpha = 0.14f), Color.Transparent),
                        center = Offset(w * (0.75f - spotlightShift * 0.18f), h * 0.70f),
                        radius = w * 0.95f
                    ),
                    size = Size(w, h)
                )

                // drifting cinema icons (subtle)
                cinemaIcons.forEach { icon ->
                    val yy = ((icon.y + driftPx * 0.30f * icon.speedFactor) % (h + 260f)) - 130f
                    val wobble = sin(drift * 6.28f + icon.wobblePhase) * 10f
                    val xx = (icon.x + wobble).coerceIn(0f, w)

                    drawCinemaIcon(
                        kind = icon.kind,
                        x = xx,
                        y = yy,
                        s = icon.size,
                        a = icon.alpha
                    )
                }
            }
        }

        content()
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCinemaIcon(
    kind: CinemaIconKind,
    x: Float,
    y: Float,
    s: Float,
    a: Float
) {
    val accent = Color(0xFF1E1E2A).copy(alpha = a)
    val gold = Color(0xFFFFC66B).copy(alpha = a)

    when (kind) {
        CinemaIconKind.CLAPPER -> {
            // base
            drawRoundRect(
                color = accent,
                topLeft = Offset(x - s * 0.55f, y - s * 0.28f),
                size = Size(s * 1.10f, s * 0.70f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(s * 0.18f)
            )
            // stripes
            repeat(4) { i ->
                drawRect(
                    color = gold,
                    topLeft = Offset(x - s * 0.52f + i * (s * 0.28f), y - s * 0.28f),
                    size = Size(s * 0.14f, s * 0.18f)
                )
            }
        }

        CinemaIconKind.TICKET -> {
            drawRoundRect(
                color = gold,
                topLeft = Offset(x - s * 0.50f, y - s * 0.28f),
                size = Size(s, s * 0.60f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(s * 0.18f)
            )
            drawRect(
                color = accent,
                topLeft = Offset(x - s * 0.42f, y - s * 0.06f),
                size = Size(s * 0.84f, s * 0.10f)
            )
        }

        CinemaIconKind.POPCORN -> {
            drawRoundRect(
                color = accent,
                topLeft = Offset(x - s * 0.42f, y - s * 0.12f),
                size = Size(s * 0.84f, s * 0.58f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(s * 0.14f)
            )
            repeat(3) {
                drawCircle(
                    color = gold,
                    radius = s * 0.18f,
                    center = Offset(x - s * 0.22f + it * (s * 0.22f), y - s * 0.18f)
                )
            }
        }

        CinemaIconKind.REEL -> {
            drawCircle(color = accent, radius = s * 0.46f, center = Offset(x, y))
            repeat(5) { i ->
                val ang = i * 6.28f / 5f
                drawCircle(
                    color = gold,
                    radius = s * 0.09f,
                    center = Offset(x + cos(ang) * s * 0.22f, y + sin(ang) * s * 0.22f)
                )
            }
        }
    }
}
