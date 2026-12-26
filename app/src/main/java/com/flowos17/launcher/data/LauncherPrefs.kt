package com.flowos17.launcher.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.flowos17.launcher.model.GameModeProfile
import com.flowos17.launcher.model.IconShapeStyle
import com.flowos17.launcher.model.LauncherSettings
import com.flowos17.launcher.model.LivingClockStyle
import com.flowos17.launcher.model.NotificationLayout
import com.flowos17.launcher.model.PerformanceTier
import com.flowos17.launcher.model.WeatherTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.flowPrefs by preferencesDataStore(name = "flowos17_prefs")

class LauncherPrefs(private val context: Context) {

    private object Keys {
        val TIER = stringPreferencesKey("performance_tier")
        val USE_SYS_WP = booleanPreferencesKey("use_system_wallpaper")
        val GRID_COLS = intPreferencesKey("grid_cols")
        val ICON_SIZE = floatPreferencesKey("icon_size")
        val HIDE_LABELS = booleanPreferencesKey("hide_labels")
        val ICON_SHAPE = stringPreferencesKey("icon_shape")
        val MONO_ICONS = booleanPreferencesKey("mono_icons")
        val CONTOUR_GLOW = booleanPreferencesKey("contour_glow")
        val PROGRESSIVE_BLUR = booleanPreferencesKey("progressive_blur")
        val BAKED_GLASS = booleanPreferencesKey("baked_glass")
        val GLASS_OPACITY = floatPreferencesKey("glass_opacity")
        val BLUR_RADIUS = intPreferencesKey("blur_radius")
        val ACCENT_HEX = longPreferencesKey("accent_hex")
        val LIVE_ALERTS = booleanPreferencesKey("live_alerts")
        val ANIM_SPEED = floatPreferencesKey("anim_speed")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val CLOCK_STYLE = stringPreferencesKey("clock_style")
        val CLOCK_SCALE = floatPreferencesKey("clock_scale")
        val WEATHER_THEME = stringPreferencesKey("weather_theme")
        val ACTIVE_PRESET = stringPreferencesKey("active_preset")
        val NOTIF_LAYOUT = stringPreferencesKey("notif_layout")
        val SHOW_CATEGORIES = booleanPreferencesKey("show_categories")
        val LOCK_LAYOUT = booleanPreferencesKey("lock_layout")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val APP_LOCK = booleanPreferencesKey("app_lock")
        val VAULT_PIN_HASH = stringPreferencesKey("vault_pin_hash")
        val HIDDEN_APPS = stringSetPreferencesKey("hidden_apps")
        val PINNED_GAMES = stringSetPreferencesKey("pinned_games")
        val CLOCK_OX = floatPreferencesKey("clock_offset_x")
        val CLOCK_OY = floatPreferencesKey("clock_offset_y")
        val W_CLOCK = booleanPreferencesKey("widget_clock")
        val W_MIND = booleanPreferencesKey("widget_mind")
        val W_WEATHER = booleanPreferencesKey("widget_weather")
        val W_ENGINE = booleanPreferencesKey("widget_engine")
        val GAME_PROFILE = stringPreferencesKey("game_profile")
        val GAME_BOOST_COUNT = intPreferencesKey("game_boost_count")
    }

    val settingsFlow: Flow<LauncherSettings> = context.flowPrefs.data.map { p ->
        LauncherSettings(
            performanceTier = p[Keys.TIER]?.let { runCatching { PerformanceTier.valueOf(it) }.getOrNull() } ?: PerformanceTier.AUTO,
            useSystemWallpaper = p[Keys.USE_SYS_WP] ?: false,
            gridColumns = (p[Keys.GRID_COLS] ?: 4).coerceIn(4, 5),
            iconSizeDp = (p[Keys.ICON_SIZE] ?: 54f).coerceIn(44f, 68f),
            hideIconNames = p[Keys.HIDE_LABELS] ?: false,
            iconShape = p[Keys.ICON_SHAPE]?.let { runCatching { IconShapeStyle.valueOf(it) }.getOrNull() } ?: IconShapeStyle.SQUIRCLE,
            monochromeIcons = p[Keys.MONO_ICONS] ?: false,
            contourGlowEnabled = p[Keys.CONTOUR_GLOW] ?: true,
            progressiveBlurEnabled = p[Keys.PROGRESSIVE_BLUR] ?: true,
            bakedGlassEnabled = p[Keys.BAKED_GLASS] ?: true,
            glassOpacity = (p[Keys.GLASS_OPACITY] ?: 0.46f).coerceIn(0.22f, 0.85f),
            blurRadius = (p[Keys.BLUR_RADIUS] ?: 5).coerceIn(2, 8),
            accentColorHex = p[Keys.ACCENT_HEX] ?: 0xFF28D5A8L,
            liveAlertsEnabled = p[Keys.LIVE_ALERTS] ?: true,
            animationSpeed = (p[Keys.ANIM_SPEED] ?: 1.0f).coerceIn(0.6f, 1.5f),
            reducedMotion = p[Keys.REDUCED_MOTION] ?: false,
            clockStyle = p[Keys.CLOCK_STYLE]?.let { runCatching { LivingClockStyle.valueOf(it) }.getOrNull() } ?: LivingClockStyle.TALL_GLASS,
            clockScale = (p[Keys.CLOCK_SCALE] ?: 1.0f).coerceIn(0.75f, 1.25f),
            weatherTheme = p[Keys.WEATHER_THEME]?.let { runCatching { WeatherTheme.valueOf(it) }.getOrNull() } ?: WeatherTheme.MOUNTAIN_SUN,
            activePresetId = p[Keys.ACTIVE_PRESET] ?: "emerald",
            notificationLayout = p[Keys.NOTIF_LAYOUT]?.let { runCatching { NotificationLayout.valueOf(it) }.getOrNull() } ?: NotificationLayout.STACK,
            showCategoriesInDrawer = p[Keys.SHOW_CATEGORIES] ?: true,
            lockLayout = p[Keys.LOCK_LAYOUT] ?: false,
            darkMode = p[Keys.DARK_MODE] ?: true,
            appLockEnabled = (p[Keys.APP_LOCK] ?: false) && !(p[Keys.VAULT_PIN_HASH].isNullOrBlank()),
            vaultPinHash = p[Keys.VAULT_PIN_HASH] ?: "",
            clockOffsetX = (p[Keys.CLOCK_OX] ?: 0f).coerceIn(-120f, 120f),
            clockOffsetY = (p[Keys.CLOCK_OY] ?: 0f).coerceIn(-60f, 220f),
            showClockWidget = p[Keys.W_CLOCK] ?: true,
            showMindSuggestWidget = p[Keys.W_MIND] ?: true,
            showWeatherWidget = p[Keys.W_WEATHER] ?: true,
            showEngineWidget = p[Keys.W_ENGINE] ?: false,
            gameModeProfile = p[Keys.GAME_PROFILE]?.let { runCatching { GameModeProfile.valueOf(it) }.getOrNull() } ?: GameModeProfile.ULTRA_BOOST,
            gameBoostCount = p[Keys.GAME_BOOST_COUNT] ?: 0
        )
    }

