package com.flowos17.launcher.ui.shelf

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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsSubway
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.automirrored.rounded.Notes
import androidx.compose.material.icons.rounded.Speed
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flowos17.launcher.engine.LuminousShapes
import com.flowos17.launcher.engine.flexiblePress
import com.flowos17.launcher.engine.luminousGlass
import com.flowos17.launcher.engine.touchFollowingLight
import com.flowos17.launcher.model.AppInfo
import com.flowos17.launcher.model.DeviceMetrics
import com.flowos17.launcher.model.LauncherSettings
import com.flowos17.launcher.ui.components.AppIconTile

/**
 * ColorOS 17 Minus-One Screen (Smart Shelf):
 * Floating frosted cards with contour glow, AI Highlights, AI Mind Suggest,
 * Laminar Flow Live Device Optimizer (RAM / FPS / Cache), and Quick Notes.
 */
@Composable
fun SmartShelfScreen(
    apps: List<AppInfo>,
    settings: LauncherSettings,
    metrics: DeviceMetrics,
    liveFps: Float,
    cachePercent: Int,
    onOptimizeMemory: () -> Unit,
    onLaunchApp: (AppInfo) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var optimizedToast by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.54f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 52.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Flow Shelf", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text("AI Highlights & Laminar Optimizer", color = Color.White.copy(alpha = 0.65f), fontSize = 11.5.sp)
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

            // Laminar Flow Engine Live Health Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .luminousGlass(
                        shape = LuminousShapes.CardLarge,
                        alphaOverride = 0.46f,
                        accentGlow = Color(0xFF28D5A8),
                        strongRim = true
                    )
                    .touchFollowingLight(glowColor = Color(0xFF28D5A8))
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Speed, null, tint = Color(0xFF4CFFD0), modifier = Modifier.size(20.dp))
                        Text("Laminar Flow Engine", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = metrics.resolvedTier.displayName,
                        color = Color(0xFF4CFFD0),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    MetricPill("Live FPS", "${liveFps.toInt()} Hz", Color(0xFF4CFFD0))
                    MetricPill("Free RAM", "${metrics.availableRamMb} MB", Color(0xFF4C9AFF))
                    MetricPill("Icon Cache", "$cachePercent%", Color(0xFFA77BFF))
                }
                Spacer(modifier = Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .flexiblePress(pressedScale = 0.95f)
                        .clip(LuminousShapes.Pill)
                        .background(Color(0xFF28D5A8).copy(alpha = 0.25f))
                        .clickable {
                            onOptimizeMemory()
                            optimizedToast = true
                        }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Memory, null, tint = Color(0xFF4CFFD0), modifier = Modifier.size(16.dp))
                        Text(
                            text = if (optimizedToast) "Optimized • Memory trimmed cleanly" else "Optimize Launcher Memory",
                            color = Color(0xFF4CFFD0),
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // AI Mind Suggest Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .luminousGlass(
                        shape = LuminousShapes.CardMedium,
                        alphaOverride = 0.44f,
                        accentGlow = Color(0xFF4C9AFF),
                        strongRim = true
                    )
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.DirectionsSubway, null, tint = Color(0xFF4C9AFF), modifier = Modifier.size(18.dp))
                    Text("AI Mind Suggest • Live Travel", color = Color(0xFF7BB7FF), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text("12952 Mumbai Rajdhani • On Time", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text("Coach B4 • Seat 27 • Platform 4 • Departs in 28 min", color = Color.White.copy(alpha = 0.72f), fontSize = 12.sp)
            }

            // AI Daily Highlights
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .luminousGlass(
                        shape = LuminousShapes.CardMedium,
                        alphaOverride = 0.42f,
                        accentGlow = Color(0xFF8C6BFF)
                    )
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.AutoAwesome, null, tint = Color(0xFFC0A6FF), modifier = Modifier.size(18.dp))
                    Text("AI Daily Highlights", color = Color(0xFFC0A6FF), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text("• Clear sky 24°C today, sunset 17:48", color = Color.White.copy(alpha = 0.88f), fontSize = 12.5.sp)
                Text("• ${metrics.cpuCores}-core CPU running at ${metrics.refreshRateHz.toInt()}Hz display sync", color = Color.White.copy(alpha = 0.78f), fontSize = 12.5.sp)
                Text("• Pinch out on Home Screen to ripple-clear badges", color = Color.White.copy(alpha = 0.78f), fontSize = 12.5.sp)
            }

            // Suggested Frequent Apps
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .luminousGlass(shape = LuminousShapes.CardMedium, alphaOverride = 0.40f)
                    .padding(16.dp)
            ) {
                Text("Suggested Apps", color = Color.White, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    apps.take(4).forEach { app ->
                        AppIconTile(
                            app = app,
                            iconSizeDp = 50.dp,
                            shapeStyle = settings.iconShape,
                            showLabel = true,
                            onClick = { onLaunchApp(app) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Quick Notes card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .luminousGlass(shape = LuminousShapes.CardMedium, alphaOverride = 0.40f, accentGlow = Color(0xFFFFC95C))
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(androidx.compose.material.icons.Icons.AutoMirrored.Rounded.Notes, null, tint = Color(0xFFFFC95C), modifier = Modifier.size(18.dp))
                    Text("Quick Note", color = Color(0xFFFFC95C), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text("Double-tap Home Screen to enter Flux Lock Screen / AOD. Long-press Home for Themes & Grid.", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun MetricPill(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = color, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
        Text(label, color = Color.White.copy(alpha = 0.65f), fontSize = 10.5.sp)
    }
}
