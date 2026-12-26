package com.flowos17.launcher.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.SportsEsports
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
import com.flowos17.launcher.engine.BakedBlurEngine
import com.flowos17.launcher.engine.LocalLuminousConfig
import com.flowos17.launcher.engine.LuminousShapes
import com.flowos17.launcher.engine.flexiblePress
import com.flowos17.launcher.engine.luminousGlass
import com.flowos17.launcher.model.DeviceMetrics
import com.flowos17.launcher.model.IconShapeStyle
import com.flowos17.launcher.model.LauncherSettings
import com.flowos17.launcher.model.LivingClockStyle
import com.flowos17.launcher.model.NotificationLayout
import com.flowos17.launcher.model.PerformanceTier
import com.flowos17.launcher.model.ThemePreset
import com.flowos17.launcher.model.WeatherTheme
import com.flowos17.launcher.ui.components.FloatingIslandNavBar

/**
 * FlowOS 17.1 Themes Studio & Engine Settings Hub:
 * Tabs: Themes • Engine • Layout • System
 */
@Composable
fun LauncherSettingsSheet(
    settings: LauncherSettings,
    metrics: DeviceMetrics,
    liveFps: Float,
    iconCacheKb: Int,
    onUpdateSettings: (LauncherSettings) -> Unit,
    onOpenGameSpace: () -> Unit,
    onOpenPinSetup: () -> Unit,
    onSetDefaultLauncher: () -> Unit,
    onOpenNotificationAccess: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cfg = LocalLuminousConfig.current
    var tab by remember { mutableIntStateOf(0) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.62f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 48.dp, bottom = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Themes & Engine", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("Android 10+ • 2GB RAM Tuned • v17.1.0", color = Color(0xFF4CFFD0), fontSize = 11.sp)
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

            Spacer(modifier = Modifier.height(12.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (tab) {
                    0 -> {
                        // Flagship One-Tap Theme Presets
                        SectionCard("Flagship Theme Studio") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ThemePreset.entries.forEach { preset ->
                                    val selected = settings.activePresetId == preset.id
                                    val accent = Color(preset.accentHex)
                                    Column(
                                        modifier = Modifier
                                            .flexiblePress(pressedScale = 0.92f)
                                            .luminousGlass(
                                                shape = LuminousShapes.CardCompact,
                                                tint = accent,
                                                alphaOverride = if (selected) 0.46f else 0.20f,
                                                accentGlow = accent,
                                                strongRim = selected
                                            )
                                            .clickable {
                                                onUpdateSettings(
                                                    settings.copy(
                                                        activePresetId = preset.id,
                                                        weatherTheme = preset.weatherTheme,
                                                        clockStyle = preset.clockStyle,
                                                        iconShape = preset.iconShape,
                                                        accentColorHex = preset.accentHex,
                                                        darkMode = preset.darkMode,
                                                        glassOpacity = preset.glassOpacity,
                                                        monochromeIcons = preset.monochromeIcons
                                                    )
                                                )
                                            }
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(CircleShape)
                                                .background(accent)
                                                .border(2.dp, Color.White.copy(alpha = if (selected) 0.95f else 0.35f), CircleShape)
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(preset.label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        // Accent Color Swatches
                        SectionCard("Contour Accent & Glass") {
                            val swatches = listOf(0xFF28D5A8L, 0xFF8B5CF6L, 0xFF4C9AFFL, 0xFFF43F5EL, 0xFFFF7A59L, 0xFFFFC95CL)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                swatches.forEach { hex ->
                                    val active = settings.accentColorHex == hex
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .flexiblePress(pressedScale = 0.88f)
                                            .clip(CircleShape)
                                            .background(Color(hex))
                                            .border(if (active) 3.dp else 1.dp, Color.White.copy(alpha = if (active) 0.95f else 0.35f), CircleShape)
                                            .clickable { onUpdateSettings(settings.copy(accentColorHex = hex)) }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            SliderSetting("Glass Frost Opacity", settings.glassOpacity, "${(settings.glassOpacity * 100).toInt()}%", 0.24f..0.82f) {
                                onUpdateSettings(settings.copy(glassOpacity = it))
                            }
                            SliderSetting("Baked Blur Radius", settings.blurRadius.toFloat(), "r=${settings.blurRadius}", 2f..8f) {
                                onUpdateSettings(settings.copy(blurRadius = it.toInt()))
                            }
                        }

                        SectionCard("Dynamic Wallpaper Scene") {
                            ScrollChipRow(
                                options = WeatherTheme.entries.map { it.label },
                                selectedIndex = settings.weatherTheme.ordinal,
                                onSelect = { onUpdateSettings(settings.copy(weatherTheme = WeatherTheme.entries[it])) }
                            )
                        }

                        SectionCard("Living Clock (5 Styles)") {
                            ScrollChipRow(
                                options = LivingClockStyle.entries.map { it.label },
                                selectedIndex = settings.clockStyle.ordinal,
                                onSelect = { onUpdateSettings(settings.copy(clockStyle = LivingClockStyle.entries[it])) }
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            SliderSetting("Clock Scale", settings.clockScale, "${(settings.clockScale * 100).toInt()}%", 0.75f..1.25f) {
                                onUpdateSettings(settings.copy(clockScale = it))
                            }
                        }

                        SectionCard("Icon Shape & Tint") {
                            ScrollChipRow(
                                options = IconShapeStyle.entries.map { it.label },
                                selectedIndex = settings.iconShape.ordinal,
                                onSelect = { onUpdateSettings(settings.copy(iconShape = IconShapeStyle.entries[it])) }
                            )
                            ToggleSetting("Monochrome Adaptive Icons", settings.monochromeIcons) {
                                onUpdateSettings(settings.copy(monochromeIcons = it))
                            }
                            ToggleSetting("Dark Luminous Theme", settings.darkMode) {
                                onUpdateSettings(settings.copy(darkMode = it))
                            }
                            ToggleSetting("Use System Wallpaper", settings.useSystemWallpaper) {
                                onUpdateSettings(settings.copy(useSystemWallpaper = it))
                            }
                        }
                    }
                    1 -> {
                        // Ultra-Low-RAM Telemetry & Performance Tiers
                        SectionCard("Live Engine Telemetry (${cfg.activeGlassPipelineName})") {
                            Text(
                                text = "Free RAM: ${metrics.availableRamMb}/${metrics.totalRamMb} MB • Score: ${metrics.ramReadyScore}%\nLauncher Heap: ${metrics.appHeapUsedMb}/${metrics.appHeapMaxMb} MB\nIcon Cache: ${iconCacheKb} KB • Baked Glass: ${BakedBlurEngine.cacheSizeKb()} KB\nDisplay: ${metrics.refreshRateHz.toInt()}Hz • Live: ${liveFps.toInt()} FPS • API ${metrics.apiLevel}",
                                color = Color(0xFF4CFFD0),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 17.sp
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
                                            alphaOverride = if (selected) 0.28f else 0.36f,
                                            strongRim = selected
                                        )
                                        .clickable { onUpdateSettings(settings.copy(performanceTier = tier)) }
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(tier.displayName, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Text(tier.description, color = Color.White.copy(alpha = 0.70f), fontSize = 10.5.sp)
                                    }
                                    if (selected) {
                                        Icon(Icons.Rounded.CheckCircle, null, tint = Color(0xFF4CFFD0), modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }

                        SectionCard("Visual & Motion Optimization") {
                            ToggleSetting("Baked 9KB StackBlur (Android 10+)", settings.bakedGlassEnabled) {
                                onUpdateSettings(settings.copy(bakedGlassEnabled = it))
                            }
                            ToggleSetting("GPU Progressive Blur (API 31+)", settings.progressiveBlurEnabled) {
                                onUpdateSettings(settings.copy(progressiveBlurEnabled = it))
                            }
                            ToggleSetting("Contour Glow Borders", settings.contourGlowEnabled) {
                                onUpdateSettings(settings.copy(contourGlowEnabled = it))
                            }
                            ToggleSetting("Live Alerts / Fluid Cloud", settings.liveAlertsEnabled) {
                                onUpdateSettings(settings.copy(liveAlertsEnabled = it))
                            }
                            ToggleSetting("Reduced Motion (Battery Save)", settings.reducedMotion) {
                                onUpdateSettings(settings.copy(reducedMotion = it))
                            }
                            SliderSetting("Spring Speed", settings.animationSpeed, String.format("%.1fx", settings.animationSpeed), 0.6f..1.5f) {
                                onUpdateSettings(settings.copy(animationSpeed = it))
                            }
                        }
                    }
                    2 -> {
                        SectionCard("Home Screen Grid") {
                            ScrollChipRow(
                                options = listOf("4 Columns", "5 Columns"),
                                selectedIndex = if (settings.gridColumns == 5) 1 else 0,
                                onSelect = { onUpdateSettings(settings.copy(gridColumns = if (it == 1) 5 else 4)) }
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            SliderSetting("Icon Size", settings.iconSizeDp, "${settings.iconSizeDp.toInt()} dp", 44f..68f) {
                                onUpdateSettings(settings.copy(iconSizeDp = it))
                            }
                            ToggleSetting("Hide Icon Names", settings.hideIconNames) {
                                onUpdateSettings(settings.copy(hideIconNames = it))
                            }
                            ToggleSetting("Lock Home Layout", settings.lockLayout) {
                                onUpdateSettings(settings.copy(lockLayout = it))
                            }
                        }
                        SectionCard("Lock Screen Notifications") {
                            ScrollChipRow(
                                options = NotificationLayout.entries.map { it.label },
                                selectedIndex = settings.notificationLayout.ordinal,
                                onSelect = { onUpdateSettings(settings.copy(notificationLayout = NotificationLayout.entries[it])) }
                            )
                        }
                    }
                    else -> {
                        SectionCard("Security & AI Game Mode") {
                            ActionRow(
                                icon = Icons.Rounded.SportsEsports,
                                title = "Open AI Game Space",
                                subtitle = "Zero-root RAM boost, profiles & game launcher"
                            ) { onOpenGameSpace() }
                            Spacer(modifier = Modifier.height(10.dp))
                            ActionRow(
                                icon = Icons.Rounded.Lock,
                                title = if (settings.appLockEnabled) "Vault PIN Lock Active (Tap to Change)" else "Set Up Hidden Vault PIN",
                                subtitle = "Salted PBKDF2-SHA256 encrypted — zero hardcoded PIN"
                            ) { onOpenPinSetup() }
                            if (settings.appLockEnabled) {
                                Spacer(modifier = Modifier.height(6.dp))
                                ToggleSetting("Require PIN for Vault Tab", settings.appLockEnabled) { enabled ->
                                    if (!enabled) onUpdateSettings(settings.copy(appLockEnabled = false))
                                }
                            }
                        }
                        SectionCard("Default Launcher Setup") {
                            ActionRow(Icons.Rounded.Home, "Set FlowOS 17 as Default Home", "Replace stock launcher cleanly", onSetDefaultLauncher)
                            Spacer(modifier = Modifier.height(10.dp))
                            ActionRow(Icons.Rounded.NotificationsActive, "Enable Live Alerts & Badges", "Grant Notification Access for Fluid Cloud", onOpenNotificationAccess)
                        }
                        SectionCard("About FlowOS 17.1") {
                            Text("FlowOS 17 Launcher v17.1.0", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text(
                                "Built for Android 10+ (API 29–34+) including <=2GB RAM entry-level phones using pre-baked ~9KB StackBlur glass, RGB_565 adaptive icons, lifecycle-paused effects, salted PBKDF2 Vault lock, safe inline calculator, and zero-root AI Game Space.",
                                color = Color.White.copy(alpha = 0.72f),
                                fontSize = 11.5.sp
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            Box(
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                FloatingIslandNavBar(
                    items = listOf("Themes", "Engine", "Layout", "System"),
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
            .luminousGlass(shape = LuminousShapes.CardMedium, alphaOverride = 0.48f)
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
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = Color.White.copy(alpha = 0.88f), fontSize = 12.5.sp, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFF28D5A8))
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
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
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
private fun ScrollChipRow(options: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEachIndexed { idx, label ->
            val active = idx == selectedIndex
            Box(
                modifier = Modifier
                    .flexiblePress(pressedScale = 0.92f)
                    .clip(LuminousShapes.Pill)
                    .background(if (active) Color(0xFF28D5A8).copy(alpha = 0.30f) else Color.White.copy(alpha = 0.12f))
                    .clickable { onSelect(idx) }
                    .padding(vertical = 8.dp, horizontal = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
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