    val hiddenAppsFlow: Flow<Set<String>> = context.flowPrefs.data.map { it[Keys.HIDDEN_APPS] ?: emptySet() }
    val pinnedGamesFlow: Flow<Set<String>> = context.flowPrefs.data.map { it[Keys.PINNED_GAMES] ?: emptySet() }

    suspend fun saveSettings(settings: LauncherSettings) {
        context.flowPrefs.edit { p ->
            p[Keys.TIER] = settings.performanceTier.name
            p[Keys.USE_SYS_WP] = settings.useSystemWallpaper
            p[Keys.GRID_COLS] = settings.gridColumns
            p[Keys.ICON_SIZE] = settings.iconSizeDp
            p[Keys.HIDE_LABELS] = settings.hideIconNames
            p[Keys.ICON_SHAPE] = settings.iconShape.name
            p[Keys.MONO_ICONS] = settings.monochromeIcons
            p[Keys.CONTOUR_GLOW] = settings.contourGlowEnabled
            p[Keys.PROGRESSIVE_BLUR] = settings.progressiveBlurEnabled
            p[Keys.BAKED_GLASS] = settings.bakedGlassEnabled
            p[Keys.GLASS_OPACITY] = settings.glassOpacity
            p[Keys.BLUR_RADIUS] = settings.blurRadius
            p[Keys.ACCENT_HEX] = settings.accentColorHex
            p[Keys.LIVE_ALERTS] = settings.liveAlertsEnabled
            p[Keys.ANIM_SPEED] = settings.animationSpeed
            p[Keys.REDUCED_MOTION] = settings.reducedMotion
            p[Keys.CLOCK_STYLE] = settings.clockStyle.name
            p[Keys.CLOCK_SCALE] = settings.clockScale
            p[Keys.WEATHER_THEME] = settings.weatherTheme.name
            p[Keys.ACTIVE_PRESET] = settings.activePresetId
            p[Keys.NOTIF_LAYOUT] = settings.notificationLayout.name
            p[Keys.SHOW_CATEGORIES] = settings.showCategoriesInDrawer
            p[Keys.LOCK_LAYOUT] = settings.lockLayout
            p[Keys.DARK_MODE] = settings.darkMode
            p[Keys.APP_LOCK] = settings.appLockEnabled && settings.vaultPinHash.isNotBlank()
            p[Keys.VAULT_PIN_HASH] = settings.vaultPinHash
            p[Keys.CLOCK_OX] = settings.clockOffsetX
            p[Keys.CLOCK_OY] = settings.clockOffsetY
            p[Keys.W_CLOCK] = settings.showClockWidget
            p[Keys.W_MIND] = settings.showMindSuggestWidget
            p[Keys.W_WEATHER] = settings.showWeatherWidget
            p[Keys.W_ENGINE] = settings.showEngineWidget
            p[Keys.GAME_PROFILE] = settings.gameModeProfile.name
            p[Keys.GAME_BOOST_COUNT] = settings.gameBoostCount
        }
    }

    suspend fun toggleHiddenApp(packageName: String) {
        context.flowPrefs.edit { p ->
            val current = p[Keys.HIDDEN_APPS]?.toMutableSet() ?: mutableSetOf()
            if (current.contains(packageName)) current.remove(packageName) else current.add(packageName)
            p[Keys.HIDDEN_APPS] = current
        }
    }

    suspend fun togglePinnedGame(packageName: String) {
        context.flowPrefs.edit { p ->
            val current = p[Keys.PINNED_GAMES]?.toMutableSet() ?: mutableSetOf()
            if (current.contains(packageName)) current.remove(packageName) else current.add(packageName)
            p[Keys.PINNED_GAMES] = current
        }
    }
}
