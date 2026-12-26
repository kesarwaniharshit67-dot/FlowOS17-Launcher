package com.flowos17.launcher.ui.theme

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import com.flowos17.launcher.engine.BakedBlurEngine
import com.flowos17.launcher.engine.LocalLuminousConfig
import com.flowos17.launcher.model.WeatherTheme
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

object FlowPalette {
    val MintGlow = Color(0xFF28D5A8)
    val AquaPulse = Color(0xFF2CE5D0)
    val AzureLight = Color(0xFF4C9AFF)
    val AuroraViolet = Color(0xFF8B5CF6)
    val SunAmber = Color(0xFFFFC95C)
    val CoralAlert = Color(0xFFF43F5E)
    val PureWhite = Color(0xFFFFFFFF)
}

private data class WeatherParticle(
    val xFrac: Float,
    val yOffset: Float,
    val speed: Float,
    val size: Float,
    val alpha: Float
)

/**
 * Dual-Pipeline Mountain Way & Cyber Grid Dynamic Wallpaper:
 * - When `useBakedBackdrop == true` (overlay open on Android 10+ / 2GB RAM), renders
 *   the pre-baked ~9KB StackBlur bitmap at ~0.2ms/frame GPU cost instead of live blur!
 * - Pauses continuous animation loop completely when obscured or in background (`isAnimating = false`).
 */
@Composable
fun MountainWayWallpaper(
    theme: WeatherTheme,
    dimAmount: Float = 0f,
    useBakedBackdrop: Boolean = false,
    isAnimating: Boolean = true,
    modifier: Modifier = Modifier
) {
    val cfg = LocalLuminousConfig.current

    if (useBakedBackdrop && cfg.useBakedBlur) {
        val accentArgb = remember(cfg.accentColor) { cfg.accentColor.toArgb() }
        val bakedBmp = remember(theme, cfg.darkMode, accentArgb, cfg.blurRadius) {
            BakedBlurEngine.getBakedGlassBackdrop(theme, cfg.darkMode, accentArgb, cfg.blurRadius)
        }
        Box(modifier = modifier.fillMaxSize()) {
            Image(
                bitmap = bakedBmp.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            if (dimAmount > 0.01f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = dimAmount.coerceIn(0f, 0.78f)))
                )
            }
        }
        return
    }

    val phase = if (isAnimating && cfg.useParticles) {
        val infinite = rememberInfiniteTransition(label = "wpTransition")
        val p by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = if (theme == WeatherTheme.MONSOON_RAIN) 1800 else 12000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "wpPhase"
        )
        p
    } else {
        0.22f
    }

    val particles = remember(theme, cfg.resolvedTier.maxParticles) {
        val count = cfg.resolvedTier.maxParticles.coerceAtMost(
            when (theme) {
                WeatherTheme.MONSOON_RAIN -> 44
                WeatherTheme.ALPINE_SNOW -> 36
                WeatherTheme.NIGHT_AURORA -> 30
                WeatherTheme.CYBER_GRID -> 24
                else -> 16
            }
        )
        val rng = Random(42 + theme.ordinal)
        List(count) {
            WeatherParticle(
                xFrac = rng.nextFloat(),
                yOffset = rng.nextFloat(),
                speed = 0.55f + rng.nextFloat() * 0.9f,
                size = 1.5f + rng.nextFloat() * 3.6f,
                alpha = 0.18f + rng.nextFloat() * 0.50f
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
            WeatherTheme.CYBER_GRID -> listOf(Color(0xFF09071A), Color(0xFF160E33), Color(0xFF271452), Color(0xFF120F28))
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (w <= 1f || h <= 1f) return@Canvas

        drawRect(brush = Brush.verticalGradient(colors = skyColors))

        val orbColor = when (theme) {
            WeatherTheme.MOUNTAIN_SUN -> Color(0xFFFFE59E)
            WeatherTheme.NIGHT_AURORA -> Color(0xFF28D5A8)
            WeatherTheme.ALPINE_SNOW -> Color(0xFFCBE7FF)
            WeatherTheme.MONSOON_RAIN -> Color(0xFF4B7BEC)
            WeatherTheme.MIST_FOG -> Color(0xFFB5CED9)
            WeatherTheme.CYBER_GRID -> Color(0xFFF43F5E)
        }
        val driftX = sin(phase * Math.PI * 2.0).toFloat() * w * 0.04f
        val orbCenter = Offset(w * 0.72f + driftX, h * 0.24f)
        val orbRadius = (w * 0.65f).coerceAtLeast(1f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(orbColor.copy(alpha = 0.46f), orbColor.copy(alpha = 0.14f), Color.Transparent),
                center = orbCenter,
                radius = orbRadius
            ),
            radius = orbRadius,
            center = orbCenter
        )

        val secondaryRadius = (w * 0.58f).coerceAtLeast(1f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(cfg.accentColor.copy(alpha = 0.28f), Color.Transparent),
                center = Offset(w * 0.22f - driftX * 0.8f, h * 0.36f),
                radius = secondaryRadius
            ),
            radius = secondaryRadius,
            center = Offset(w * 0.22f - driftX * 0.8f, h * 0.36f)
        )

        if (theme == WeatherTheme.CYBER_GRID) {
            // Perspective neon synth grid horizon
            val horizonY = h * 0.66f
            val gridColor = Color(0xFF8B5CF6).copy(alpha = 0.32f)
            for (i in 0..8) {
                val t = i / 8f
                val y = horizonY + (h - horizonY) * (t * t)
                drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1.6f)
            }
            for (i in -5..5) {
                drawLine(
                    gridColor.copy(alpha = 0.26f),
                    Offset(w * 0.5f + i * w * 0.03f, horizonY),
                    Offset(w * 0.5f + i * w * 0.22f, h),
                    strokeWidth = 1.5f
                )
            }
        } else {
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
        }

        if (cfg.useParticles && particles.isNotEmpty()) {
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
                else -> {
                    particles.forEach { p ->
                        val twinkle = (0.4f + 0.6f * sin(phase * 6.28 + p.yOffset * 18).toFloat()).coerceIn(0f, 1f)
                        drawCircle(
                            color = orbColor.copy(alpha = p.alpha * twinkle * 0.55f),
                            radius = p.size * 1.6f,
                            center = Offset(p.xFrac * w, p.yOffset * h * 0.64f)
                        )
                    }
                }
            }
        }

        if (dimAmount > 0.01f) {
            drawRect(color = Color.Black.copy(alpha = dimAmount.coerceIn(0f, 0.78f)))
        }
    }
}
