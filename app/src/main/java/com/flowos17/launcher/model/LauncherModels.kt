package com.flowos17.launcher.model

import android.graphics.Bitmap
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

enum class PerformanceTier(
    val displayName: String,
    val description: String,
    val enableRealBlur: Boolean,
    val enableBakedBlur: Boolean,
    val enableContourGlow: Boolean,
    val enableTouchLight: Boolean,
    val enableParticles: Boolean,
    val maxParticles: Int,
    val maxBlurRadiusDp: Float,
    val targetIconCacheMb: Int,
    val iconSizePx: Int,
    val useRgb565Icons: Boolean
) {
    AUTO(
        displayName = "Auto Optimize",
        description = "Detects RAM, GPU, API & refresh rate automatically",
        enableRealBlur = true,
        enableBakedBlur = true,
        enableContourGlow = true,
        enableTouchLight = true,
        enableParticles = true,
        maxParticles = 32,
        maxBlurRadiusDp = 24f,
        targetIconCacheMb = 16,
        iconSizePx = 112,
        useRgb565Icons = false
    ),
    FLAGSHIP(
        displayName = "Liquid Acrylic Ultra",
        description = "Full GPU blur, contour glow, particles & 120Hz springs",
        enableRealBlur = true,
        enableBakedBlur = true,
        enableContourGlow = true,
        enableTouchLight = true,
        enableParticles = true,
        maxParticles = 48,
        maxBlurRadiusDp = 26f,
        targetIconCacheMb = 28,
        iconSizePx = 128,
        useRgb565Icons = false
    ),
    BALANCED(
        displayName = "Luminous Baked Glass",
        description = "9KB StackBlur glass, contour glow, −65% GPU load (Android 10+)",
        enableRealBlur = false,
        enableBakedBlur = true,
        enableContourGlow = true,
        enableTouchLight = true,
        enableParticles = true,
        maxParticles = 20,
        maxBlurRadiusDp = 12f,
        targetIconCacheMb = 12,
        iconSizePx = 104,
        useRgb565Icons = false
    ),
    FEATHER(
        displayName = "2GB RAM Hyper-Lite",
        description = "Baked 9KB glass + RGB_565 icons + paused idle loops (≤2GB RAM)",
        enableRealBlur = false,
        enableBakedBlur = true,
        enableContourGlow = true,
        enableTouchLight = true,
        enableParticles = false,
        maxParticles = 0,
        maxBlurRadiusDp = 0f,
        targetIconCacheMb = 6,
        iconSizePx = 88,
        useRgb565Icons = true
    )
}

enum class IconShapeStyle(val label: String, val cornerFraction: Float) {
    SQUIRCLE("Squircle", 0.28f),
    PEBBLE("Pebble", 0.34f),
    CIRCLE("Circle", 0.50f),
    ROUNDED("Rounded", 0.22f)
}

enum class LivingClockStyle(val label: String) {
    TALL_GLASS("Living Tall"),
    FLUX_BOLD("Flux Bold"),
    MINIMAL_SOFT("Soft"),
    MINIMAL_SPLIT("Split"),
    CYBER_NEON("Cyber")
}

enum class WeatherTheme(val label: String) {
    MOUNTAIN_SUN("Sun"),
    MONSOON_RAIN("Rain"),
    ALPINE_SNOW("Snow"),
    NIGHT_AURORA("Aurora"),
    MIST_FOG("Mist"),
    CYBER_GRID("Cyber")
}

enum class GameModeProfile(val label: String, val subtitle: String) {
    ULTRA_BOOST("Ultra Boost", "Max launcher RAM trim + pause idle effects before launch"),
    BALANCED("Balanced", "Light trim + keep baked glass responsive"),
    ECO_THERMAL("Eco Cool", "Lower animations & minimal background wake")
}

enum class ThemePreset(
    val id: String,
    val label: String,
    val weatherTheme: WeatherTheme,
    val clockStyle: LivingClockStyle,
    val iconShape: IconShapeStyle,
    val accentHex: Long,
    val darkMode: Boolean,
    val glassOpacity: Float,
    val monochromeIcons: Boolean
) {
    LIVING_EMERALD("emerald", "Emerald", WeatherTheme.MOUNTAIN_SUN, LivingClockStyle.TALL_GLASS, IconShapeStyle.SQUIRCLE, 0xFF28D5A8, true, 0.44f, false),
    CYBER_NEON("cyber", "Cyber", WeatherTheme.CYBER_GRID, LivingClockStyle.CYBER_NEON, IconShapeStyle.PEBBLE, 0xFF7C3AED, true, 0.50f, false),
    ARCTIC_GLASS("arctic", "Arctic", WeatherTheme.ALPINE_SNOW, LivingClockStyle.MINIMAL_SPLIT, IconShapeStyle.SQUIRCLE, 0xFF4C9AFF, false, 0.58f, false),
    SUNSET_TITANIUM("sunset", "Titanium", WeatherTheme.MOUNTAIN_SUN, LivingClockStyle.FLUX_BOLD, IconShapeStyle.ROUNDED, 0xFFFF7A59, true, 0.48f, false),
    OBSIDIAN_GOLD("obsidian", "Obsidian", WeatherTheme.NIGHT_AURORA, LivingClockStyle.MINIMAL_SOFT, IconShapeStyle.CIRCLE, 0xFFFFC95C, true, 0.56f, true),
    SAKURA_MIST("sakura", "Mist", WeatherTheme.MIST_FOG, LivingClockStyle.TALL_GLASS, IconShapeStyle.PEBBLE, 0xFFF43F5E, true, 0.46f, false)
}

