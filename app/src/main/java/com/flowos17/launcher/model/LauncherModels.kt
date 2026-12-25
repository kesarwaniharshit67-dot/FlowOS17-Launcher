package com.flowos17.launcher.model

import android.graphics.Bitmap
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

enum class PerformanceTier(
    val displayName: String,
    val description: String,
    val enableRealBlur: Boolean,
    val enableContourGlow: Boolean,
    val enableTouchLight: Boolean,
    val enableParticles: Boolean,
    val maxBlurRadiusDp: Float,
    val targetIconCacheMb: Int
) {
    AUTO(
        displayName = "Auto Optimize",
        description = "Detects RAM, GPU & refresh rate automatically",
        enableRealBlur = true,
        enableContourGlow = true,
        enableTouchLight = true,
        enableParticles = true,
        maxBlurRadiusDp = 24f,
        targetIconCacheMb = 24
    ),
    FLAGSHIP(
        displayName = "Liquid Acrylic Ultra",
        description = "Full GPU progressive blur, AGSL contour glow & 120–144Hz springs",
        enableRealBlur = true,
        enableContourGlow = true,
        enableTouchLight = true,
        enableParticles = true,
        maxBlurRadiusDp = 28f,
        targetIconCacheMb = 36
    ),
    BALANCED(
        displayName = "Luminous Balanced",
        description = "Lightweight frosted glass, soft glow, −30% GPU load",
        enableRealBlur = false,
        enableContourGlow = true,
        enableTouchLight = true,
        enableParticles = true,
        maxBlurRadiusDp = 14f,
        targetIconCacheMb = 18
    ),
    FEATHER(
        displayName = "Fluid Feather Lite",
        description = "Zero offscreen blur, ultra-low RAM for budget & older phones",
        enableRealBlur = false,
        enableContourGlow = false,
        enableTouchLight = true,
        enableParticles = false,
        maxBlurRadiusDp = 0f,
        targetIconCacheMb = 10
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
    MINIMAL_SOFT("Luminous Soft")
}

enum class WeatherTheme(val label: String) {
    MOUNTAIN_SUN("Mountain Sun"),
    MONSOON_RAIN("Rain Drops"),
    ALPINE_SNOW("Alpine Snow"),
    NIGHT_AURORA("Night Aurora"),
    MIST_FOG("Misty Valley")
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
    LARGE_2X2
}

enum class LiveAlertType {
    MUSIC,
    CHARGING,
    TIMER,
    TRAIN_PNR,
    DELIVERY,
    CALL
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
    val iconSizeDp: Float = 56f,
    val hideIconNames: Boolean = false,
    val iconShape: IconShapeStyle = IconShapeStyle.SQUIRCLE,
    val contourGlowEnabled: Boolean = true,
    val progressiveBlurEnabled: Boolean = true,
    val liveAlertsEnabled: Boolean = true,
    val animationSpeed: Float = 1.0f,
    val clockStyle: LivingClockStyle = LivingClockStyle.TALL_GLASS,
    val clockScale: Float = 1.0f,
    val weatherTheme: WeatherTheme = WeatherTheme.MOUNTAIN_SUN,
    val notificationLayout: NotificationLayout = NotificationLayout.STACK,
    val showCategoriesInDrawer: Boolean = true,
    val autoAddNewApps: Boolean = true,
    val lockLayout: Boolean = false,
    val darkMode: Boolean = true,
    val appLockEnabled: Boolean = false,
    val appLockPin: String = "1700",
    val clockOffsetX: Float = 0f,
    val clockOffsetY: Float = 0f,
    val showClockWidget: Boolean = true,
    val showMindSuggestWidget: Boolean = true,
    val showWeatherWidget: Boolean = true,
    val showEngineWidget: Boolean = false
)

@Immutable
data class DeviceMetrics(
    val totalRamMb: Int,
    val availableRamMb: Int,
    val cpuCores: Int,
    val refreshRateHz: Float,
    val apiLevel: Int,
    val isLowRamDevice: Boolean,
    val resolvedTier: PerformanceTier
)

enum class ActiveOverlay {
    NONE,
    LOCK_SCREEN,
    APP_DRAWER,
    CONTROL_CENTER,
    NOTIFICATION_CENTER,
    SHELF,
    SETTINGS,
    HOME_EDITOR,
    LIVE_ALERT_EXPANDED,
    FOLDER_EXPANDED
}
