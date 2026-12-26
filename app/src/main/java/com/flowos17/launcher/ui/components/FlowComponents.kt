package com.flowos17.launcher.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DirectionsSubway
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flowos17.launcher.engine.LocalLuminousConfig
import com.flowos17.launcher.engine.LuminousShapes
import com.flowos17.launcher.engine.flexiblePress
import com.flowos17.launcher.engine.luminousGlass
import com.flowos17.launcher.engine.touchFollowingLight
import com.flowos17.launcher.model.AppInfo
import com.flowos17.launcher.model.IconShapeStyle
import com.flowos17.launcher.model.LiveAlertItem
import com.flowos17.launcher.model.LiveAlertType
import com.flowos17.launcher.model.LivingClockStyle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * ColorOS 17 Status Bar:
 * Right-side order: Battery > Wi-Fi > Stacked Dual-SIM signal bars
 * Left-side: time + optional Live Alert capsule slot
 */
@Composable
fun ColorOSStatusBar(
    timeText: String,
    batteryPercent: Int,
    isCharging: Boolean,
    wifiConnected: Boolean,
    liveAlert: LiveAlertItem?,
    showLiveAlert: Boolean,
    onTapLiveAlert: () -> Unit,
    onTapLeftPull: () -> Unit,
    onTapRightPull: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Left side: Time (tap pulls Notification Center)
        Box(
            modifier = Modifier
                .weight(1f)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onTapLeftPull
                ),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = timeText,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.2.sp
            )
        }

        // Center: Fluid Cloud / Live Alert Capsule
        if (showLiveAlert && liveAlert != null) {
            LiveAlertCapsule(
                alert = liveAlert,
                onClick = onTapLiveAlert
            )
        }

        // Right side: ColorOS 17 order -> Battery > Wi-Fi > Dual-SIM signal
        Row(
            modifier = Modifier
                .weight(1f)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onTapRightPull
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End
        ) {
            // Battery pill with charging bolt
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (isCharging) Color(0xFF1DB954).copy(alpha = 0.28f)
                        else Color.White.copy(alpha = 0.14f)
                    )
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                if (isCharging) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = Color(0xFF4CFF9F),
                        modifier = Modifier.size(12.dp)
                    )
                }
                Text(
                    text = "$batteryPercent%",
                    color = Color.White,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.width(6.dp))

            // Wi-Fi icon
            Icon(
                imageVector = Icons.Rounded.Wifi,
                contentDescription = "Wi-Fi",
                tint = if (wifiConnected) Color.White else Color.White.copy(alpha = 0.35f),
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))

            // Combined stacked Dual-SIM signal bars (ColorOS 17 signature)
            Canvas(modifier = Modifier.size(width = 16.dp, height = 12.dp)) {
                val barW = 2.6.dp.toPx()
                val gap = 1.4.dp.toPx()
                val heights = listOf(0.38f, 0.58f, 0.78f, 1.0f)
                heights.forEachIndexed { idx, frac ->
                    val x = idx * (barW + gap)
                    // SIM 1 top bar
                    val h1 = size.height * 0.58f * frac
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(x, size.height * 0.62f - h1),
                        size = Size(barW, h1),
                        cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx())
                    )
                    // SIM 2 bottom dot/bar
                    drawRoundRect(
                        color = if (idx < 3) Color.White.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.35f),
                        topLeft = Offset(x, size.height * 0.76f),
                        size = Size(barW, size.height * 0.22f),
                        cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx())
                    )
                }
            }
        }
    }
}

/**
 * ColorOS 17 Fluid Cloud / Live Alert translucent capsule pill
 */
