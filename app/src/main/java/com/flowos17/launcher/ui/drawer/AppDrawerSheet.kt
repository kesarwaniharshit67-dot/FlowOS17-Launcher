package com.flowos17.launcher.ui.drawer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flowos17.launcher.engine.LuminousShapes
import com.flowos17.launcher.engine.flexiblePress
import com.flowos17.launcher.engine.luminousGlass
import com.flowos17.launcher.model.AppCategory
import com.flowos17.launcher.model.AppInfo
import com.flowos17.launcher.model.LauncherSettings
import com.flowos17.launcher.ui.components.AppIconTile
import com.flowos17.launcher.ui.components.FloatingIslandNavBar

/**
 * ColorOS 17 App Drawer:
 * - Bottom-aligned search bar for one-hand reachability
 * - Instant Alphabet Jump rail on the right edge
 * - Categories Pane with auto-grouped 2x2 smart folder cards
 * - Hidden Vault tab + Global Floating Island Navigation Bar
 */
@Composable
fun AppDrawerSheet(
    apps: List<AppInfo>,
    settings: LauncherSettings,
    vaultUnlocked: Boolean = false,
    onRequestVaultUnlock: () -> Unit = {},
    onLaunchApp: (AppInfo) -> Unit,
    onToggleHideApp: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var query by remember { mutableStateOf("") }
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = All, 1 = Categories, 2 = Vault
    var activeLetter by remember { mutableStateOf<Char?>(null) }

    val visibleApps = remember(apps, selectedTab, query, activeLetter) {
        val base = when (selectedTab) {
            2 -> apps.filter { it.isHidden }
            else -> apps.filter { !it.isHidden }
        }
        val filtered = if (query.isNotBlank()) {
            base.filter { it.label.contains(query, ignoreCase = true) }
        } else {
            base
        }
        if (activeLetter != null && selectedTab == 0 && query.isBlank()) {
            filtered.filter { it.label.uppercase().startsWith(activeLetter!!) }
        } else {
            filtered
        }
    }

    val availableLetters = remember(apps) {
        apps.filter { !it.isHidden }
            .mapNotNull { it.label.firstOrNull()?.uppercaseChar() }
            .filter { it in 'A'..'Z' }
            .distinct()
            .sorted()
    }

    val categorized = remember(apps) {
        apps.filter { !it.isHidden }.groupBy { it.category }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.56f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 52.dp, bottom = 16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = when (selectedTab) {
                            1 -> "Categories"
                            2 -> "Hidden Vault"
                            else -> if (activeLetter != null) "Apps • $activeLetter" else "All Apps"
                        },
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${visibleApps.size} apps • Laminar cached",
                        color = Color.White.copy(alpha = 0.65f),
                        fontSize = 11.5.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .flexiblePress(pressedScale = 0.90f)
                        .luminousGlass(shape = CircleShape, alphaOverride = 0.36f)
                        .clickable {
                            if (activeLetter != null) activeLetter = null else onDismiss()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Main content area
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (selectedTab) {
                    1 -> CategoriesGridPane(
                        categorized = categorized,
                        settings = settings,
                        onLaunchApp = onLaunchApp
                    )
                    else -> {
                        if (selectedTab == 2 && visibleApps.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Rounded.VisibilityOff,
                                        contentDescription = null,
                                        tint = Color(0xFF4CFFD0),
                                        modifier = Modifier.size(40.dp)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "Hidden Vault is empty",
                                        color = Color.White,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "Manage private apps from Settings",
                                        color = Color.White.copy(alpha = 0.62f),
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        } else {
                            Row(modifier = Modifier.fillMaxSize()) {
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(settings.gridColumns),
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    contentPadding = PaddingValues(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 16.dp),
                                    verticalArrangement = Arrangement.spacedBy(18.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(visibleApps, key = { "${it.packageName}/${it.activityName}" }) { app ->
                                        AppIconTile(
                                            app = app,
                                            iconSizeDp = settings.iconSizeDp.dp,
                                            shapeStyle = settings.iconShape,
                                            showLabel = !settings.hideIconNames,
                                            onClick = { onLaunchApp(app) },
                                            onLongClick = { onToggleHideApp(app.packageName) }
                                        )
                                    }
                                }

                                // Instant Alphabet Jump Rail (ColorOS 16/17 signature)
                                if (selectedTab == 0 && query.isBlank()) {
                                    Column(
                                        modifier = Modifier
                                            .padding(end = 6.dp, top = 4.dp, bottom = 4.dp)
                                            .luminousGlass(
                                                shape = LuminousShapes.Pill,
                                                alphaOverride = 0.30f,
                                                elevation = 2.dp
                                            )
                                            .padding(horizontal = 4.dp, vertical = 8.dp),
                                        verticalArrangement = Arrangement.SpaceEvenly,
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = "All",
                                            color = if (activeLetter == null) Color(0xFF4CFFD0) else Color.White.copy(alpha = 0.62f),
                                            fontSize = 8.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier
                                                .clickable {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    activeLetter = null
                                                }
                                                .padding(vertical = 2.dp, horizontal = 2.dp)
                                        )
                                        availableLetters.forEach { ch ->
                                            val isSelected = activeLetter == ch
                                            Text(
                                                text = ch.toString(),
                                                color = if (isSelected) Color(0xFF4CFFD0) else Color.White.copy(alpha = 0.7f),
                                                fontSize = 10.sp,
                                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (isSelected) Color(0xFF28D5A8).copy(alpha = 0.25f)
                                                        else Color.Transparent
                                                    )
                                                    .clickable {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        activeLetter = if (isSelected) null else ch
                                                    }
                                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Safe inline calculator result (e.g. "25*4" -> "= 100", zero eval!)
            val mathResult = remember(query) { com.flowos17.launcher.engine.SafeCalc.evaluateIfMath(query) }
            if (mathResult != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp)
                        .luminousGlass(
                            shape = LuminousShapes.CardCompact,
                            alphaOverride = 0.62f,
                            strongRim = true
                        )
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(query.trim(), color = Color.White.copy(alpha = 0.72f), fontSize = 13.sp)
                    Text("= $mathResult", color = Color(0xFF4CFFD0), fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                }
            }

            // Bottom Floating Island Nav Pill
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                FloatingIslandNavBar(
                    items = listOf("All Apps", "Categories", "Vault"),
                    selectedIndex = selectedTab,
                    onSelect = {
                        if (it == 2 && settings.appLockEnabled && !vaultUnlocked) {
                            onRequestVaultUnlock()
                        } else {
                            selectedTab = it
                        }
                        activeLetter = null
                    }
                )
            }

            // Bottom-aligned Search Bar (one-hand reachability!)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .luminousGlass(
                        shape = LuminousShapes.Pill,
                        alphaOverride = 0.50f,
                        strongRim = true
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = Color(0xFF4CFFD0),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text(
                            text = "Search apps or calculate (e.g. 25*4)...",
                            color = Color.White.copy(alpha = 0.55f),
                            fontSize = 13.5.sp
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = {
                            query = it
                            activeLetter = null
                        },
                        singleLine = true,
                        textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
                        cursorBrush = SolidColor(Color(0xFF4CFFD0)),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (query.isNotEmpty()) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Clear",
                        tint = Color.White.copy(alpha = 0.72f),
                        modifier = Modifier
                            .size(18.dp)
                            .clickable { query = "" }
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Vault",
                        tint = Color.White.copy(alpha = 0.62f),
                        modifier = Modifier
                            .size(16.dp)
                            .clickable {
                                if (settings.appLockEnabled && !vaultUnlocked) onRequestVaultUnlock()
                                else selectedTab = 2
                            }
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoriesGridPane(
    categorized: Map<AppCategory, List<AppInfo>>,
    settings: LauncherSettings,
    onLaunchApp: (AppInfo) -> Unit
) {
    val entries = categorized.entries.filter { it.value.isNotEmpty() }.toList()
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(entries, key = { it.key.name }) { (category, list) ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .luminousGlass(
                        shape = LuminousShapes.CardMedium,
                        alphaOverride = 0.42f,
                        accentGlow = list.first().accentColor,
                        strongRim = true
                    )
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = category.label,
                    color = Color.White,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    list.getOrNull(0)?.let {
                        AppIconTile(it, 46.dp, settings.iconShape, false, { onLaunchApp(it) })
                    }
                    list.getOrNull(1)?.let {
                        AppIconTile(it, 46.dp, settings.iconShape, false, { onLaunchApp(it) })
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    list.getOrNull(2)?.let {
                        AppIconTile(it, 46.dp, settings.iconShape, false, { onLaunchApp(it) })
                    }
                    list.getOrNull(3)?.let {
                        AppIconTile(it, 46.dp, settings.iconShape, false, { onLaunchApp(it) })
                    }
                }
            }
        }
    }
}
