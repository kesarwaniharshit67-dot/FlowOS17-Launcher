package com.flowos17.launcher.ui.controlcenter

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flowos17.launcher.engine.LuminousShapes
import com.flowos17.launcher.engine.flexiblePress
import com.flowos17.launcher.engine.luminousGlass
import com.flowos17.launcher.engine.touchFollowingLight
import com.flowos17.launcher.model.NotificationCardItem
import com.flowos17.launcher.ui.components.FloatingIslandNavBar

/**
 * ColorOS 17 Control Center & Notification Center:
 * - Fully circular Quick Settings toggles with contour glow & touch-following light
 * - Pill-shaped brightness & volume sliders
 * - Expanded Media Player with pulsing / chasing-light comet seek bar
 * - Swipe horizontally between Control Center & Notification Center
 */
@Composable
fun ControlCenterOverlay(
    initialShowNotifications: Boolean,
    wifiOn: Boolean,
    mobileOn: Boolean,
    bluetoothOn: Boolean,
    torchOn: Boolean,
    darkModeOn: Boolean,
    brightness: Float,
    volume: Float,
    notifications: List<NotificationCardItem>,
    onToggleWifi: () -> Unit,
    onToggleMobile: () -> Unit,
    onToggleBluetooth: () -> Unit,
    onToggleTorch: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onOpenSettings: () -> Unit,
    onClearNotifications: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showNotifications by remember(initialShowNotifications) { mutableStateOf(initialShowNotifications) }
    var dndOn by remember { mutableStateOf(false) }
    var rotateOn by remember { mutableStateOf(true) }
    var batterySaver by remember { mutableStateOf(false) }
    var airplaneOn by remember { mutableStateOf(false) }
    var turboBoost by remember { mutableStateOf(true) }
    var isPlaying by remember { mutableStateOf(true) }
    var trackProgress by remember { mutableFloatStateOf(0.46f) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.62f))
            .pointerInput(showNotifications) {
                var accum = 0f
                detectHorizontalDragGestures(
                    onDragStart = { accum = 0f },
                    onDragEnd = {
                        if (accum < -65f && showNotifications) showNotifications = false
                        else if (accum > 65f && !showNotifications) showNotifications = true
                    }
                ) { _, dragAmount -> accum += dragAmount }
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 48.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar with Settings / Close + Switcher
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (showNotifications) "Notifications" else "Control Center",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .flexiblePress(pressedScale = 0.90f)
                                .luminousGlass(shape = CircleShape, alphaOverride = 0.36f)
                                .clickable(onClick = onOpenSettings),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Settings, "Settings", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .flexiblePress(pressedScale = 0.90f)
                                .luminousGlass(shape = CircleShape, alphaOverride = 0.36f)
                                .clickable(onClick = onDismiss),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Close, "Close", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (showNotifications) {
                    NotificationPane(
                        notifications = notifications,
                        onClear = onClearNotifications
                    )
                } else {
                    // Media Player with pulsing comet seek bar
                    LuminousMediaCard(
                        isPlaying = isPlaying,
                        progress = trackProgress,
                        onTogglePlay = { isPlaying = !isPlaying },
                        onSeek = { trackProgress = it }
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Fully circular Quick Settings toggles (ColorOS 17 signature!)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .luminousGlass(
                                shape = LuminousShapes.CardLarge,
                                alphaOverride = 0.40f,
                                accentGlow = Color(0xFF4CFFD0),
                                strongRim = true
                            )
                            .padding(horizontal = 14.dp, vertical = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            CircularToggle(Icons.Rounded.Wifi, "Wi-Fi", wifiOn, Color(0xFF4C9AFF), onToggleWifi)
                            CircularToggle(Icons.Rounded.SignalCellularAlt, "5G Data", mobileOn, Color(0xFF28D5A8), onToggleMobile)
                            CircularToggle(Icons.Rounded.Bluetooth, "Bluetooth", bluetoothOn, Color(0xFF6B8AFF), onToggleBluetooth)
                            CircularToggle(Icons.Rounded.FlashlightOn, "Torch", torchOn, Color(0xFFFFC95C), onToggleTorch)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            CircularToggle(Icons.Rounded.DarkMode, "Dark", darkModeOn, Color(0xFFA77BFF), onToggleDarkMode)
                            CircularToggle(Icons.Rounded.DoNotDisturbOn, "DND", dndOn, Color(0xFFFF6E5B)) { dndOn = !dndOn }
                            CircularToggle(Icons.Rounded.ScreenRotation, "Rotate", rotateOn, Color(0xFF2CE5D0)) { rotateOn = !rotateOn }
                            CircularToggle(Icons.Rounded.Speed, "Laminar", turboBoost, Color(0xFF4CFFD0)) { turboBoost = !turboBoost }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            CircularToggle(Icons.Rounded.BatterySaver, "Saver", batterySaver, Color(0xFFFFC95C)) { batterySaver = !batterySaver }
                            CircularToggle(Icons.Rounded.AirplanemodeActive, "Flight", airplaneOn, Color(0xFFFF7A59)) { airplaneOn = !airplaneOn }
                            Spacer(modifier = Modifier.width(66.dp))
                            Spacer(modifier = Modifier.width(66.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Pill Brightness & Volume Sliders
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        GlassSliderCard(
                            icon = Icons.Rounded.BrightnessHigh,
                            label = "${(brightness * 100).toInt()}%",
                            value = brightness,
                            accent = Color(0xFFFFD166),
                            onValueChange = onBrightnessChange,
                            modifier = Modifier.weight(1f)
                        )
                        GlassSliderCard(
                            icon = Icons.AutoMirrored.Rounded.VolumeUp,
                            label = "${(volume * 100).toInt()}%",
                            value = volume,
                            accent = Color(0xFF4CFFD0),
                            onValueChange = onVolumeChange,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Bottom Floating Island Switcher
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                FloatingIslandNavBar(
                    items = listOf("Notifications", "Control Center"),
                    selectedIndex = if (showNotifications) 0 else 1,
                    onSelect = { showNotifications = (it == 0) }
                )
            }
        }
    }
}

@Composable
private fun CircularToggle(
    icon: ImageVector,
    label: String,
    active: Boolean,
    activeColor: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(68.dp)
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .flexiblePress(pressedScale = 0.87f)
                .luminousGlass(
                    shape = CircleShape,
                    tint = if (active) activeColor else Color(0xFF1A2230),
                    alphaOverride = if (active) 0.78f else 0.45f,
                    accentGlow = if (active) activeColor else Color.White,
                    elevation = if (active) 10.dp else 2.dp,
                    strongRim = active
                )
                .touchFollowingLight(glowColor = if (active) Color.White else activeColor)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(23.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            color = if (active) Color.White else Color.White.copy(alpha = 0.68f),
            fontSize = 10.5.sp,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1
        )
    }
}

@Composable
private fun GlassSliderCard(
    icon: ImageVector,
    label: String,
    value: Float,
    accent: Color,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .luminousGlass(
                shape = RoundedCornerShape(24.dp),
                alphaOverride = 0.42f,
                accentGlow = accent
            )
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            Text(label, color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = accent,
                inactiveTrackColor = Color.White.copy(alpha = 0.22f)
            )
        )
    }
}