@Composable
fun LiveAlertCapsule(
    alert: LiveAlertItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "liveAlert")
    val pulse by infinite.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing), RepeatMode.Reverse),
        label = "pulse"
    )

    val icon = when (alert.type) {
        LiveAlertType.MUSIC -> Icons.Rounded.MusicNote
        LiveAlertType.CHARGING -> Icons.Rounded.BatteryChargingFull
        LiveAlertType.TIMER -> Icons.Rounded.Timer
        LiveAlertType.TRAIN_PNR -> Icons.Rounded.DirectionsSubway
        LiveAlertType.DELIVERY -> Icons.Rounded.LocalShipping
        LiveAlertType.GAME_BOOST -> Icons.Rounded.SportsEsports
    }

    Row(
        modifier = modifier
            .flexiblePress(pressedScale = 0.90f)
            .luminousGlass(
                shape = LuminousShapes.Pill,
                tint = Color(0xFF0A0F18),
                alphaOverride = 0.72f,
                accentGlow = alert.accentColor,
                elevation = 10.dp,
                strongRim = true
            )
            .touchFollowingLight(glowColor = alert.accentColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(18.dp)
                .clip(CircleShape)
                .background(alert.accentColor.copy(alpha = 0.28f * pulse)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = alert.accentColor,
                modifier = Modifier.size(12.dp)
            )
        }
        Text(
            text = alert.badge,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
        // Mini animated glow waveform bars for Music / Charging
        if (alert.type == LiveAlertType.MUSIC || alert.type == LiveAlertType.CHARGING) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(0.55f, 1.0f, 0.72f).forEachIndexed { idx, base ->
                    val h = (6f + 7f * ((pulse + idx * 0.25f) % 1f) * base).dp
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .height(h)
                            .clip(CircleShape)
                            .background(alert.accentColor)
                    )
                }
            }
        }
    }
}

/**
 * ColorOS 17 Living Clock:
 * Transitions gracefully between AOD, Lock Screen, and Home Screen with 5 font styles.
 */
@Composable
fun LivingClockWidget(
    timeText: String,
    dateText: String,
    style: LivingClockStyle,
    scale: Float = 1f,
    isAod: Boolean = false,
    accentColor: Color = Color(0xFF7BE8D0),
    modifier: Modifier = Modifier
) {
    val parts = timeText.split(":")
    val hour = parts.getOrElse(0) { "10" }
    val minute = parts.getOrElse(1) { "17" }

    val textColor = if (isAod) Color.White.copy(alpha = 0.78f) else Color.White

    AnimatedContent(
        targetState = style,
        transitionSpec = { (fadeIn() + scaleIn(initialScale = 0.94f)) togetherWith (fadeOut() + scaleOut(targetScale = 1.04f)) },
        label = "clockStyle",
        modifier = modifier
    ) { currentStyle ->
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = dateText.uppercase(Locale.getDefault()),
                color = textColor.copy(alpha = if (isAod) 0.55f else 0.85f),
                fontSize = (12f * scale).sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.8.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            when (currentStyle) {
                LivingClockStyle.TALL_GLASS -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = if (!isAod) {
                            Modifier
                                .luminousGlass(
                                    shape = RoundedCornerShape(28.dp),
                                    alphaOverride = 0.18f,
                                    accentGlow = accentColor,
                                    elevation = 0.dp
                                )
                                .padding(horizontal = 20.dp, vertical = 6.dp)
                        } else Modifier
                    ) {
                        Text(hour, color = textColor, fontSize = (62f * scale).sp, fontWeight = FontWeight.Light, letterSpacing = (-2).sp)
                        Text(":", color = accentColor.copy(alpha = if (isAod) 0.6f else 0.95f), fontSize = (52f * scale).sp, fontWeight = FontWeight.Thin, modifier = Modifier.offset(y = (-4).dp))
                        Text(minute, color = textColor, fontSize = (62f * scale).sp, fontWeight = FontWeight.Medium, letterSpacing = (-2).sp)
                    }
                }
                LivingClockStyle.FLUX_BOLD -> {
                    Text("$hour:$minute", color = textColor, fontSize = (66f * scale).sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-3).sp)
                }
                LivingClockStyle.MINIMAL_SOFT -> {
                    Text("$hour:$minute", color = textColor, fontSize = (58f * scale).sp, fontWeight = FontWeight.Normal, fontFamily = FontFamily.SansSerif, letterSpacing = 2.sp)
                }
                LivingClockStyle.MINIMAL_SPLIT -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(hour, color = textColor, fontSize = (54f * scale).sp, fontWeight = FontWeight.Black, lineHeight = (50f * scale).sp)
                        Text(minute, color = accentColor, fontSize = (54f * scale).sp, fontWeight = FontWeight.Light, lineHeight = (50f * scale).sp)
                    }
                }
                LivingClockStyle.CYBER_NEON -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = if (!isAod) {
                            Modifier
                                .luminousGlass(
                                    shape = RoundedCornerShape(16.dp),
                                    tint = Color(0xFF140D2E),
                                    alphaOverride = 0.56f,
                                    accentGlow = Color(0xFFF43F5E),
                                    strongRim = true,
                                    elevation = 0.dp
                                )
                                .padding(horizontal = 20.dp, vertical = 6.dp)
                        } else Modifier
                    ) {
                        Text(hour, color = Color(0xFFF43F5E), fontSize = (60f * scale).sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                        Text(":", color = Color(0xFF8B5CF6), fontSize = (52f * scale).sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                        Text(minute, color = Color(0xFF4CFFD0), fontSize = (60f * scale).sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                    }
                }
            }
        }
    }
}

