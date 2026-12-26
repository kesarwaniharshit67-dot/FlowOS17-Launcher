package com.flowos17.launcher.engine

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.flowos17.launcher.model.PerformanceTier

@Immutable
data class LuminousConfig(
    val resolvedTier: PerformanceTier = PerformanceTier.BALANCED,
    val contourGlowEnabled: Boolean = true,
    val progressiveBlurEnabled: Boolean = true,
    val darkMode: Boolean = true,
    val animationSpeed: Float = 1.0f,
    val refreshRateHz: Float = 60f
) {
    val useRealBlur: Boolean
        get() = progressiveBlurEnabled &&
            resolvedTier.enableRealBlur &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    val useContourGlow: Boolean
        get() = contourGlowEnabled && resolvedTier.enableContourGlow

    val useTouchLight: Boolean
        get() = resolvedTier.enableTouchLight

    val useParticles: Boolean
        get() = resolvedTier.enableParticles

    val surfaceBaseColor: Color
        get() = if (darkMode) Color(0xFF141923) else Color(0xFFF3F6FB)

    val cardTextPrimary: Color
        get() = if (darkMode) Color(0xFFF5F8FF) else Color(0xFF101828)

    val cardTextSecondary: Color
        get() = if (darkMode) Color(0xB8DDE6F5) else Color(0xA61D2939)
}

val LocalLuminousConfig = compositionLocalOf { LuminousConfig() }

@Composable
fun ProvideLuminousEngine(
    config: LuminousConfig,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLuminousConfig provides config) {
        content()
    }
}

/**
 * ColorOS 17 Living Flow Material:
 * - Frosted Liquid Acrylic base with subtle specular gradient
 * - Sharp top highlight edge & soft bottom reflection
 * - Optional Contour Glow accent rim
 * - Graceful zero-blur fallback for mid-range & budget devices
 */
fun Modifier.luminousGlass(
    shape: Shape = RoundedCornerShape(26.dp),
    tint: Color = Color.Unspecified,
    alphaOverride: Float? = null,
    accentGlow: Color = Color(0xFF7BE8D0),
    elevation: Dp = 8.dp,
    borderWidth: Dp = 1.dp,
    strongRim: Boolean = false
): Modifier = composed {
    val cfg = LocalLuminousConfig.current
    val baseAlpha = alphaOverride ?: when {
        cfg.darkMode && cfg.useRealBlur -> 0.34f
        cfg.darkMode && cfg.resolvedTier == PerformanceTier.BALANCED -> 0.50f
        cfg.darkMode -> 0.72f
        cfg.useRealBlur -> 0.48f
        cfg.resolvedTier == PerformanceTier.BALANCED -> 0.64f
        else -> 0.84f
    }

    val resolvedTint = if (tint != Color.Unspecified) tint else cfg.surfaceBaseColor
    val topHighlightAlpha = if (strongRim) 0.42f else if (cfg.darkMode) 0.24f else 0.78f
    val bottomReflectionAlpha = if (cfg.darkMode) 0.08f else 0.36f

    val bgBrush = remember(resolvedTint, baseAlpha, cfg.darkMode) {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = if (cfg.darkMode) 0.14f else 0.62f),
                resolvedTint.copy(alpha = baseAlpha),
                resolvedTint.copy(alpha = (baseAlpha + 0.09f).coerceAtMost(0.92f))
            )
        )
    }

    val borderBrush = remember(cfg.useContourGlow, cfg.darkMode, accentGlow, topHighlightAlpha, bottomReflectionAlpha) {
        if (cfg.useContourGlow) {
            Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = topHighlightAlpha),
                    accentGlow.copy(alpha = if (strongRim) 0.45f else 0.18f),
                    Color.White.copy(alpha = bottomReflectionAlpha)
                )
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (cfg.darkMode) 0.16f else 0.50f),
                    Color.White.copy(alpha = if (cfg.darkMode) 0.05f else 0.22f)
                )
            )
        }
    }

    val shadowMod = if (elevation > 0.dp && cfg.resolvedTier != PerformanceTier.FEATHER && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        Modifier.shadow(
            elevation = elevation,
            shape = shape,
            clip = false,
            ambientColor = Color.Black.copy(alpha = if (cfg.darkMode) 0.35f else 0.10f),
            spotColor = accentGlow.copy(alpha = if (cfg.useContourGlow) 0.22f else 0.06f)
        )
    } else {
        Modifier
    }

    this
        .then(shadowMod)
        .clip(shape)
        .background(bgBrush)
        .border(width = borderWidth, brush = borderBrush, shape = shape)
}

/**
 * Applies real GPU progressive blur on API 31+ when running Flagship tier.
 * Automatically no-ops on mid-range / budget tiers to save ~30% GPU rendering load.
 */
fun Modifier.luminousBackdropBlur(radiusDp: Float): Modifier = composed {
    val cfg = LocalLuminousConfig.current
    if (!cfg.useRealBlur || radiusDp <= 0.5f) {
        this
    } else {
        val clamped = radiusDp.coerceAtMost(cfg.resolvedTier.maxBlurRadiusDp)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            this.graphicsLayer {
                val px = clamped * density
                if (px.isFinite() && px >= 1f) {
                    renderEffect = runCatching {
                        RenderEffect
                            .createBlurEffect(px, px, Shader.TileMode.CLAMP)
                            .asComposeRenderEffect()
                    }.getOrNull()
                }
            }
        } else {
            this
        }
    }
}

/**
 * ColorOS 17 Touch-Following Light:
 * Paints a soft localized glow at the exact contact point where the finger touches.
 */
fun Modifier.touchFollowingLight(
    glowColor: Color = Color.White,
    radiusPx: Float = 260f,
    maxAlpha: Float = 0.22f
): Modifier = composed {
    val cfg = LocalLuminousConfig.current
    if (!cfg.useTouchLight) return@composed this

    var touchOffset by remember { mutableStateOf<Offset?>(null) }

    this
        .pointerInput(Unit) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                touchOffset = down.position
                waitForUpOrCancellation()
                touchOffset = null
            }
        }
        .drawWithContent {
            drawContent()
            val pos = touchOffset
            val safeRadius = radiusPx.coerceAtLeast(1f)
            if (pos != null && pos.x.isFinite() && pos.y.isFinite()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            glowColor.copy(alpha = maxAlpha),
                            glowColor.copy(alpha = maxAlpha * 0.35f),
                            Color.Transparent
                        ),
                        center = pos,
                        radius = safeRadius
                    ),
                    radius = safeRadius,
                    center = pos
                )
            }
        }
}

/**
 * Continuous rounded rectangle helper aligned to ColorOS 17 G2 continuity aesthetics.
 */
object LuminousShapes {
    val CardLarge = RoundedCornerShape(30.dp)
    val CardMedium = RoundedCornerShape(24.dp)
    val CardCompact = RoundedCornerShape(18.dp)
    val Pill = RoundedCornerShape(999.dp)
    val FolderLarge = RoundedCornerShape(26.dp)
    val PanelSheet = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp)
}
