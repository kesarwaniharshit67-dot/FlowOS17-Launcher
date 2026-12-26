package com.flowos17.launcher.ui.lockscreen

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flowos17.launcher.engine.LuminousShapes
import com.flowos17.launcher.engine.flexiblePress
import com.flowos17.launcher.engine.flexibleSpring
import com.flowos17.launcher.engine.luminousGlass
import com.flowos17.launcher.model.LauncherSettings
import com.flowos17.launcher.model.NotificationCardItem
import com.flowos17.launcher.model.NotificationLayout
import com.flowos17.launcher.ui.components.LivingClockWidget

/**
 * ColorOS 17 Flux Lock Screen & Full-Screen AOD:
 * - Living Clock shrinks incrementally as bottom-entry notification cards arrive
 * - Supports Stack vs List frosted notification layout
 * - Toggleable Full-Screen AOD dim mode
 * - Swipe up with Living Flow elastic rebound to unlock into Home Screen
 */
@Composable
fun FluxLockScreen(
    timeText: String,
    dateText: String,
    settings: LauncherSettings,
    notifications: List<NotificationCardItem>,
    onUnlock: () -> Unit,
    onToggleTorch: () -> Unit,
    batteryPercent: Int = 85,
    isCharging: Boolean = false,
    onClockOffsetChange: (Float, Float) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val accent = remember(settings.accentColorHex) { Color(settings.accentColorHex) }
    var isAod by remember { mutableStateOf(false) }
    var dragX by remember(settings.clockOffsetX) { androidx.compose.runtime.mutableFloatStateOf(settings.clockOffsetX) }
    var dragY by remember(settings.clockOffsetY) { androidx.compose.runtime.mutableFloatStateOf(settings.clockOffsetY) }

    // Living Clock shrinks incrementally per notification (up to 3)
    val targetClockScale = if (isAod) {
        0.78f * settings.clockScale
    } else {
        (1.06f - (notifications.size.coerceAtMost(3) * 0.08f)) * settings.clockScale
    }
    val animClockScale by animateFloatAsState(
        targetValue = targetClockScale,
        animationSpec = flexibleSpring(settings.animationSpeed, bouncy = false),
        label = "lockClockScale"
    )

    val aodDim by animateFloatAsState(
        targetValue = if (isAod) 0.72f else 0.14f,
        animationSpec = flexibleSpring(settings.animationSpeed, bouncy = false),
        label = "aodDim"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = aodDim))
            .pointerInput(Unit) {
                var accum = 0f
                detectVerticalDragGestures(
                    onDragStart = { accum = 0f },
                    onDragEnd = {
                        if (accum < -90f) {
                            if (isAod) isAod = false else onUnlock()
                        }
                    }
                ) { _, dragAmount -> accum += dragAmount }
            }
            .clickable { if (isAod) isAod = false }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 56.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Living Clock + AOD toggle chip
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .flexiblePress(pressedScale = 0.94f)
                            .luminousGlass(
                                shape = LuminousShapes.Pill,
                                alphaOverride = 0.28f,
                                accentGlow = accent
                            )
                            .clickable { isAod = !isAod }
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            Icon(Icons.Rounded.WbSunny, null, tint = Color(0xFFFFD166), modifier = Modifier.size(13.dp))
                            Text(
                                text = if (isAod) "AOD Active • Tap to Wake" else "${settings.weatherTheme.label} • Tap for AOD",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .luminousGlass(
                                shape = LuminousShapes.Pill,
                                alphaOverride = 0.28f,
                                accentGlow = if (isCharging) Color(0xFF34E89E) else accent
                            )
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = if (isCharging) "⚡ $batteryPercent%" else "$batteryPercent%",
                            color = if (isCharging) Color(0xFF34E89E) else Color.White.copy(alpha = 0.85f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (!isAod && (dragX != 0f || dragY != 0f)) {
                        Box(
                            modifier = Modifier
                                .luminousGlass(shape = LuminousShapes.Pill, alphaOverride = 0.28f)
                                .clickable {
                                    dragX = 0f
                                    dragY = 0f
                                    onClockOffsetChange(0f, 0f)
                                }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text("Reset", color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(22.dp))
                Box(
                    modifier = Modifier
                        .graphicsLayer {
                            translationX = dragX
                            translationY = dragY
                        }
                        .pointerInput(isAod) {
                            if (!isAod) {
                                detectDragGestures(
                                    onDragEnd = { onClockOffsetChange(dragX, dragY) }
                                ) { change, dragAmount ->
                                    change.consume()
                                    dragX = (dragX + dragAmount.x).coerceIn(-120f, 120f)
                                    dragY = (dragY + dragAmount.y).coerceIn(-40f, 220f)
                                }
                            }
                        }
                ) {
                    LivingClockWidget(
                        timeText = timeText,
                        dateText = dateText,
                        style = settings.clockStyle,
                        scale = animClockScale,
                        isAod = isAod,
                        accentColor = accent
                    )
                }
            }

            // Bottom-entry Dynamic Notification Cards (Stack or List)
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (!isAod && notifications.isNotEmpty()) {
                    val shown = notifications.take(if (settings.notificationLayout == NotificationLayout.STACK) 2 else 3)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(if (settings.notificationLayout == NotificationLayout.STACK) (-12).dp else 8.dp)
                    ) {
                        shown.forEachIndexed { idx, item ->
                            val scale = if (settings.notificationLayout == NotificationLayout.STACK) {
                                1f - idx * 0.04f
                            } else 1f
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .graphicsLayer {
                                        scaleX = scale
                                        scaleY = scale
                                        alpha = 1f - idx * 0.14f
                                    }
                                    .luminousGlass(
                                        shape = LuminousShapes.CardMedium,
                                        alphaOverride = 0.48f,
                                        accentGlow = item.accentColor,
                                        strongRim = idx == 0
                                    )
                                    .padding(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(item.appName, color = item.accentColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text(item.timeText, color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp)
                                }
                                Text(item.title, color = Color.White, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                Text(item.body, color = Color.White.copy(alpha = 0.78f), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(22.dp))
                }

                // Bottom shortcuts + swipe-up hint
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LockShortcut(Icons.Rounded.FlashlightOn, onToggleTorch)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable(onClick = onUnlock)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowUp,
                            contentDescription = "Unlock",
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "Swipe up to unlock",
                            color = Color.White.copy(alpha = 0.75f),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    LockShortcut(Icons.Rounded.CameraAlt, onUnlock)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .width(120.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.65f))
                )
            }
        }
    }
}

@Composable
private fun LockShortcut(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .flexiblePress(pressedScale = 0.86f)
            .luminousGlass(shape = CircleShape, alphaOverride = 0.36f, strongRim = true)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, null, tint = Color.White, modifier = Modifier.size(20.dp))
    }
}