/**
 * Light Shadow App Icon tile with real Android bitmap OR luminous glyph.
 * Supports adaptive Monochrome tint mode, Flexible Feedback spring tilt, and unread badge.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppIconTile(
    app: AppInfo,
    iconSizeDp: Dp = 56.dp,
    shapeStyle: IconShapeStyle = IconShapeStyle.SQUIRCLE,
    showLabel: Boolean = true,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val cfg = LocalLuminousConfig.current
    val haptic = LocalHapticFeedback.current
    val shape = remember(shapeStyle, iconSizeDp) {
        RoundedCornerShape(iconSizeDp * shapeStyle.cornerFraction)
    }
    val monoFilter = remember(cfg.monochromeIcons) {
        if (cfg.monochromeIcons) {
            ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.08f) })
        } else null
    }

    Column(
        modifier = modifier
            .flexiblePress(pressedScale = 0.88f)
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick?.let { cb ->
                    {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        cb()
                    }
                }
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(iconSizeDp),
            contentAlignment = Alignment.Center
        ) {
            val safeBmp = app.iconBitmap?.takeIf { !it.isRecycled && it.width > 0 && it.height > 0 }
            if (safeBmp != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .luminousGlass(
                            shape = shape,
                            tint = if (cfg.monochromeIcons) cfg.accentColor else app.accentColor,
                            alphaOverride = if (cfg.monochromeIcons) 0.24f else 0.12f,
                            accentGlow = if (cfg.monochromeIcons) cfg.accentColor else app.accentColor,
                            elevation = 6.dp
                        )
                        .touchFollowingLight(glowColor = Color.White, radiusPx = 120f)
                ) {
                    Image(
                        bitmap = safeBmp.asImageBitmap(),
                        contentDescription = app.label,
                        colorFilter = monoFilter,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(shape)
                    )
                }
            } else {
                // Luminous Acrylic Light-Shadow icon fallback
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(shape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    app.accentColor.copy(alpha = 0.95f),
                                    app.accentColor.copy(alpha = 0.62f)
                                )
                            )
                        )
                        .luminousGlass(
                            shape = shape,
                            tint = app.accentColor,
                            alphaOverride = 0.20f,
                            accentGlow = Color.White,
                            elevation = 6.dp
                        )
                        .touchFollowingLight(glowColor = Color.White, radiusPx = 120f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = app.label.take(1).uppercase(Locale.getDefault()),
                        color = Color.White,
                        fontSize = (iconSizeDp.value * 0.40f).sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Unread badge pill
            if (app.badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 4.dp, y = (-4).dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFF4D4F))
                        .padding(horizontal = 5.dp, vertical = 1.5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (app.badgeCount > 99) "99+" else app.badgeCount.toString(),
                        color = Color.White,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (showLabel) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = app.label,
                color = if (cfg.darkMode) Color.White else Color(0xFF101828),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * ColorOS 17 Global Floating Island Navigation Bar:
 * Transparent frosted capsule floating over scrollable content with
 * horizontal swipe-to-switch between tabs!
 */
