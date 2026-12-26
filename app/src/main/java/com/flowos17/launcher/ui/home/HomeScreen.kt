package com.flowos17.launcher.ui.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DirectionsSubway
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Wallpaper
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
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.flowos17.launcher.model.AppInfo
import com.flowos17.launcher.model.FolderSize
import com.flowos17.launcher.model.HomeFolder
import com.flowos17.launcher.model.LauncherSettings
import com.flowos17.launcher.ui.components.AppIconTile
import com.flowos17.launcher.ui.components.LivingClockWidget
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FluxHomeScreen(
    apps: List<AppInfo>,
    dockApps: List<AppInfo>,
    folders: List<HomeFolder>,
    settings: LauncherSettings,
    timeText: String,
    dateText: String,
    onLaunchApp: (AppInfo) -> Unit,
    onAppLongClick: (AppInfo) -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenShelf: () -> Unit,
    onOpenControlCenter: () -> Unit,
    onOpenGameSpace: () -> Unit,
    onOpenLockScreen: () -> Unit,
    onOpenSettings: () -> Unit,
    onUpdateSettings: (LauncherSettings) -> Unit,
    onClearBadgesRipple: () -> Unit,
    onToggleFolderSize: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val rippleProgress = remember { Animatable(0f) }
    var showRipple by remember { mutableStateOf(false) }
    var showEditorBar by remember { mutableStateOf(false) }
    var showWidgetPicker by remember { mutableStateOf(false) }

    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 2 })

    // Trigger badge-clear luminous wave on 2-finger pinch-out
    val triggerRipple = {
        showRipple = true
        onClearBadgesRipple()
        scope.launch {
            rippleProgress.snapTo(0f)
            rippleProgress.animateTo(1f, tween(680))
            showRipple = false
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTransformGestures { _, _, zoom, _ ->
                    if (zoom > 1.18f && !showRipple) {
                        triggerRipple()
                    }
                }
            }
            .pointerInput(Unit) {
                var totalDragY = 0f
                detectVerticalDragGestures(
                    onDragStart = { totalDragY = 0f },
                    onDragEnd = {
                        when {
                            totalDragY < -95f -> onOpenDrawer()
                            totalDragY > 95f -> onOpenControlCenter()
                        }
                    }
                ) { _, dragAmount ->
                    totalDragY += dragAmount
                }
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onLongPress = { showEditorBar = !showEditorBar },
                    onDoubleTap = { onOpenLockScreen() }
                )
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 8.dp, bottom = 18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Paged Home Screen
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                if (page == 0) {
                    HomePagePrimary(
                        apps = apps.take(settings.gridColumns * 2),
                        folders = folders,
                        settings = settings,
                        timeText = timeText,
                        dateText = dateText,
                        onLaunchApp = onLaunchApp,
                        onAppLongClick = onAppLongClick,
                        onOpenShelf = onOpenShelf,
                        onOpenSettings = onOpenSettings,
                        onToggleFolderSize = onToggleFolderSize,
                        onTapClock = onOpenLockScreen
                    )
                } else {
                    HomePageSecondary(
                        apps = apps.drop(settings.gridColumns * 2).take(settings.gridColumns * 4),
                        settings = settings,
                        onLaunchApp = onLaunchApp,
                        onAppLongClick = onAppLongClick,
                        onOpenSettings = onOpenSettings
                    )
                }
            }

            // Flux Widget Picker Sheet
            if (showWidgetPicker) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp)
                        .luminousGlass(
                            shape = LuminousShapes.CardMedium,
                            tint = Color(0xFF101828),
                            alphaOverride = 0.84f,
                            accentGlow = Color(0xFF4CFFD0),
                            strongRim = true
                        )
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Flux Widgets", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "Done",
                            color = Color(0xFF4CFFD0),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable { showWidgetPicker = false }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        WidgetTogglePill("Clock", settings.showClockWidget, Modifier.weight(1f)) {
                            onUpdateSettings(settings.copy(showClockWidget = !settings.showClockWidget))
                        }
                        WidgetTogglePill("Mind AI", settings.showMindSuggestWidget, Modifier.weight(1f)) {
                            onUpdateSettings(settings.copy(showMindSuggestWidget = !settings.showMindSuggestWidget))
                        }
                        WidgetTogglePill("Weather", settings.showWeatherWidget, Modifier.weight(1f)) {
                            onUpdateSettings(settings.copy(showWeatherWidget = !settings.showWeatherWidget))
                        }
                        WidgetTogglePill("Engine", settings.showEngineWidget, Modifier.weight(1f)) {
                            onUpdateSettings(settings.copy(showEngineWidget = !settings.showEngineWidget))
                        }
                    }
                }
            }

            // Home Editor Quick Bar (long-press home screen)
            if (showEditorBar) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                        .luminousGlass(
                            shape = LuminousShapes.Pill,
                            alphaOverride = 0.56f,
                            accentGlow = Color(0xFF28D5A8),
                            strongRim = true
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    EditorChip(Icons.Rounded.Wallpaper, "Themes") { showEditorBar = false; onOpenSettings() }
                    EditorChip(Icons.Rounded.GridView, "Widgets") { showWidgetPicker = !showWidgetPicker }
                    EditorChip(Icons.Rounded.SportsEsports, "Games") { showEditorBar = false; onOpenGameSpace() }
                    EditorChip(Icons.Rounded.Lock, "Lock") { showEditorBar = false; onOpenLockScreen() }
                }
            }

            // Bottom Search + Page Indicator Pill (ColorOS 17 Floating Pill)
            Row(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 12.dp)
                    .flexiblePress(pressedScale = 0.92f)
                    .luminousGlass(
                        shape = LuminousShapes.Pill,
                        alphaOverride = 0.36f,
                        accentGlow = Color(0xFF7BE8D0),
                        elevation = 4.dp
                    )
                    .clickable(onClick = onOpenDrawer)
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search",
                    tint = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = "Search",
                    color = Color.White.copy(alpha = 0.88f),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium
                )
                // Page dots
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    repeat(2) { i ->
                        val active = pagerState.currentPage == i
                        Box(
                            modifier = Modifier
                                .size(width = if (active) 12.dp else 5.dp, height = 5.dp)
                                .clip(CircleShape)
                                .background(if (active) Color(0xFF4CFFD0) else Color.White.copy(alpha = 0.42f))
                        )
                    }
                }
            }

            // Frosted Glass Floating Dock
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .luminousGlass(
                        shape = RoundedCornerShape(30.dp),
                        alphaOverride = 0.34f,
                        accentGlow = Color(0xFF7BE8D0),
                        elevation = 14.dp,
                        strongRim = true
                    )
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                dockApps.take(4).forEach { app ->
                    AppIconTile(
                        app = app,
                        iconSizeDp = (settings.iconSizeDp - 2f).dp,
                        shapeStyle = settings.iconShape,
                        showLabel = false,
                        onClick = { onLaunchApp(app) }
                    )
                }
            }
        }

        // Badge-clear Luminous Ripple Wave overlay
        if (showRipple) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val r = size.maxDimension * 0.85f * rippleProgress.value
                val alpha = (1f - rippleProgress.value).coerceIn(0f, 1f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0xFF2CE5D0).copy(alpha = alpha * 0.38f),
                            Color.Transparent
                        ),
                        radius = r.coerceAtLeast(1f)
                    ),
                    radius = r,
                    style = Stroke(width = 28f * alpha)
                )
            }
        }
    }
}

