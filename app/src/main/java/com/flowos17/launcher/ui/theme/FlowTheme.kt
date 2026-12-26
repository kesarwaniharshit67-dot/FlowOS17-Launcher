package com.flowos17.launcher.ui.theme

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import com.flowos17.launcher.engine.LocalLuminousConfig
import com.flowos17.launcher.model.WeatherTheme
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

object FlowPalette {
    val MintGlow = Color(0xFF28D5A8)
    val AquaPulse = Color(0xFF2CE5D0)
    val AzureLight = Color(0xFF4C9AFF)
    val AuroraViolet = Color(0xFF8C6BFF)
    val SunAmber = Color(0xFFFFC95C)
    val CoralAlert = Color(0xFFFF6E5B)
    val PureWhite = Color(0xFFFFFFFF)
    val SoftSlate = Color(0xFF9FB0C8)
}

private data class WeatherParticle(
    val xFrac: Float,
    val yOffset: Float,
    val speed: Float,
    val size: Float,
    val alpha: Float
)

/**
 * Built-in ColorOS 17 "Mountain Way" dynamic depth wallpaper.
 * Shifts atmospheric light & renders rain/snow/aurora/fog particles
 * smoothly when enabled by the active device performance tier.
 */
@Composable
fun MountainWayWallpaper(
    theme: WeatherTheme,
    dimAmount: Float = 0f,
    modifier: Modifier = Modifier
) {
    val cfg = LocalLuminousConfig.current
    val infinite = rememberInfiniteTransition(label = "wpTransition")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (theme == WeatherTheme.MONSOON_RAIN) 1800 else 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wpPhase"
    )

    val particles = remember(theme) {
        val rng = Random(42 + theme.ordinal)
        val count = when (theme) {
            WeatherTheme.MONSOON_RAIN -> 48
            WeatherTheme.ALPINE_SNOW -> 40
            WeatherTheme.NIGHT_AURORA -> 34
            else -> 18
        }
        List(count) {
            WeatherParticle(
                xFrac = rng.nextFloat(),
                yOffset = rng.nextFloat(),
                speed = 0.55f + rng.nextFloat() * 0.9f,
                size = 1.5f + rng.nextFloat() * 3.8f,
                alpha = 0.18f + rng.nextFloat() * 0.52f
            )
        }
    }

    val skyColors = remember(theme, cfg.darkMode) {
        when (theme) {
            WeatherTheme.MOUNTAIN_SUN -> if (cfg.darkMode) {
                listOf(Color(0xFF0A1628), Color(0xFF123456), Color(0xFF1E5F74), Color(0xFF3FA796))
            } else {
                listOf(Color(0xFF56A8FF), Color(0xFF8CCFFF), Color(0xFFCDE9FF), Color(0xFFF6F1DE))
            }
            WeatherTheme.MONSOON_RAIN -> listOf(Color(0xFF0C1520), Color(0xFF192B3E), Color(0xFF233E54), Color(0xFF152230))
            WeatherTheme.ALPINE_SNOW -> listOf(Color(0xFF172740), Color(0xFF304B6E), Color(0xFF5F82A6), Color(0xFF9EBAD1))
            WeatherTheme.NIGHT_AURORA -> listOf(Color(0xFF050914), Color(0xFF0B1F2E), Color(0xFF0F3B3E), Color(0xFF1E234D))
            WeatherTheme.MIST_FOG -> listOf(Color(0xFF182430), Color(0xFF2D3F4E), Color(0xFF4D6673), Color(0xFF79949E))
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (w <= 1f || h <= 1f) return@Canvas

        // Sky gradient
        drawRect(
            brush = Brush.verticalGradient(colors = skyColors)
        )

        // Luminous atmospheric sun / aurora glow orb
        val orbColor = when (theme) {
            WeatherTheme.MOUNTAIN_SUN -> Color(0xFFFFE59E)
            WeatherTheme.NIGHT_AURORA -> Color(0xFF28D5A8)
            WeatherTheme.ALPINE_SNOW -> Color(0xFFCBE7FF)
            WeatherTheme.MONSOON_RAIN -> Color(0xFF4B7BEC)
            WeatherTheme.MIST_FOG -> Color(0xFFB5CED9)
        }
        val driftX = sin(phase * Math.PI * 2.0).toFloat() * w * 0.04f
        val orbCenter = Offset(w * 0.72f + driftX, h * 0.24f)
        val orbRadius = (w * 0.65f).coerceAtLeast(1f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(orbColor.copy(alpha = 0.48f), orbColor.copy(alpha = 0.14f), Color.Transparent),
                center = orbCenter,
                radius = orbRadius
            ),
            radius = orbRadius,
            center = orbCenter
        )

        // Secondary mint/violet ribbon for depth
        val secondaryRadius = (w * 0.58f).coerceAtLeast(1f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF8C6BFF).copy(alpha = 0.26f), Color.Transparent),
                center = Offset(w * 0.22f - driftX * 0.8f, h * 0.36f),
                radius = secondaryRadius
            ),
            radius = secondaryRadius,
            center = Offset(w * 0.22f - driftX * 0.8f, h * 0.36f)
        )

        // Distant mountain silhouette layer 1
        val backPeak = Path().apply {
            moveTo(0f, h * 0.70f)
            cubicTo(w * 0.22f, h * 0.55f, w * 0.42f, h * 0.64f, w * 0.64f, h * 0.50f)
            cubicTo(w * 0.82f, h * 0.42f, w * 0.92f, h * 0.56f, w, h * 0.52f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            path = backPeak,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF1E3A4C).copy(alpha = 0.55f), Color(0xFF0A1420).copy(alpha = 0.85f)),
                startY = h * 0.45f,
                endY = h
            )
        )

        // Foreground mountain ridge layer 2
        val frontPeak = Path().apply {
            moveTo(0f, h * 0.78f)
            cubicTo(w * 0.18f, h * 0.66f, w * 0.38f, h * 0.72f, w * 0.58f, h * 0.65f)
            cubicTo(w * 0.78f, h * 0.59f, w * 0.90f, h * 0.71f, w, h * 0.68f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            path = frontPeak,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF102436).copy(alpha = 0.78f), Color(0xFF060B14).copy(alpha = 0.96f)),
                startY = h * 0.62f,
                endY = h
            )
        )

        // Weather particles (auto-disabled on Budget / Feather tier)
        if (cfg.useParticles) {
            when (theme) {
                WeatherTheme.MONSOON_RAIN -> {
                    particles.forEach { p ->
                        val y = ((p.yOffset + phase * p.speed * 2f) % 1.1f) * h
                        val x = p.xFrac * w - y * 0.12f
                        drawLine(
                            color = Color(0xFFCDE7FF).copy(alpha = p.alpha * 0.65f),
                            start = Offset(x, y),
                            end = Offset(x - 6f, y + 26f + p.size * 5f),
                            strokeWidth = 1.6f,
                            cap = StrokeCap.Round
                        )
                    }
                }
                WeatherTheme.ALPINE_SNOW -> {
                    particles.forEach { p ->
                        val y = ((p.yOffset + phase * p.speed) % 1.05f) * h
                        val x = p.xFrac * w + cos((phase * 6.28 + p.yOffset * 10)).toFloat() * 18f
                        drawCircle(
                            color = Color.White.copy(alpha = p.alpha),
                            radius = p.size * 1.4f,
                            center = Offset(x, y)
                        )
                    }
                }
                WeatherTheme.NIGHT_AURORA -> {
                    particles.forEach { p ->
                        val twinkle = (0.4f + 0.6f * sin(phase * 6.28 + p.yOffset * 18).toFloat()).coerceIn(0f, 1f)
                        drawCircle(
                            color = Color(0xFFE7FFF7).copy(alpha = p.alpha * twinkle),
                            radius = p.size * 0.9f,
                            center = Offset(p.xFrac * w, p.yOffset * h * 0.56f)
                        )
                    }
                }
                else -> {
                    particles.forEach { p ->
                        val y = ((p.yOffset - phase * p.speed * 0.4f) % 1f).let { if (it < 0) it + 1f else it } * h
                        drawCircle(
                            color = orbColor.copy(alpha = p.alpha * 0.35f),
                            radius = p.size * 2.2f,
                            center = Offset(p.xFrac * w, y)
                        )
                    }
                }
            }
        }

        // Dynamic scrim dim (used for Control Center / Drawer / Lock overlays)
        if (dimAmount > 0.01f) {
            drawRect(color = Color.Black.copy(alpha = dimAmount.coerceIn(0f, 0.78f)))
        }
    }
}