@Composable
private fun LuminousMediaCard(
    isPlaying: Boolean,
    progress: Float,
    onTogglePlay: () -> Unit,
    onSeek: (Float) -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "comet")
    val cometOffset by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "cometOffset"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .luminousGlass(
                shape = LuminousShapes.CardLarge,
                tint = Color(0xFF1A2844),
                alphaOverride = 0.56f,
                accentGlow = Color(0xFF4C9AFF),
                strongRim = true
            )
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF4C9AFF), Color(0xFF8C6BFF), Color(0xFF28D5A8))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text("♫", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Midnight Flow", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                Text("ColorOS Audio • Lossless", color = Color.White.copy(alpha = 0.72f), fontSize = 11.5.sp, maxLines = 1)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.SkipPrevious, "Prev", tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(24.dp))
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .flexiblePress(pressedScale = 0.88f)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.22f))
                        .clickable(onClick = onTogglePlay),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = "Play/Pause",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Icon(Icons.Rounded.SkipNext, "Next", tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(24.dp))
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        // Interactive Pulsing Comet Seek Bar (drag or tap anywhere)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(22.dp)
                .pointerInput(Unit) {
                    detectHorizontalDragGestures { change, _ ->
                        change.consume()
                        val frac = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                        onSeek(frac)
                    }
                },
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.16f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.coerceIn(0.05f, 1f))
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFF4C9AFF),
                                    if (isPlaying && cometOffset > 0.5f) Color.White else Color(0xFF4CFFD0),
                                    Color(0xFF28D5A8)
                                )
                            )
                        )
                )
            }
        }
    }
}

@Composable
private fun NotificationPane(
    notifications: List<NotificationCardItem>,
    onClear: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${notifications.size} active alerts",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 12.sp
            )
            if (notifications.isNotEmpty()) {
                Text(
                    text = "Clear all",
                    color = Color(0xFF4CFFD0),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable(onClick = onClear)
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(notifications, key = { it.id }) { item ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .luminousGlass(
                            shape = LuminousShapes.CardMedium,
                            alphaOverride = 0.48f,
                            accentGlow = item.accentColor
                        )
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(item.appName, color = item.accentColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(item.timeText, color = Color.White.copy(alpha = 0.6f), fontSize = 10.5.sp)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(item.title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    Text(item.body, color = Color.White.copy(alpha = 0.76f), fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}
