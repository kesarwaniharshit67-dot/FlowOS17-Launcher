package com.flowos17.launcher.ui.gamemode

import android.provider.Settings
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flowos17.launcher.engine.LuminousShapes
import com.flowos17.launcher.engine.flexiblePress
import com.flowos17.launcher.engine.flexibleSpring
import com.flowos17.launcher.engine.luminousGlass
import com.flowos17.launcher.engine.touchFollowingLight
import com.flowos17.launcher.model.AppInfo
import com.flowos17.launcher.model.DeviceMetrics
import com.flowos17.launcher.model.GameModeProfile
import com.flowos17.launcher.model.LauncherSettings
import com.flowos17.launcher.ui.components.AppIconTile
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * FlowOS AI Game Mode Hub (Honest, Zero-Root, Ultra-Low-RAM Safe):
 * - Auto-detects installed games via CATEGORY_GAME + heuristics + user-pinned apps
 * - Real ActivityManager RAM-Ready Score ring + JVM heap readout
 * - 3 Profiles: Ultra Boost, Balanced, Eco Cool
 * - One-Tap Boost & Launch: trims FlowOS LRU & baked blur cache before launching the game
 *   so Android gives maximum free RAM to the game (no fake root/overclock claims)
 */
@Composable
fun GameSpaceOverlay(
    allApps: List<AppInfo>,
    settings: LauncherSettings,
    metrics: DeviceMetrics,
    liveFps: Float,
    cacheKb: Int,
    onSelectProfile: (GameModeProfile) -> Unit,
    onTogglePinGame: (String) -> Unit,
    onBoostAndLaunch: (AppInfo) -> Unit,
    onBoostNow: () -> Unit,
    onOpenSystemSetting: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val games = remember(allApps) { allApps.filter { it.isGame } }
    val nonGames = remember(allApps) { allApps.filter { !it.isGame && !it.isHidden }.take(18) }

    var showAddPicker by remember { mutableStateOf(false) }
    var isBoosting by remember { mutableStateOf(false) }
    var boostedMsg by remember { mutableStateOf<String?>(null) }

    val animScore by animateFloatAsState(
        targetValue = metrics.ramReadyScore / 100f,
        animationSpec = flexibleSpring(settings.animationSpeed, bouncy = false),
        label = "ramScore"
    )

    val neonPrimary = Color(0xFF8B5CF6)
    val neonRose = Color(0xFFF43F5E)
    val neonMint = Color(0xFF28D5A8)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xE80A081A), Color(0xEE0F0E26), Color(0xF2070914))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 48.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(LuminousShapes.CardCompact)
                            .background(Brush.linearGradient(listOf(neonPrimary, neonRose))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.SportsEsports, null, tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                    Column {
                        Text("AI Game Space", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
                        Text("Zero-Root RAM Optimizer • ${games.size} games", color = Color(0xFFC4B5FD), fontSize = 11.sp)
                    }
                }
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .flexiblePress(pressedScale = 0.90f)
                        .luminousGlass(shape = CircleShape, alphaOverride = 0.42f, accentGlow = neonPrimary)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Close, "Close", tint = Color.White, modifier = Modifier.size(19.dp))
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Real RAM-Ready AI Advisor Card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .luminousGlass(
                        shape = LuminousShapes.CardLarge,
                        tint = Color(0xFF1A1636),
                        alphaOverride = 0.72f,
                        accentGlow = neonPrimary,
                        strongRim = true
                    )
                    .touchFollowingLight(glowColor = neonPrimary)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Live RAM Score Ring
                Box(modifier = Modifier.size(78.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawArc(
                            color = Color.White.copy(alpha = 0.14f),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawArc(
                            brush = Brush.sweepGradient(listOf(neonMint, neonPrimary, neonRose, neonMint)),
                            startAngle = -90f,
                            sweepAngle = 360f * animScore,
                            useCenter = false,
                            style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${metrics.ramReadyScore}%", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                        Text("READY", color = neonMint, fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = if (metrics.availableRamMb < 700) "AI Advice: Trim before launching" else "AI Advice: Smooth frame headroom",
                        color = Color.White,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Free RAM: ${metrics.availableRamMb}/${metrics.totalRamMb} MB\nLauncher Heap: ${metrics.appHeapUsedMb} MB • Cache: ${cacheKb} KB",
                        color = Color.White.copy(alpha = 0.74f),
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                    Text(
                        text = "Boosts run: ${settings.gameBoostCount} • Sync: ${liveFps.toInt()} Hz",
                        color = Color(0xFFC4B5FD),
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Game Mode Profile Selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GameModeProfile.entries.forEach { profile ->
                    val active = settings.gameModeProfile == profile
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .flexiblePress(pressedScale = 0.94f)
                            .luminousGlass(
                                shape = LuminousShapes.CardCompact,
                                tint = if (active) neonPrimary else Color(0xFF141328),
                                alphaOverride = if (active) 0.45f else 0.52f,
                                accentGlow = if (active) neonRose else Color.White,
                                strongRim = active
                            )
                            .clickable { onSelectProfile(profile) }
                            .padding(vertical = 10.dp, horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(profile.label, color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Quick Gaming Tools + One-Tap Boost
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ToolMiniButton(
                    icon = Icons.Rounded.Memory,
                    label = if (isBoosting) "Trimming..." else "Boost RAM",
                    accent = neonMint,
                    modifier = Modifier.weight(1.3f)
                ) {
                    if (!isBoosting) {
                        isBoosting = true
                        onBoostNow()
                        scope.launch {
                            delay(550)
                            isBoosting = false
                            boostedMsg = "Launcher cache & baked glass trimmed!"
                            delay(2400)
                            boostedMsg = null
                        }
                    }
                }
                ToolMiniButton(Icons.Rounded.DoNotDisturbOn, "DND", neonRose, Modifier.weight(0.9f)) {
                    onOpenSystemSetting(Settings.ACTION_ZEN_MODE_PRIORITY_SETTINGS)
                }
                ToolMiniButton(Icons.Rounded.ScreenRotation, "Display", Color(0xFF4C9AFF), Modifier.weight(0.9f)) {
                    onOpenSystemSetting(Settings.ACTION_DISPLAY_SETTINGS)
                }
                ToolMiniButton(Icons.Rounded.Add, if (showAddPicker) "Done" else "Pin", Color(0xFFFFC95C), Modifier.weight(0.8f)) {
                    showAddPicker = !showAddPicker
                }
            }

            if (boostedMsg != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(LuminousShapes.Pill)
                        .background(neonMint.copy(alpha = 0.22f))
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.CheckCircle, null, tint = neonMint, modifier = Modifier.size(15.dp))
                    Text(boostedMsg!!, color = neonMint, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Games List OR Pin Picker
            Text(
                text = if (showAddPicker) "Tap any app to Pin / Unpin in Game Space" else "Installed Games (${games.size})",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                val list = if (showAddPicker) nonGames else games
                if (list.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .luminousGlass(shape = LuminousShapes.CardMedium, alphaOverride = 0.45f)
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Rounded.Tune, null, tint = Color(0xFFC4B5FD), modifier = Modifier.size(32.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("No games auto-detected yet", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("Tap 'Pin' above to add any game or heavy app.", color = Color.White.copy(alpha = 0.68f), fontSize = 11.5.sp)
                        }
                    }
                } else {
                    items(list, key = { it.packageName }) { app ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .flexiblePress(pressedScale = 0.96f)
                                .luminousGlass(
                                    shape = LuminousShapes.CardMedium,
                                    tint = Color(0xFF17152E),
                                    alphaOverride = 0.66f,
                                    accentGlow = app.accentColor,
                                    strongRim = app.isGame
                                )
                                .clickable {
                                    if (showAddPicker) onTogglePinGame(app.packageName)
                                    else onBoostAndLaunch(app)
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                AppIconTile(app = app, iconSizeDp = 46.dp, showLabel = false, onClick = {
                                    if (showAddPicker) onTogglePinGame(app.packageName)
                                    else onBoostAndLaunch(app)
                                })
                                Column {
                                    Text(app.label, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        text = if (showAddPicker) "Tap to add to Game Space" else "${settings.gameModeProfile.label} • Ready to boost",
                                        color = Color.White.copy(alpha = 0.66f),
                                        fontSize = 11.sp
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .clip(LuminousShapes.Pill)
                                    .background(if (showAddPicker) neonPrimary.copy(alpha = 0.28f) else neonRose.copy(alpha = 0.30f))
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(
                                        imageVector = if (showAddPicker) Icons.Rounded.Add else Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (showAddPicker) "Pin" else "Boost",
                                        color = Color.White,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Icon(Icons.Rounded.Bolt, null, tint = Color.White.copy(alpha = 0.45f), modifier = Modifier.size(12.dp))
                Text(
                    text = "Safe zero-root mode: trims launcher memory & pauses effects; Android manages kernel CPU.",
                    color = Color.White.copy(alpha = 0.50f),
                    fontSize = 9.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ToolMiniButton(
    icon: ImageVector,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .height(44.dp)
            .flexiblePress(pressedScale = 0.92f)
            .luminousGlass(shape = LuminousShapes.Pill, alphaOverride = 0.46f, accentGlow = accent)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(label, color = Color.White, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}
