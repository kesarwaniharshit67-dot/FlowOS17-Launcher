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
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SportsEsports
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
import com.flowos17.launcher.engine.LocalLuminousConfig
import com.flowos17.launcher.engine.LuminousShapes
import com.flowos17.launcher.engine.flexiblePress
import com.flowos17.launcher.engine.luminousGlass
import com.flowos17.launcher.engine.touchFollowingLight
import com.flowos17.launcher.model.DeviceMetrics
import com.flowos17.launcher.model.NotificationCardItem
import com.flowos17.launcher.ui.components.FloatingIslandNavBar

/**
 * Upgraded Flagship Control Center (v17.1):
 * - 2x1 Hero Pill Toggles (Wi-Fi & 5G Data) + 4x2 Circular Toggles incl. Game Space
 * - Live RAM-Ready Bar with one-tap trim
 * - Interactive Comet Seek Bar Media Card
 * - Horizontal swipe between Control Center & Notification Center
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
    metrics: DeviceMetrics,
    notifications: List<NotificationCardItem>,
    onToggleWifi: () -> Unit,
    onToggleMobile: () -> Unit,
    onToggleBluetooth: () -> Unit,
    onToggleTorch: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onOpenGameSpace: () -> Unit,
    onTrimMemory: () -> Unit,
    onOpenSettings: () -> Unit,
    onClearNotifications: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cfg = LocalLuminousConfig.current
    var showNotifications by remember(initialShowNotifications) { mutableStateOf(initialShowNotifications) }
    var dndOn by remember { mutableStateOf(false) }
    var rotateOn by remember { mutableStateOf(true) }
    var batterySaver by remember { mutableStateOf(false) }
    var airplaneOn by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(true) }
    var trackProgress by remember { mutableFloatStateOf(0.46f) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.56f))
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
                .padding(horizontal = 18.dp, vertical = 46.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (showNotifications) "Notifications" else "Control Center",
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (showNotifications) "${notifications.size} active" else cfg.activeGlassPipelineName,
                            color = Color(0xFF4CFFD0),
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .flexiblePress(pressedScale = 0.90f)
                                .luminousGlass(shape = CircleShape, alphaOverride = 0.42f)
                                .clickable(onClick = onOpenSettings),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Settings, "Settings", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .flexiblePress(pressedScale = 0.90f)
                                .luminousGlass(shape = CircleShape, alphaOverride = 0.42f)
                                .clickable(onClick = onDismiss),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Close, "Close", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (showNotifications) {
                    NotificationPane(notifications = notifications, onClear = onClearNotifications)
                } else {
                    // 2x1 Hero Pill Toggles (Wi-Fi & 5G Data)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HeroPillToggle(
                            icon = Icons.Rounded.Wifi,
                            title = "Wi-Fi",
                            subtitle = if (wifiOn) "Connected" else "Off",
                            active = wifiOn,
                            accent = Color(0xFF4C9AFF),
                            onClick = onToggleWifi,
                            modifier = Modifier.weight(1f)
                        )
                        HeroPillToggle(
                            icon = Icons.Rounded.SignalCellularAlt,
                            title = "5G Data",
                            subtitle = if (mobileOn) "Active" else "Off",
                            active = mobileOn,
                            accent = Color(0xFF28D5A8),
                            onClick = onToggleMobile,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Interactive Media Card with pulsing comet seek bar
                    LuminousMediaCard(
                        isPlaying = isPlaying,
                        progress = trackProgress,
                        animateComet = !cfg.reducedMotion,
                        onTogglePlay = { isPlaying = !isPlaying },
                        onSeek = { trackProgress = it }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Fully Circular Quick Settings Grid (incl. Game Mode!)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .luminousGlass(
                                shape = LuminousShapes.CardLarge,
                                alphaOverride = 0.44f,
                                strongRim = true
                            )
                            .padding(horizontal = 12.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            CircularToggle(Icons.Rounded.Bluetooth, "Bluetooth", bluetoothOn, Color(0xFF6B8AFF), onToggleBluetooth)
                            CircularToggle(Icons.Rounded.FlashlightOn, "Torch", torchOn, Color(0xFFFFC95C), onToggleTorch)
                            CircularToggle(Icons.Rounded.DarkMode, "Dark", darkModeOn, Color(0xFF8B5CF6), onToggleDarkMode)
                            CircularToggle(Icons.Rounded.SportsEsports, "Game", true, Color(0xFFF43F5E), onOpenGameSpace)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            CircularToggle(Icons.Rounded.DoNotDisturbOn, "DND", dndOn, Color(0xFFFF6E5B)) { dndOn = !dndOn }
                            CircularToggle(Icons.Rounded.ScreenRotation, "Rotate", rotateOn, Color(0xFF2CE5D0)) { rotateOn = !rotateOn }
                            CircularToggle(Icons.Rounded.BatterySaver, "Saver", batterySaver, Color(0xFFFFC95C)) { batterySaver = !batterySaver }
                            CircularToggle(Icons.Rounded.AirplanemodeActive, "Flight", airplaneOn, Color(0xFFFF7A59)) { airplaneOn = !airplaneOn }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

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
                            accent = cfg.accentColor,
                            onValueChange = onVolumeChange,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // One-Tap RAM Health Strip
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .flexiblePress(pressedScale = 0.96f)
                            .luminousGlass(shape = LuminousShapes.Pill, alphaOverride = 0.44f, strongRim = true)
                            .clickable(onClick = onTrimMemory)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Memory, null, tint = Color(0xFF4CFFD0), modifier = Modifier.size(16.dp))
                            Text(
                                text = "Free ${metrics.availableRamMb} MB • Heap ${metrics.appHeapUsedMb} MB",
                                color = Color.White,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Rounded.Speed, null, tint = Color(0xFF4CFFD0), modifier = Modifier.size(14.dp))
                            Text("Trim", color = Color(0xFF4CFFD0), fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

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
private fun HeroPillToggle(
    icon: ImageVector,
    title: String,
    subtitle: String,
    active: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(64.dp)
            .flexiblePress(pressedScale = 0.94f)
            .luminousGlass(
                shape = LuminousShapes.Pill,
                tint = if (active) accent else Color(0xFF1A2230),
                alphaOverride = if (active) 0.56f else 0.42f,
                accentGlow = if (active) accent else Color.White,
                strongRim = active
            )
            .touchFollowingLight(glowColor = if (active) Color.White else accent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (active) Color.White.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = title, tint = Color.White, modifier = Modifier.size(20.dp))
        }
        Column {
            Text(title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(subtitle, color = Color.White.copy(alpha = 0.78f), fontSize = 10.5.sp, maxLines = 1)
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
                .size(54.dp)
                .flexiblePress(pressedScale = 0.87f)
                .luminousGlass(
                    shape = CircleShape,
                    tint = if (active) activeColor else Color(0xFF1A2230),
                    alphaOverride = if (active) 0.76f else 0.45f,
                    accentGlow = if (active) activeColor else Color.White,
                    elevation = if (active) 10.dp else 2.dp,
                    strongRim = active
                )
                .touchFollowingLight(glowColor = if (active) Color.White else activeColor)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(22.dp))
        }
        Spacer(modifier = Modifier.height(5.dp))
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
            .luminousGlass(shape = RoundedCornerShape(24.dp), alphaOverride = 0.44f, accentGlow = accent)
            .padding(horizontal = 14.dp, vertical = 8.dp)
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
    animateComet: Boolean,
    onTogglePlay: () -> Unit,
    onSeek: (Float) -> Unit
) {
    val cometOffset = if (isPlaying && animateComet) {
        val infinite = rememberInfiniteTransition(label = "comet")
        val c by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
            label = "cometOffset"
        )
        c
    } else 0f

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
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF4C9AFF), Color(0xFF8B5CF6), Color(0xFF28D5A8)))),
                contentAlignment = Alignment.Center
            ) {
                Text("♫", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Midnight Flow", color = Color.White, fontSize = 14.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                Text("ColorOS Audio • Lossless", color = Color.White.copy(alpha = 0.72f), fontSize = 11.sp, maxLines = 1)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.SkipPrevious, "Prev", tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(22.dp))
                Box(
                    modifier = Modifier
                        .size(38.dp)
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
                        modifier = Modifier.size(20.dp)
                    )
                }
                Icon(Icons.Rounded.SkipNext, "Next", tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(22.dp))
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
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
            Text("${notifications.size} active alerts", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
            if (notifications.isNotEmpty()) {
                Text(
                    "Clear all",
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
                        .luminousGlass(shape = LuminousShapes.CardMedium, alphaOverride = 0.50f, accentGlow = item.accentColor)
                        .padding(14.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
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