@Composable
fun FloatingIslandNavBar(
    items: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val cfg = LocalLuminousConfig.current

    Row(
        modifier = modifier
            .luminousGlass(
                shape = LuminousShapes.Pill,
                alphaOverride = if (cfg.darkMode) 0.48f else 0.72f,
                accentGlow = Color(0xFF28D5A8),
                elevation = 14.dp,
                strongRim = true
            )
            .touchFollowingLight(glowColor = Color(0xFF7BE8D0))
            .pointerInput(selectedIndex, items.size) {
                var accum = 0f
                detectHorizontalDragGestures(
                    onDragStart = { accum = 0f },
                    onDragEnd = {
                        if (accum < -55f && selectedIndex < items.lastIndex) {
                            onSelect(selectedIndex + 1)
                        } else if (accum > 55f && selectedIndex > 0) {
                            onSelect(selectedIndex - 1)
                        }
                    }
                ) { _, dragAmount -> accum += dragAmount }
            }
            .padding(horizontal = 6.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEachIndexed { idx, label ->
            val active = idx == selectedIndex
            Box(
                modifier = Modifier
                    .flexiblePress(pressedScale = 0.92f)
                    .clip(LuminousShapes.Pill)
                    .background(
                        if (active) Color(0xFF28D5A8).copy(alpha = if (cfg.darkMode) 0.28f else 0.24f)
                        else Color.Transparent
                    )
                    .clickable { onSelect(idx) }
                    .padding(horizontal = 16.dp, vertical = 9.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    color = if (active) Color(0xFF4CFFD0) else Color.White.copy(alpha = 0.74f),
                    fontSize = 12.5.sp,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * ColorOS 17 Frosted Glass Long-Press App Context Menu:
 * Supports Open, App Info, Hide/Unhide in Vault, and Uninstall actions.
 */
@Composable
fun AppContextMenuDialog(
    app: AppInfo,
    onOpen: () -> Unit,
    onAppInfo: () -> Unit,
    onToggleHide: () -> Unit,
    onUninstall: () -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 36.dp)
                .luminousGlass(
                    shape = LuminousShapes.CardLarge,
                    tint = Color(0xFF101828),
                    alphaOverride = 0.86f,
                    accentGlow = app.accentColor,
                    elevation = 20.dp,
                    strongRim = true
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AppIconTile(app = app, iconSizeDp = 42.dp, showLabel = false, onClick = onOpen)
                Column {
                    Text(app.label, color = Color.White, fontSize = 15.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    Text(app.category.label, color = app.accentColor, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            ContextMenuRow(Icons.AutoMirrored.Rounded.OpenInNew, "Open App", Color.White, onOpen)
            ContextMenuRow(Icons.Rounded.Info, "App Info", Color(0xFF7BB7FF), onAppInfo)
            ContextMenuRow(
                icon = if (app.isHidden) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                label = if (app.isHidden) "Unhide from Vault" else "Hide in Vault",
                tint = Color(0xFF4CFFD0),
                onClick = onToggleHide
            )
            ContextMenuRow(Icons.Rounded.DeleteOutline, "Uninstall", Color(0xFFFF6E5B), onUninstall)
        }
    }
}

@Composable
private fun ContextMenuRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .flexiblePress(pressedScale = 0.95f)
            .clip(LuminousShapes.CardCompact)
            .background(Color.White.copy(alpha = 0.08f))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(18.dp))
        Text(label, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

fun formatNowTime(): String = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
fun formatNowDate(): String = SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(Date())
