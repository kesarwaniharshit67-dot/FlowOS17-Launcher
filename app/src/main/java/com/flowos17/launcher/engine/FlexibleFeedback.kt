package com.flowos17.launcher.engine

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import com.flowos17.launcher.model.PerformanceTier

/**
 * ColorOS 17 Flexible Feedback System:
 * Makes buttons, icons, folders, and cards physically compress under finger pressure,
 * subtly deform toward touch offset, and rebound with velocity-adaptive spring physics.
 */
fun <T> flexibleSpring(
    speedMultiplier: Float = 1.0f,
    bouncy: Boolean = true
) = spring<T>(
    dampingRatio = if (bouncy) 0.64f else 0.86f,
    stiffness = (if (bouncy) Spring.StiffnessMediumLow else Spring.StiffnessMedium) *
        speedMultiplier.coerceIn(0.6f, 1.6f)
)

fun Modifier.flexiblePress(
    enabled: Boolean = true,
    pressedScale: Float = 0.91f,
    enableTilt: Boolean = true,
    enableHaptic: Boolean = true
): Modifier = composed {
    if (!enabled) return@composed this

    val cfg = LocalLuminousConfig.current
    val haptic = LocalHapticFeedback.current

    var isPressed by remember { mutableStateOf(false) }
    var tiltX by remember { mutableFloatStateOf(0f) }
    var tiltY by remember { mutableFloatStateOf(0f) }

    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = if (cfg.resolvedTier == PerformanceTier.FEATHER) 0.80f else 0.56f,
            stiffness = 520f * cfg.animationSpeed.coerceIn(0.6f, 1.6f)
        ),
        label = "flexScale"
    )

    val animTiltX by animateFloatAsState(
        targetValue = if (isPressed && enableTilt && cfg.resolvedTier != PerformanceTier.FEATHER) tiltX else 0f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 460f),
        label = "flexTiltX"
    )

    val animTiltY by animateFloatAsState(
        targetValue = if (isPressed && enableTilt && cfg.resolvedTier != PerformanceTier.FEATHER) tiltY else 0f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 460f),
        label = "flexTiltY"
    )

    this
        .pointerInput(enableHaptic) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                isPressed = true
                if (enableHaptic) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                val w = size.width.coerceAtLeast(1).toFloat()
                val h = size.height.coerceAtLeast(1).toFloat()
                val nx = ((down.position.x / w) - 0.5f) * 2f
                val ny = ((down.position.y / h) - 0.5f) * 2f
                tiltY = nx * 6.5f
                tiltX = -ny * 6.5f
                waitForUpOrCancellation()
                isPressed = false
            }
        }
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
            rotationX = animTiltX
            rotationY = animTiltY
            cameraDistance = 14f * density
        }
}