enum class NotificationLayout(val label: String) {
    STACK("Stack"),
    LIST("List")
}

enum class AppCategory(val label: String) {
    COMMUNICATION("Communication"),
    SOCIAL("Social"),
    MEDIA("Media & Music"),
    GAMES("Games"),
    PRODUCTIVITY("Productivity"),
    FINANCE("Finance"),
    TOOLS("Tools & Utilities"),
    SYSTEM("System")
}

enum class FolderSize {
    STANDARD_1X1,
    WIDE_2X1,
    LARGE_2X2
}

enum class LiveAlertType {
    MUSIC,
    CHARGING,
    TIMER,
    TRAIN_PNR,
    DELIVERY,
    GAME_BOOST
}

@Immutable
data class AppInfo(
    val packageName: String,
    val activityName: String,
    val label: String,
    val category: AppCategory,
    val accentColor: Color,
    val badgeCount: Int = 0,
    val isHidden: Boolean = false,
    val isGame: Boolean = false,
    val launchCount: Int = 0,
    val lastLaunchTime: Long = 0L,
    val iconBitmap: Bitmap? = null
)

@Immutable
data class HomeFolder(
    val id: String,
    val name: String,
    val appPackages: List<String>,
    val size: FolderSize = FolderSize.LARGE_2X2,
    val accentColor: Color = Color(0xFF28D5A8)
)

@Immutable
data class LiveAlertItem(
    val id: String,
    val type: LiveAlertType,
    val title: String,
    val subtitle: String,
    val badge: String,
    val progress: Float = 0.5f,
    val accentColor: Color = Color(0xFF2CE59B)
)

@Immutable
data class NotificationCardItem(
    val id: String,
    val packageName: String,
    val appName: String,
    val title: String,
    val body: String,
    val timeText: String,
    val accentColor: Color
)

@Immutable
data class LauncherSettings(
    val performanceTier: PerformanceTier = PerformanceTier.AUTO,
    val useSystemWallpaper: Boolean = false,
    val gridColumns: Int = 4,
    val gridRows: Int = 5,
    val iconSizeDp: Float = 54f,
    val hideIconNames: Boolean = false,
    val iconShape: IconShapeStyle = IconShapeStyle.SQUIRCLE,
    val monochromeIcons: Boolean = false,
    val contourGlowEnabled: Boolean = true,
    val progressiveBlurEnabled: Boolean = true,
    val bakedGlassEnabled: Boolean = true,
    val glassOpacity: Float = 0.46f,
    val blurRadius: Int = 5,
    val accentColorHex: Long = 0xFF28D5A8,
    val liveAlertsEnabled: Boolean = true,
    val animationSpeed: Float = 1.0f,
    val reducedMotion: Boolean = false,
    val clockStyle: LivingClockStyle = LivingClockStyle.TALL_GLASS,
    val clockScale: Float = 1.0f,
    val weatherTheme: WeatherTheme = WeatherTheme.MOUNTAIN_SUN,
    val activePresetId: String = "emerald",
    val notificationLayout: NotificationLayout = NotificationLayout.STACK,
    val showCategoriesInDrawer: Boolean = true,
    val autoAddNewApps: Boolean = true,
    val lockLayout: Boolean = false,
    val darkMode: Boolean = true,
    val appLockEnabled: Boolean = false,
    val vaultPinHash: String = "",
    val clockOffsetX: Float = 0f,
    val clockOffsetY: Float = 0f,
    val showClockWidget: Boolean = true,
    val showMindSuggestWidget: Boolean = true,
    val showWeatherWidget: Boolean = true,
    val showEngineWidget: Boolean = false,
    val gameModeProfile: GameModeProfile = GameModeProfile.ULTRA_BOOST,
    val gameBoostCount: Int = 0
)

@Immutable
data class DeviceMetrics(
    val totalRamMb: Int,
    val availableRamMb: Int,
    val appHeapUsedMb: Int,
    val appHeapMaxMb: Int,
    val cpuCores: Int,
    val refreshRateHz: Float,
    val apiLevel: Int,
    val isLowRamDevice: Boolean,
    val isLowMemoryState: Boolean,
    val ramReadyScore: Int,
    val resolvedTier: PerformanceTier
)

enum class ActiveOverlay {
    NONE,
    LOCK_SCREEN,
    APP_DRAWER,
    CONTROL_CENTER,
    NOTIFICATION_CENTER,
    SHELF,
    GAME_SPACE,
    SETTINGS,
    LIVE_ALERT_EXPANDED
}
