package com.flowos17.launcher.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flowos17.launcher.engine.LuminousShapes
import com.flowos17.launcher.engine.flexiblePress
import com.flowos17.launcher.engine.luminousGlass
import com.flowos17.launcher.model.DeviceMetrics
import com.flowos17.launcher.model.IconShapeStyle
import com.flowos17.launcher.model.LauncherSettings
import com.flowos17.launcher.model.LivingClockStyle
import com.flowos17.launcher.model.NotificationLayout
import com.flowos17.launcher.model.PerformanceTier
import com.flowos17.launcher.model.WeatherTheme
import com.flowos17.launcher.ui.components.FloatingIslandNavBar

/**
 * ColorOS 17 Settings Hub with Global Floating Island bottom navigation:
 * Tabs: Appearance • Engine • Layout • System
 */
@Composable
fun LauncherSettingsSheet(
    settings: LauncherSettings,
    metrics: DeviceMetrics,
    liveFps: Float,
    onUpdateSettings: (LauncherSettings) -> Unit,
    onSetDefaultLauncher: () -> Unit,
    onOpenNotificationAccess: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var tab by remember { mutableIntStateOf(0) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.68f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 50.dp, bottom = 18.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("FlowOS 17 Settings", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("All-in-One ColorOS 17 Launcher Engine", color = Color(0xFF4CFFD0), fontSize = 11.5.sp)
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

            Spacer(modifier = Modifier.height(14.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (tab) {
                    0 -> {
                        // Appearance & Flux Themes
                        SectionCard("Flux Weather Wallpaper") {
                            ChipRow(
                                options = WeatherTheme.entries.map { it.label },
                                selectedIndex = settings.weatherTheme.ordinal,
                                onSelect = { onUpdateSettings(settings.copy(weatherTheme = WeatherTheme.entries[it])) }
                            )
                        }
                        SectionCard("Living Clock Style") {
                            ChipRow(
                                options = LivingClockStyle.entries.map { it.label },
                                selectedIndex = settings.clockStyle.ordinal,
                                onSelect = { onUpdateSettings(settings.copy(clockStyle = LivingClockStyle.entries[it])) }
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            SliderSetting(
                                label = "Clock Scale",
                                value = settings.clockScale,
                                valueText = "${(settings.clockScale * 100).toInt()}%",
                                range = 0.75f..1.25f,
                                onChange = { onUpdateSettings(settings.copy(clockScale = it)) }
                            )
                        }
                        SectionCard("Icon Shape & Style") {
                            ChipRow(
                                options = IconShapeStyle.entries.map { it.label },
                                selectedIndex = settings.iconShape.ordinal,
                                onSelect = { onUpdateSettings(settings.copy(iconShape = IconShapeStyle.entries[it])) }
                            )
                            ToggleSetting("Dark Luminous Theme", settings.darkMode) {
                                onUpdateSettings(settings.copy(darkMode = it))
                            }
                            ToggleSetting("Use System Wallpaper", settings.useSystemWallpaper) {
                                onUpdateSettings(settings.copy(useSystemWallpaper = it))
                            }
                        }
                    }
                    1 -> {
                        // Engine Optimization for ALL phones
                        SectionCard("Device Profile (${metrics.resolvedTier.displayName})") {
                            Text(
                                text = "RAM: ${metrics.availableRamMb}/${metrics.totalRamMb} MB • CPU: ${metrics.cpuCores} cores • ${metrics.refreshRateHz.toInt()}Hz • Live: ${liveFps.toInt()} FPS • API ${metrics.apiLevel}",
                                color = Color(0xFF4CFFD0),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            PerformanceTier.entries.forEach { tier ->
                                val selected = settings.performanceTier == tier
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .flexiblePress(pressedScale = 0.96f)
                                        .luminousGlass(
                                            shape = LuminousShapes.CardCompact,
                                            tint = if (selected) Color(0xFF28D5A8) else Color(0xFF141923),
                                            alphaOverride = if (selected) 0.28f else 0.34f,
                                            accentGlow = if (selected) Color(0xFF4CFFD0) else Color.White,
                                            strongRim = selected
                                        )
                                        .clickable { onUpdateSettings(settings.copy(performanceTier = tier)) }
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(tier.displayName, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Text(tier.description, color = Color.White.copy(alpha = 0.68f), fontSize = 11.sp)
                                    }
                                    if (selected) {
                                        Icon(Icons.Rounded.CheckCircle, null, tint = Color(0xFF4CFFD0), modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                        SectionCard("Textured Visual Effects") {
                            ToggleSetting("Contour Glow Borders", settings.contourGlowEnabled) {
                                onUpdateSettings(settings.copy(contourGlowEnabled = it))
                            }
                            ToggleSetting("Progressive Blur (Flagship)", settings.progressiveBlurEnabled) {
                                onUpdateSettings(settings.copy(progressiveBlurEnabled = it))
                            }
                            ToggleSetting("Live Alerts / Fluid Cloud", settings.liveAlertsEnabled) {
                                onUpdateSettings(settings.copy(liveAlertsEnabled = it))
                            }
                            SliderSetting(
                                label = "Living Flow Speed",
                                value = settings.animationSpeed,
                                valueText = String.format("%.1fx", settings.animationSpeed),
                                range = 0.6f..1.5f,
                                onChange = { onUpdateSettings(settings.copy(animationSpeed = it)) }
                            )
                        }
                    }
                    2 -> {
                        // Layout & Lock Screen Notifications
                        SectionCard("Home Screen Grid") {
                            ChipRow(
                                options = listOf("4 Columns", "5 Columns"),
                                selectedIndex = if (settings.gridColumns == 5) 1 else 0,
                                onSelect = { onUpdateSettings(settings.copy(gridColumns = if (it == 1) 5 else 4)) }
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            SliderSetting(
                                label = "Icon Size",
                                value = settings.iconSizeDp,
                                valueText = "${settings.iconSizeDp.toInt()} dp",
                                range = 44f..68f,
                                onChange = { onUpdateSettings(settings.copy(iconSizeDp = it)) }
                            )
                            ToggleSetting("Hide Icon Names", settings.hideIconNames) {
                                onUpdateSettings(settings.copy(hideIconNames = it))
                            }
                            ToggleSetting("Lock Home Layout", settings.lockLayout) {
                                onUpdateSettings(settings.copy(lockLayout = it))
                            }
                        }
                        SectionCard("Lock Screen Notifications") {
                            ChipRow(
                                options = NotificationLayout.entries.map { it.label },
                                selectedIndex = settings.notificationLayout.ordinal,
                                onSelect = { onUpdateSettings(settings.copy(notificationLayout = NotificationLayout.entries[it])) }
                            )
                        }
                    }
                    else -> {
                        // Real OS Launcher Setup
                        SectionCard("Default Launcher Setup") {
                            ActionRow(
                                icon = Icons.Rounded.Home,
                                title = "Set FlowOS 17 as Default Home",
                                subtitle = "Replaces your phone's stock launcher cleanly",
                                onClick = onSetDefaultLauncher
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            ActionRow(
                                icon = Icons.Rounded.NotificationsActive,
                                title = "Enable Live Alerts & Badges",
                                subtitle = "Grant Notification Access for Fluid Cloud & unread counts",
                                onClick = onOpenNotificationAccess
                            )
                        }
                        SectionCard("About FlowOS 17") {
                            Text("FlowOS 17 Launcher v17.0.0", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text(
                                "Inspired by ColorOS 17 Living Flow Design with Unified Luminous Rendering Engine, Laminar Flow adaptive tiering, Flexible Feedback spring physics, Flux Living Clock, Smart Large Folders, Instant Alphabet Jump Drawer, and glassy Control Center.",
                                color = Color.White.copy(alpha = 0.72f),
                                fontSize = 12.sp
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Global Floating Island Bottom Nav
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                FloatingIslandNavBar(
                    items = listOf("Theme", "Engine", "Layout", "System"),
                    selectedIndex = tab,
                    onSelect = { tab = it }
                )
            }
        }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .luminousGlass(
                shape = LuminousShapes.CardMedium,
                alphaOverride = 0.44f,
                accentGlow = Color(0xFF4CFFD0)
            )
            .padding(16.dp)
    ) {
        Text(title, color = Color.White, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(10.dp))
        content()
    }
}

@Composable
private fun ToggleSetting(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = Color.White.copy(alpha = 0.88f), fontSize = 13.sp)
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Color(0xFF28D5A8)
            )
        )
    }
}

@Composable
private fun SliderSetting(
    label: String,
    value: Float,
    valueText: String,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, color = Color.White.copy(alpha = 0.85f), fontSize = 12.5.sp)
            Text(valueText, color = Color(0xFF4CFFD0), fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = Color(0xFF28D5A8),
                inactiveTrackColor = Color.White.copy(alpha = 0.22f)
            )
        )
    }
}

@Composable
private fun ChipRow(options: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.take(4).forEachIndexed { idx, label ->
            val active = idx == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .flexiblePress(pressedScale = 0.92f)
                    .clip(LuminousShapes.Pill)
                    .background(if (active) Color(0xFF28D5A8).copy(alpha = 0.30f) else Color.White.copy(alpha = 0.12f))
                    .clickable { onSelect(idx) }
                    .padding(vertical = 8.dp, horizontal = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label.split(" ").first(),
                    color = if (active) Color(0xFF4CFFD0) else Color.White.copy(alpha = 0.78f),
                    fontSize = 11.sp,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun ActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .flexiblePress(pressedScale = 0.96f)
            .clip(LuminousShapes.CardCompact)
            .background(Color.White.copy(alpha = 0.10f))
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, null, tint = Color(0xFF4CFFD0), modifier = Modifier.size(22.dp))
        Column {
            Text(title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = Color.White.copy(alpha = 0.68f), fontSize = 11.sp)
        }
    }
}