@Composable
private fun HomePagePrimary(
    apps: List<AppInfo>,
    folders: List<HomeFolder>,
    settings: LauncherSettings,
    timeText: String,
    dateText: String,
    onLaunchApp: (AppInfo) -> Unit,
    onAppLongClick: (AppInfo) -> Unit,
    onOpenShelf: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleFolderSize: (String) -> Unit,
    onTapClock: () -> Unit
) {
    val cfg = LocalLuminousConfig.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top Flux Living Clock Widget (toggleable via Flux Widget Picker)
        if (settings.showClockWidget) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .flexiblePress(pressedScale = 0.96f)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onTapClock
                        )
                ) {
                    LivingClockWidget(
                        timeText = timeText,
                        dateText = dateText,
                        style = settings.clockStyle,
                        scale = 0.82f * settings.clockScale,
                        accentColor = Color(0xFF4CFFD0)
                    )
                }
            }
        }

        // Smart Cards Row: AI Mind Suggest + Weather Shelf
        if (settings.showMindSuggestWidget || settings.showWeatherWidget) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (settings.showMindSuggestWidget) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .flexiblePress(pressedScale = 0.95f)
                            .luminousGlass(
                                shape = LuminousShapes.CardMedium,
                                alphaOverride = if (cfg.darkMode) 0.42f else 0.62f,
                                accentGlow = Color(0xFF28D5A8),
                                strongRim = true
                            )
                            .touchFollowingLight(glowColor = Color(0xFF28D5A8))
                            .clickable(onClick = onOpenShelf)
                            .padding(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DirectionsSubway,
                                contentDescription = null,
                                tint = Color(0xFF4CFFD0),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "AI MIND SUGGEST",
                                color = Color(0xFF4CFFD0),
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "12952 Rajdhani",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        Text(
                            text = "On time • Plat 4 • 28m left",
                            color = Color.White.copy(alpha = 0.72f),
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (settings.showWeatherWidget) {
                    Column(
                        modifier = Modifier
                            .weight(if (settings.showMindSuggestWidget) 0.75f else 1f)
                            .flexiblePress(pressedScale = 0.95f)
                            .luminousGlass(
                                shape = LuminousShapes.CardMedium,
                                alphaOverride = if (cfg.darkMode) 0.42f else 0.62f,
                                accentGlow = Color(0xFF8C6BFF)
                            )
                            .touchFollowingLight(glowColor = Color(0xFF8C6BFF))
                            .clickable(onClick = onOpenShelf)
                            .padding(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = Color(0xFFC0A6FF),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "SHELF",
                                color = Color(0xFFC0A6FF),
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "24° Clear",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Swipe for cards",
                            color = Color.White.copy(alpha = 0.72f),
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        // Optional Laminar Engine Mini Widget
        if (settings.showEngineWidget) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .flexiblePress(pressedScale = 0.96f)
                    .luminousGlass(
                        shape = LuminousShapes.Pill,
                        alphaOverride = 0.42f,
                        accentGlow = Color(0xFF4CFFD0)
                    )
                    .clickable(onClick = onOpenSettings)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Laminar Flow • ${settings.performanceTier.displayName}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Text("Tune", color = Color(0xFF4CFFD0), fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Smart Large Folder (2x2 one-tap launch!) + Neighboring App Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            val primaryFolder = folders.firstOrNull()
            if (primaryFolder != null) {
                LargeSmartFolder(
                    folder = primaryFolder,
                    allApps = apps,
                    settings = settings,
                    onLaunchApp = onLaunchApp,
                    onAppLongClick = onAppLongClick,
                    onToggleSize = { onToggleFolderSize(primaryFolder.id) },
                    modifier = Modifier.weight(1f)
                )
            }

            // Right 2x2 grid next to Large Folder
            val rightApps = apps.take(4)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    rightApps.getOrNull(0)?.let {
                        AppIconTile(it, settings.iconSizeDp.dp, settings.iconShape, !settings.hideIconNames, { onLaunchApp(it) }, { onAppLongClick(it) }, modifier = Modifier.weight(1f))
                    }
                    rightApps.getOrNull(1)?.let {
                        AppIconTile(it, settings.iconSizeDp.dp, settings.iconShape, !settings.hideIconNames, { onLaunchApp(it) }, { onAppLongClick(it) }, modifier = Modifier.weight(1f))
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    rightApps.getOrNull(2)?.let {
                        AppIconTile(it, settings.iconSizeDp.dp, settings.iconShape, !settings.hideIconNames, { onLaunchApp(it) }, { onAppLongClick(it) }, modifier = Modifier.weight(1f))
                    }
                    rightApps.getOrNull(3)?.let {
                        AppIconTile(it, settings.iconSizeDp.dp, settings.iconShape, !settings.hideIconNames, { onLaunchApp(it) }, { onAppLongClick(it) }, modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // Bottom app row (respects 4 or 5 columns)
        val rowApps = apps.drop(4).take(settings.gridColumns)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            rowApps.forEach { app ->
                AppIconTile(
                    app = app,
                    iconSizeDp = settings.iconSizeDp.dp,
                    shapeStyle = settings.iconShape,
                    showLabel = !settings.hideIconNames,
                    onClick = { onLaunchApp(app) },
                    onLongClick = { onAppLongClick(app) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun HomePageSecondary(
    apps: List<AppInfo>,
    settings: LauncherSettings,
    onLaunchApp: (AppInfo) -> Unit,
    onAppLongClick: (AppInfo) -> Unit,
    onOpenSettings: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Laminar Flow Quick Optimization Banner
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .flexiblePress(pressedScale = 0.96f)
                .luminousGlass(
                    shape = LuminousShapes.CardMedium,
                    alphaOverride = 0.44f,
                    accentGlow = Color(0xFF4CFFD0),
                    strongRim = true
                )
                .clickable(onClick = onOpenSettings)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Laminar Flow Engine Active",
                    color = Color.White,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Adaptive GPU blur, contour glow & spring physics",
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 11.5.sp
                )
            }
            Box(
                modifier = Modifier
                    .clip(LuminousShapes.Pill)
                    .background(Color(0xFF28D5A8).copy(alpha = 0.25f))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text("Tune", color = Color(0xFF4CFFD0), fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Dynamic rows respecting user grid column setting
        val chunks = apps.chunked(settings.gridColumns)
        chunks.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                row.forEach { app ->
                    AppIconTile(
                        app = app,
                        iconSizeDp = settings.iconSizeDp.dp,
                        shapeStyle = settings.iconShape,
                        showLabel = !settings.hideIconNames,
                        onClick = { onLaunchApp(app) },
                        onLongClick = { onAppLongClick(app) },
                        modifier = Modifier.weight(1f)
                    )
                }
                repeat((settings.gridColumns - row.size).coerceAtLeast(0)) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LargeSmartFolder(
    folder: HomeFolder,
    allApps: List<AppInfo>,
    settings: LauncherSettings,
    onLaunchApp: (AppInfo) -> Unit,
    onAppLongClick: (AppInfo) -> Unit,
    onToggleSize: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contained = allApps.take(4)
    val isLarge = folder.size == FolderSize.LARGE_2X2
    val folderHeight = when (folder.size) {
        FolderSize.LARGE_2X2 -> 156.dp
        FolderSize.WIDE_2X1 -> 108.dp
        FolderSize.STANDARD_1X1 -> 84.dp
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(folderHeight)
                .flexiblePress(pressedScale = 0.94f)
                .luminousGlass(
                    shape = LuminousShapes.FolderLarge,
                    alphaOverride = 0.36f,
                    accentGlow = folder.accentColor,
                    strongRim = true
                )
                .touchFollowingLight(glowColor = folder.accentColor)
                .combinedClickable(
                    onClick = { /* 1-tap icons launch directly */ },
                    onLongClick = onToggleSize
                )
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                contained.getOrNull(0)?.let {
                    AppIconTile(it, if (isLarge) 48.dp else 28.dp, settings.iconShape, false, { onLaunchApp(it) }, { onAppLongClick(it) })
                }
                contained.getOrNull(1)?.let {
                    AppIconTile(it, if (isLarge) 48.dp else 28.dp, settings.iconShape, false, { onLaunchApp(it) }, { onAppLongClick(it) })
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                contained.getOrNull(2)?.let {
                    AppIconTile(it, if (isLarge) 48.dp else 28.dp, settings.iconShape, false, { onLaunchApp(it) }, { onAppLongClick(it) })
                }
                contained.getOrNull(3)?.let {
                    AppIconTile(it, if (isLarge) 48.dp else 28.dp, settings.iconShape, false, { onLaunchApp(it) }, { onAppLongClick(it) })
                }
            }
        }
        if (!settings.hideIconNames) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = folder.name,
                color = Color.White,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun WidgetTogglePill(
    label: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .flexiblePress(pressedScale = 0.92f)
            .clip(LuminousShapes.Pill)
            .background(if (active) Color(0xFF28D5A8).copy(alpha = 0.30f) else Color.White.copy(alpha = 0.12f))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (active) Color(0xFF4CFFD0) else Color.White.copy(alpha = 0.72f),
            fontSize = 11.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
private fun EditorChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .flexiblePress(pressedScale = 0.90f)
            .clip(LuminousShapes.Pill)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = label, tint = Color(0xFF4CFFD0), modifier = Modifier.size(15.dp))
        Text(label, color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
    }
}
