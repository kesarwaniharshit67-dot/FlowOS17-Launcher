package com.flowos17.launcher

import android.content.ComponentCallbacks2
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Choreographer
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.flowos17.launcher.data.AppRepository
import com.flowos17.launcher.data.LauncherPrefs
import com.flowos17.launcher.data.SystemStatusRepository
import com.flowos17.launcher.engine.LuminousConfig
import com.flowos17.launcher.engine.LuminousShapes
import com.flowos17.launcher.engine.ProvideLuminousEngine
import com.flowos17.launcher.engine.flexiblePress
import com.flowos17.launcher.engine.flexibleSpring
import com.flowos17.launcher.engine.luminousBackdropBlur
import com.flowos17.launcher.engine.luminousGlass
import com.flowos17.launcher.model.ActiveOverlay
import com.flowos17.launcher.model.AppInfo
import com.flowos17.launcher.model.FolderSize
import com.flowos17.launcher.model.HomeFolder
import com.flowos17.launcher.model.LauncherSettings
import com.flowos17.launcher.model.LiveAlertItem
import com.flowos17.launcher.model.LiveAlertType
import com.flowos17.launcher.model.NotificationCardItem
import com.flowos17.launcher.security.PinVaultCrypto
import com.flowos17.launcher.service.NotificationHub
import com.flowos17.launcher.ui.components.AppContextMenuDialog
import com.flowos17.launcher.ui.components.ColorOSStatusBar
import com.flowos17.launcher.ui.components.PinVaultDialog
import com.flowos17.launcher.ui.components.formatNowDate
import com.flowos17.launcher.ui.components.formatNowTime
import com.flowos17.launcher.ui.controlcenter.ControlCenterOverlay
import com.flowos17.launcher.ui.drawer.AppDrawerSheet
import com.flowos17.launcher.ui.gamemode.GameSpaceOverlay
import com.flowos17.launcher.ui.home.FluxHomeScreen
import com.flowos17.launcher.ui.lockscreen.FluxLockScreen
import com.flowos17.launcher.ui.settings.LauncherSettingsSheet
import com.flowos17.launcher.ui.shelf.SmartShelfScreen
import com.flowos17.launcher.ui.theme.MountainWayWallpaper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    private lateinit var appRepo: AppRepository
    private lateinit var prefs: LauncherPrefs
    private lateinit var sysRepo: SystemStatusRepository

    private var activeOverlayState = mutableStateOf(ActiveOverlay.NONE)
    private var contextMenuAppState = mutableStateOf<AppInfo?>(null)
    private var showPinUnlockState = mutableStateOf(false)
    private var showPinSetupState = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        runCatching { enableEdgeToEdge() }

        val app = application as FlowOSApplication
        val laminar = app.laminarEngine
        appRepo = AppRepository(applicationContext, laminar)
        prefs = LauncherPrefs(applicationContext)
        sysRepo = SystemStatusRepository(applicationContext)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                when {
                    showPinUnlockState.value -> showPinUnlockState.value = false
                    showPinSetupState.value -> showPinSetupState.value = false
                    contextMenuAppState.value != null -> contextMenuAppState.value = null
                    activeOverlayState.value != ActiveOverlay.NONE -> activeOverlayState.value = ActiveOverlay.NONE
                }
            }
        })

        setContent {
            val settings by prefs.settingsFlow.collectAsState(initial = LauncherSettings())
            val hiddenApps by prefs.hiddenAppsFlow.collectAsState(initial = emptySet())
            val pinnedGames by prefs.pinnedGamesFlow.collectAsState(initial = emptySet())
            val metrics by laminar.deviceMetrics.collectAsState()
            val liveFps by laminar.liveFps.collectAsState()
            val realNotifications by NotificationHub.notifications.collectAsState()
            val realBadges by NotificationHub.badgeCounts.collectAsState()
            val scope = rememberCoroutineScope()
            val lifecycleOwner = LocalLifecycleOwner.current

            var overlay by activeOverlayState
            var contextMenuApp by contextMenuAppState
            var showPinUnlock by showPinUnlockState
            var showPinSetup by showPinSetupState
            var vaultUnlocked by remember { mutableStateOf(false) }
            var pinError by remember { mutableStateOf<String?>(null) }
            var pinSetupStep by remember { mutableIntStateOf(1) }
            var pinFirstEntry by remember { mutableStateOf("") }
            var isResumed by remember { mutableStateOf(true) }

            var timeText by remember { mutableStateOf(formatNowTime()) }
            var dateText by remember { mutableStateOf(formatNowDate()) }
            var sysSnap by remember { mutableStateOf(sysRepo.readSnapshot()) }

            // Pause animations, Choreographer FPS sampling & lock Vault when backgrounded
            DisposableEffect(lifecycleOwner, settings.performanceTier) {
                val observer = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_RESUME -> {
                            isResumed = true
                            sysSnap = sysRepo.readSnapshot()
                            laminar.refreshRamStats(settings.performanceTier)
                        }
                        Lifecycle.Event.ON_PAUSE -> {
                            isResumed = false
                            vaultUnlocked = false
                            showPinUnlock = false
                        }
                        else -> Unit
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            // Re-lock App Vault whenever drawer is closed
            LaunchedEffect(overlay) {
                if (overlay != ActiveOverlay.APP_DRAWER) {
                    vaultUnlocked = false
                }
            }

            // Dynamically enable system wallpaper flag only when user opts in
            LaunchedEffect(settings.useSystemWallpaper) {
                runCatching {
                    if (settings.useSystemWallpaper) {
                        window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER)
                    } else {
                        window.clearFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER)
                    }
                }
            }

            // Re-profile device whenever user changes performance tier
            LaunchedEffect(settings.performanceTier) {
                laminar.profileDevice(settings.performanceTier)
            }

            // Frame Choreographer FPS telemetry (only while resumed to spare 2GB RAM CPUs)
            DisposableEffect(isResumed) {
                if (!isResumed) {
                    onDispose {}
                } else {
                    var lastFrameNs = 0L
                    val cb = object : Choreographer.FrameCallback {
                        override fun doFrame(frameTimeNanos: Long) {
                            if (lastFrameNs != 0L) {
                                val dtSec = (frameTimeNanos - lastFrameNs) / 1_000_000_000f
                                if (dtSec > 0.001f) laminar.updateFpsSample(1f / dtSec)
                            }
                            lastFrameNs = frameTimeNanos
                            runCatching { Choreographer.getInstance().postFrameCallback(this) }
                        }
                    }
                    runCatching { Choreographer.getInstance().postFrameCallback(cb) }
                    onDispose { runCatching { Choreographer.getInstance().removeFrameCallback(cb) } }
                }
            }

            // Live clock & device status polling (paused when backgrounded)
            LaunchedEffect(isResumed) {
                while (isResumed) {
                    timeText = formatNowTime()
                    dateText = formatNowDate()
                    sysSnap = sysRepo.readSnapshot()
                    delay(15_000L)
                }
            }

            var apps by remember { mutableStateOf<List<AppInfo>>(emptyList()) }
            LaunchedEffect(hiddenApps, pinnedGames, realBadges, settings.performanceTier) {
                apps = appRepo.loadInstalledApps(hiddenApps, pinnedGames, realBadges)
            }

            var folders by remember {
                mutableStateOf(
                    listOf(
                        HomeFolder(
                            id = "essential",
                            name = "Essentials",
                            appPackages = emptyList(),
                            size = FolderSize.LARGE_2X2,
                            accentColor = Color(0xFF28D5A8)
                        )
                    )
                )
            }

            var wifiOn by remember { mutableStateOf(sysSnap.wifiConnected) }
            var mobileOn by remember { mutableStateOf(sysSnap.mobileConnected) }
            var bluetoothOn by remember { mutableStateOf(sysSnap.bluetoothOn) }
            var torchOn by remember { mutableStateOf(sysSnap.torchOn) }
            var brightness by remember { mutableStateOf(sysSnap.brightness) }
            var volume by remember { mutableStateOf(sysSnap.volume) }

            val accentColor = remember(settings.accentColorHex) { Color(settings.accentColorHex) }

            // Demo + Live Alerts cycle including AI Game Space readiness
            val liveAlerts = remember(sysSnap.isCharging, sysSnap.batteryPercent, metrics.ramReadyScore, settings.gameModeProfile) {
                listOf(
                    LiveAlertItem("m1", LiveAlertType.MUSIC, "Midnight Flow", "Flow Audio • Lossless", "Playing", 0.56f, accentColor),
                    LiveAlertItem("g1", LiveAlertType.GAME_BOOST, "Game Space • ${settings.gameModeProfile.label}", "RAM-Ready ${metrics.ramReadyScore}% • ${metrics.availableRamMb}MB free", "${metrics.ramReadyScore}%", metrics.ramReadyScore / 100f, Color(0xFF8B5CF6)),
                    LiveAlertItem("t1", LiveAlertType.TRAIN_PNR, "12952 Rajdhani", "On time • Plat 4 • 28m", "PNR", 0.72f, Color(0xFF4C9AFF)),
                    LiveAlertItem("c1", LiveAlertType.CHARGING, "SuperVOOC Charge", "${sysSnap.batteryPercent}% • Luminous Bar", "${sysSnap.batteryPercent}%", sysSnap.batteryPercent / 100f, Color(0xFF34E89E))
                )
            }
            var alertIdx by remember { mutableIntStateOf(0) }
            val currentAlert = liveAlerts[alertIdx % liveAlerts.size]

            // Notifications list (falls back cleanly if Notification Access not granted)
            val displayNotifications = remember(realNotifications, metrics.resolvedTier, accentColor) {
                if (realNotifications.isNotEmpty()) realNotifications else listOf(
                    NotificationCardItem("n1", "com.whatsapp", "WhatsApp", "Arjun", "FlowOS 17.1 animations look super smooth!", "Now", Color(0xFF25D366)),
                    NotificationCardItem("n2", "com.flowos17.system", "Laminar Flow", "Android 10+ Tuned", "Active: ${metrics.resolvedTier.displayName} • ${metrics.availableRamMb}MB free", "2m", accentColor),
                    NotificationCardItem("n3", "com.spotify.music", "Spotify", "Daily Mix 1", "Now playing • Midnight Flow", "5m", Color(0xFF1DB954))
                )
            }

            val luminousConfig = remember(settings, metrics, accentColor) {
                LuminousConfig(
                    resolvedTier = metrics.resolvedTier,
                    contourGlowEnabled = settings.contourGlowEnabled,
                    progressiveBlurEnabled = settings.progressiveBlurEnabled,
                    bakedGlassEnabled = settings.bakedGlassEnabled,
                    glassOpacity = settings.glassOpacity,
                    blurRadius = settings.blurRadius,
                    accentColor = accentColor,
                    darkMode = settings.darkMode,
                    animationSpeed = settings.animationSpeed,
                    reducedMotion = settings.reducedMotion,
                    monochromeIcons = settings.monochromeIcons,
                    refreshRateHz = metrics.refreshRateHz
                )
            }

            val isAnimating = isResumed && (overlay == ActiveOverlay.NONE || overlay == ActiveOverlay.LOCK_SCREEN)
            val shouldBlurBg = overlay != ActiveOverlay.NONE && overlay != ActiveOverlay.LOCK_SCREEN

            ProvideLuminousEngine(luminousConfig) {
                Box(modifier = Modifier.fillMaxSize()) {
                    // Dual-Pipeline Backdrop: pre-baked ~9KB StackBlur when overlays open on 2GB/Android 10+
                    if (!settings.useSystemWallpaper) {
                        MountainWayWallpaper(
                            theme = settings.weatherTheme,
                            dimAmount = if (shouldBlurBg) 0.28f else 0f,
                            useBakedBackdrop = shouldBlurBg,
                            isAnimating = isAnimating,
                            modifier = if (shouldBlurBg && !luminousConfig.useBakedBlur) {
                                Modifier.luminousBackdropBlur(22f)
                            } else {
                                Modifier
                            }
                        )
                    }

                    // Main Home Layer + Status Bar
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.systemBars)
                    ) {
                        if (overlay != ActiveOverlay.LOCK_SCREEN && overlay != ActiveOverlay.GAME_SPACE) {
                            ColorOSStatusBar(
                                timeText = timeText,
                                batteryPercent = sysSnap.batteryPercent,
                                isCharging = sysSnap.isCharging,
                                wifiConnected = wifiOn,
                                liveAlert = currentAlert,
                                showLiveAlert = settings.liveAlertsEnabled,
                                onTapLiveAlert = { overlay = ActiveOverlay.LIVE_ALERT_EXPANDED },
                                onTapLeftPull = { overlay = ActiveOverlay.NOTIFICATION_CENTER },
                                onTapRightPull = { overlay = ActiveOverlay.CONTROL_CENTER }
                            )
                        }

                        if (overlay == ActiveOverlay.NONE || overlay == ActiveOverlay.LIVE_ALERT_EXPANDED) {
                            val visibleApps = apps.filter { !it.isHidden }
                            FluxHomeScreen(
                                apps = visibleApps,
                                dockApps = visibleApps.take(4),
                                folders = folders,
                                settings = settings,
                                timeText = timeText,
                                dateText = dateText,
                                onLaunchApp = { appRepo.launchApp(it) },
                                onAppLongClick = { contextMenuApp = it },
                                onOpenDrawer = { overlay = ActiveOverlay.APP_DRAWER },
                                onOpenShelf = { overlay = ActiveOverlay.SHELF },
                                onOpenControlCenter = { overlay = ActiveOverlay.CONTROL_CENTER },
                                onOpenGameSpace = { overlay = ActiveOverlay.GAME_SPACE },
                                onOpenLockScreen = { overlay = ActiveOverlay.LOCK_SCREEN },
                                onOpenSettings = { overlay = ActiveOverlay.SETTINGS },
                                onUpdateSettings = { updated ->
                                    scope.launch { prefs.saveSettings(updated) }
                                },
                                onClearBadgesRipple = {
                                    NotificationHub.clearAllBadges()
                                    apps = apps.map { it.copy(badgeCount = 0) }
                                },
                                onToggleFolderSize = { folderId ->
                                    folders = folders.map { f ->
                                        if (f.id == folderId) {
                                            val nextSize = when (f.size) {
                                                FolderSize.LARGE_2X2 -> FolderSize.WIDE_2X1
                                                FolderSize.WIDE_2X1 -> FolderSize.STANDARD_1X1
                                                FolderSize.STANDARD_1X1 -> FolderSize.LARGE_2X2
                                            }
                                            f.copy(size = nextSize)
                                        } else f
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Expanded Live Alert / Fluid Cloud Modal
                    AnimatedVisibility(
                        visible = overlay == ActiveOverlay.LIVE_ALERT_EXPANDED,
                        enter = fadeIn() + scaleIn(initialScale = 0.85f, animationSpec = flexibleSpring(settings.animationSpeed)),
                        exit = fadeOut() + scaleOut(targetScale = 0.90f),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 56.dp, start = 22.dp, end = 22.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .flexiblePress(pressedScale = 0.96f)
                                .luminousGlass(
                                    shape = LuminousShapes.CardLarge,
                                    tint = Color(0xFF0E1624),
                                    alphaOverride = 0.82f,
                                    accentGlow = currentAlert.accentColor,
                                    strongRim = true
                                )
                                .clickable {
                                    if (currentAlert.type == LiveAlertType.GAME_BOOST) {
                                        overlay = ActiveOverlay.GAME_SPACE
                                    } else {
                                        alertIdx = (alertIdx + 1) % liveAlerts.size
                                    }
                                }
                                .padding(18.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("FLUID CLOUD • LIVE ALERT", color = currentAlert.accentColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    if (currentAlert.type == LiveAlertType.GAME_BOOST) {
                                        Text(
                                            "Next",
                                            color = Color.White.copy(alpha = 0.65f),
                                            fontSize = 11.5.sp,
                                            modifier = Modifier.clickable { alertIdx = (alertIdx + 1) % liveAlerts.size }
                                        )
                                    }
                                    Text(
                                        "Close",
                                        color = Color.White.copy(alpha = 0.72f),
                                        fontSize = 11.5.sp,
                                        modifier = Modifier.clickable { overlay = ActiveOverlay.NONE }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(currentAlert.title, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                            Text(currentAlert.subtitle, color = Color.White.copy(alpha = 0.76f), fontSize = 12.5.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                if (currentAlert.type == LiveAlertType.GAME_BOOST) "Tap card to open AI Game Space" else "Tap card to switch active capsule",
                                color = Color.White.copy(alpha = 0.50f),
                                fontSize = 10.5.sp
                            )
                        }
                    }

                    // App Drawer overlay (with SafeCalc inline math + PIN-locked Vault tab)
                    AnimatedVisibility(
                        visible = overlay == ActiveOverlay.APP_DRAWER,
                        enter = slideInVertically(initialOffsetY = { it / 2 }, animationSpec = flexibleSpring(settings.animationSpeed)) + fadeIn(),
                        exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut()
                    ) {
                        AppDrawerSheet(
                            apps = apps,
                            settings = settings,
                            vaultUnlocked = vaultUnlocked,
                            onRequestVaultUnlock = {
                                pinError = null
                                if (settings.vaultPinHash.isBlank()) {
                                    pinSetupStep = 1
                                    pinFirstEntry = ""
                                    showPinSetup = true
                                } else {
                                    showPinUnlock = true
                                }
                            },
                            onLaunchApp = {
                                appRepo.launchApp(it)
                                overlay = ActiveOverlay.NONE
                            },
                            onToggleHideApp = { pkg ->
                                val target = apps.find { it.packageName == pkg }
                                if (target != null) contextMenuApp = target
                            },
                            onDismiss = { overlay = ActiveOverlay.NONE }
                        )
                    }

                    // Upgraded Control Center / Notification Center
                    AnimatedVisibility(
                        visible = overlay == ActiveOverlay.CONTROL_CENTER || overlay == ActiveOverlay.NOTIFICATION_CENTER,
                        enter = slideInVertically(initialOffsetY = { -it / 2 }, animationSpec = flexibleSpring(settings.animationSpeed)) + fadeIn(),
                        exit = slideOutVertically(targetOffsetY = { -it / 2 }) + fadeOut()
                    ) {
                        ControlCenterOverlay(
                            initialShowNotifications = overlay == ActiveOverlay.NOTIFICATION_CENTER,
                            wifiOn = wifiOn,
                            mobileOn = mobileOn,
                            bluetoothOn = bluetoothOn,
                            torchOn = torchOn,
                            darkModeOn = settings.darkMode,
                            brightness = brightness,
                            volume = volume,
                            metrics = metrics,
                            notifications = displayNotifications,
                            onToggleWifi = {
                                wifiOn = !wifiOn
                                sysRepo.openSystemSetting(Settings.ACTION_WIFI_SETTINGS)
                            },
                            onToggleMobile = { mobileOn = !mobileOn },
                            onToggleBluetooth = {
                                bluetoothOn = !bluetoothOn
                                sysRepo.openSystemSetting(Settings.ACTION_BLUETOOTH_SETTINGS)
                            },
                            onToggleTorch = { torchOn = sysRepo.toggleTorch() },
                            onToggleDarkMode = {
                                scope.launch { prefs.saveSettings(settings.copy(darkMode = !settings.darkMode)) }
                            },
                            onBrightnessChange = { brightness = it },
                            onVolumeChange = {
                                volume = it
                                sysRepo.setMediaVolume(it)
                            },
                            onOpenGameSpace = { overlay = ActiveOverlay.GAME_SPACE },
                            onTrimMemory = {
                                laminar.aggressiveGameBoostTrim()
                                laminar.refreshRamStats(settings.performanceTier)
                            },
                            onOpenSettings = { overlay = ActiveOverlay.SETTINGS },
                            onClearNotifications = { NotificationHub.clearAllBadges() },
                            onDismiss = { overlay = ActiveOverlay.NONE }
                        )
                    }

                    // Smart Shelf (Minus-One Screen)
                    AnimatedVisibility(
                        visible = overlay == ActiveOverlay.SHELF,
                        enter = slideInHorizontally(initialOffsetX = { -it }, animationSpec = flexibleSpring(settings.animationSpeed)) + fadeIn(),
                        exit = slideOutHorizontally(targetOffsetX = { -it }) + fadeOut()
                    ) {
                        SmartShelfScreen(
                            apps = apps.filter { !it.isHidden },
                            settings = settings,
                            metrics = metrics,
                            liveFps = liveFps,
                            cachePercent = laminar.cacheUsagePercent(),
                            onOptimizeMemory = {
                                laminar.trimMemory(ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN)
                                laminar.refreshRamStats(settings.performanceTier)
                            },
                            onLaunchApp = { appRepo.launchApp(it) },
                            onDismiss = { overlay = ActiveOverlay.NONE }
                        )
                    }

                    // AI Game Space Overlay (Zero-Root Honest RAM Optimizer)
                    AnimatedVisibility(
                        visible = overlay == ActiveOverlay.GAME_SPACE,
                        enter = scaleIn(initialScale = 0.94f, animationSpec = flexibleSpring(settings.animationSpeed)) + fadeIn(),
                        exit = scaleOut(targetScale = 0.95f) + fadeOut()
                    ) {
                        GameSpaceOverlay(
                            allApps = apps,
                            settings = settings,
                            metrics = metrics,
                            liveFps = liveFps,
                            cacheKb = laminar.cacheSizeKb(),
                            onSelectProfile = { profile ->
                                scope.launch { prefs.saveSettings(settings.copy(gameModeProfile = profile)) }
                            },
                            onTogglePinGame = { pkg ->
                                scope.launch { prefs.togglePinnedGame(pkg) }
                            },
                            onBoostAndLaunch = { gameApp ->
                                laminar.aggressiveGameBoostTrim()
                                laminar.refreshRamStats(settings.performanceTier)
                                scope.launch {
                                    prefs.saveSettings(settings.copy(gameBoostCount = settings.gameBoostCount + 1))
                                }
                                overlay = ActiveOverlay.NONE
                                appRepo.launchApp(gameApp)
                            },
                            onBoostNow = {
                                laminar.aggressiveGameBoostTrim()
                                laminar.refreshRamStats(settings.performanceTier)
                                scope.launch {
                                    prefs.saveSettings(settings.copy(gameBoostCount = settings.gameBoostCount + 1))
                                }
                            },
                            onOpenSystemSetting = { action -> sysRepo.openSystemSetting(action) },
                            onDismiss = { overlay = ActiveOverlay.NONE }
                        )
                    }

                    // Flux Lock Screen & Full-Screen AOD
                    AnimatedVisibility(
                        visible = overlay == ActiveOverlay.LOCK_SCREEN,
                        enter = fadeIn(),
                        exit = fadeOut() + scaleOut(targetScale = 1.06f)
                    ) {
                        FluxLockScreen(
                            timeText = timeText,
                            dateText = dateText,
                            settings = settings,
                            notifications = displayNotifications,
                            batteryPercent = sysSnap.batteryPercent,
                            isCharging = sysSnap.isCharging,
                            onUnlock = { overlay = ActiveOverlay.NONE },
                            onToggleTorch = { torchOn = sysRepo.toggleTorch() },
                            onClockOffsetChange = { ox, oy ->
                                scope.launch { prefs.saveSettings(settings.copy(clockOffsetX = ox, clockOffsetY = oy)) }
                            }
                        )
                    }

                    // Themes Studio & Engine Settings Hub
                    AnimatedVisibility(
                        visible = overlay == ActiveOverlay.SETTINGS,
                        enter = slideInVertically(initialOffsetY = { it / 3 }, animationSpec = flexibleSpring(settings.animationSpeed)) + fadeIn(),
                        exit = slideOutVertically(targetOffsetY = { it / 3 }) + fadeOut()
                    ) {
                        LauncherSettingsSheet(
                            settings = settings,
                            metrics = metrics,
                            liveFps = liveFps,
                            iconCacheKb = laminar.cacheSizeKb(),
                            onUpdateSettings = { updated ->
                                scope.launch { prefs.saveSettings(updated) }
                            },
                            onOpenGameSpace = { overlay = ActiveOverlay.GAME_SPACE },
                            onOpenPinSetup = {
                                pinError = null
                                pinSetupStep = 1
                                pinFirstEntry = ""
                                showPinSetup = true
                            },
                            onSetDefaultLauncher = { appRepo.openDefaultHomeChooser() },
                            onOpenNotificationAccess = {
                                runCatching {
                                    startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
                                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                    })
                                }
                            },
                            onDismiss = { overlay = ActiveOverlay.NONE }
                        )
                    }

                    // Long-Press App Context Menu Modal
                    val activeMenuApp = contextMenuApp
                    if (activeMenuApp != null) {
                        AppContextMenuDialog(
                            app = activeMenuApp,
                            onOpen = {
                                contextMenuApp = null
                                appRepo.launchApp(activeMenuApp)
                            },
                            onAppInfo = {
                                contextMenuApp = null
                                appRepo.openAppInfo(activeMenuApp.packageName)
                            },
                            onToggleHide = {
                                contextMenuApp = null
                                scope.launch { prefs.toggleHiddenApp(activeMenuApp.packageName) }
                            },
                            onUninstall = {
                                contextMenuApp = null
                                appRepo.requestUninstall(activeMenuApp.packageName)
                            },
                            onDismiss = { contextMenuApp = null }
                        )
                    }

                    // PBKDF2-SHA256 App Vault Unlock Modal
                    if (showPinUnlock) {
                        PinVaultDialog(
                            title = "Unlock App Vault",
                            subtitle = "Enter your 4-digit PIN",
                            errorText = pinError,
                            onPinComplete = { pin ->
                                scope.launch {
                                    val ok = withContext(Dispatchers.Default) {
                                        PinVaultCrypto.verifyPin(pin, settings.vaultPinHash)
                                    }
                                    if (ok) {
                                        pinError = null
                                        vaultUnlocked = true
                                        showPinUnlock = false
                                    } else {
                                        pinError = "Incorrect PIN • Try again"
                                    }
                                }
                            },
                            onDismiss = {
                                pinError = null
                                showPinUnlock = false
                            }
                        )
                    }

                    // PBKDF2-SHA256 App Vault PIN Setup / Change Modal
                    if (showPinSetup) {
                        PinVaultDialog(
                            title = if (pinSetupStep == 1) "Set Vault PIN" else "Confirm Vault PIN",
                            subtitle = if (pinSetupStep == 1) "Choose a 4-digit private PIN" else "Re-enter the same 4 digits",
                            errorText = pinError,
                            onPinComplete = { pin ->
                                if (pinSetupStep == 1) {
                                    pinFirstEntry = pin
                                    pinError = null
                                    pinSetupStep = 2
                                } else if (pin == pinFirstEntry) {
                                    scope.launch {
                                        val hash = withContext(Dispatchers.Default) {
                                            PinVaultCrypto.hashPin(pin)
                                        }
                                        prefs.saveSettings(
                                            settings.copy(
                                                vaultPinHash = hash,
                                                appLockEnabled = true
                                            )
                                        )
                                        pinError = null
                                        pinFirstEntry = ""
                                        pinSetupStep = 1
                                        vaultUnlocked = true
                                        showPinSetup = false
                                    }
                                } else {
                                    pinError = "PINs did not match • Start again"
                                    pinFirstEntry = ""
                                    pinSetupStep = 1
                                }
                            },
                            onDismiss = {
                                pinError = null
                                pinFirstEntry = ""
                                pinSetupStep = 1
                                showPinSetup = false
                            }
                        )
                    }
                }
            }
        }
    }
}
