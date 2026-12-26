package com.flowos17.launcher.engine

import android.app.ActivityManager
import android.content.Context
import android.graphics.Bitmap
import android.hardware.display.DisplayManager
import android.os.Build
import android.util.LruCache
import android.view.Display
import androidx.compose.ui.graphics.Color
import com.flowos17.launcher.model.AppCategory
import com.flowos17.launcher.model.DeviceMetrics
import com.flowos17.launcher.model.PerformanceTier
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.roundToInt

/**
 * ColorOS 17 Laminar Flow Engine:
 * - Profiles RAM, CPU cores, refresh rate, and API level to select the optimal rendering tier
 * - Manages an auto-trimming LRU icon bitmap cache for instant zero-jank drawer & home scroll
 * - Tracks frame rate stability and provides predictive app categorization
 */
class LaminarFlowEngine(private val context: Context) {

    private val _deviceMetrics = MutableStateFlow(profileDevice(PerformanceTier.AUTO))
    val deviceMetrics: StateFlow<DeviceMetrics> = _deviceMetrics.asStateFlow()

    private val _liveFps = MutableStateFlow(60f)
    val liveFps: StateFlow<Float> = _liveFps.asStateFlow()

    private var iconCache: LruCache<String, Bitmap>

    init {
        val cacheKb = (_deviceMetrics.value.resolvedTier.targetIconCacheMb * 1024).coerceAtLeast(8192)
        iconCache = object : LruCache<String, Bitmap>(cacheKb) {
            override fun sizeOf(key: String, value: Bitmap): Int {
                return (value.byteCount / 1024).coerceAtLeast(1)
            }
        }
    }

    fun profileDevice(requestedTier: PerformanceTier): DeviceMetrics {
        val metrics = try {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            val memInfo = ActivityManager.MemoryInfo()
            am?.getMemoryInfo(memInfo)

            val totalRamMb = (memInfo.totalMem / (1024L * 1024L)).toInt().coerceAtLeast(2048)
            val availRamMb = (memInfo.availMem / (1024L * 1024L)).toInt().coerceAtLeast(512)
            val cpuCores = Runtime.getRuntime().availableProcessors().coerceAtLeast(1)
            val isLowRam = am?.isLowRamDevice ?: false
            val apiLevel = Build.VERSION.SDK_INT

            val refreshRate = try {
                val dm = context.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
                val display = dm?.getDisplay(Display.DEFAULT_DISPLAY)
                display?.mode?.refreshRate ?: 60f
            } catch (_: Throwable) {
                60f
            }

            val resolved = if (requestedTier != PerformanceTier.AUTO) {
                requestedTier
            } else {
                when {
                    isLowRam || totalRamMb < 4500 || apiLevel < Build.VERSION_CODES.Q -> PerformanceTier.FEATHER
                    totalRamMb >= 7500 && cpuCores >= 8 && apiLevel >= Build.VERSION_CODES.S -> PerformanceTier.FLAGSHIP
                    else -> PerformanceTier.BALANCED
                }
            }

            DeviceMetrics(
                totalRamMb = totalRamMb,
                availableRamMb = availRamMb,
                cpuCores = cpuCores,
                refreshRateHz = refreshRate,
                apiLevel = apiLevel,
                isLowRamDevice = isLowRam,
                resolvedTier = resolved
            )
        } catch (_: Throwable) {
            DeviceMetrics(
                totalRamMb = 4096,
                availableRamMb = 1536,
                cpuCores = 4,
                refreshRateHz = 60f,
                apiLevel = Build.VERSION.SDK_INT,
                isLowRamDevice = false,
                resolvedTier = if (requestedTier == PerformanceTier.AUTO) PerformanceTier.BALANCED else requestedTier
            )
        }
        _deviceMetrics.value = metrics
        return metrics
    }

    fun refreshRamStats(requestedTier: PerformanceTier) {
        profileDevice(requestedTier)
    }

    fun getCachedIcon(key: String): Bitmap? = iconCache.get(key)

    fun putCachedIcon(key: String, bitmap: Bitmap) {
        iconCache.put(key, bitmap)
    }

    fun cacheUsagePercent(): Int {
        val max = iconCache.maxSize().coerceAtLeast(1)
        return ((iconCache.size().toFloat() / max.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
    }

    fun updateFpsSample(fps: Float) {
        val current = _liveFps.value
        _liveFps.value = (current * 0.78f + fps.coerceIn(1f, 165f) * 0.22f)
    }

    fun trimMemory(level: Int) {
        when {
            level >= android.content.ComponentCallbacks2.TRIM_MEMORY_COMPLETE -> {
                iconCache.evictAll()
            }
            level >= android.content.ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN -> {
                iconCache.trimToSize(iconCache.maxSize() / 2)
            }
            level >= android.content.ComponentCallbacks2.TRIM_MEMORY_BACKGROUND -> {
                iconCache.trimToSize((iconCache.maxSize() * 3) / 4)
            }
        }
    }

    companion object {
        fun classifyApp(packageName: String, label: String): AppCategory {
            val key = "${packageName.lowercase()} ${label.lowercase()}"
            return when {
                key.containsAny("whatsapp", "telegram", "signal", "messages", "dialer", "phone", "contacts", "mail", "gmail", "meet", "zoom") ->
                    AppCategory.COMMUNICATION
                key.containsAny("instagram", "facebook", "twitter", "x.", "snapchat", "reddit", "threads", "linkedin", "sharechat", "moj") ->
                    AppCategory.SOCIAL
                key.containsAny("youtube", "spotify", "netflix", "music", "video", "gallery", "photos", "camera", "hotstar", "prime", "jio", "vlc") ->
                    AppCategory.MEDIA
                key.containsAny("game", "bgmi", "pubg", "cod", "freefire", "minecraft", "roblox", "chess", "genshin", "clash", "ludo") ->
                    AppCategory.GAMES
                key.containsAny("pay", "bank", "gpay", "phonepe", "paytm", "upi", "wallet", "cred", "groww", "zerodha", "finance") ->
                    AppCategory.FINANCE
                key.containsAny("docs", "notes", "keep", "notion", "calendar", "sheets", "slides", "drive", "pdf", "office", "slack", "tasks") ->
                    AppCategory.PRODUCTIVITY
                key.containsAny("settings", "play store", "vending", "clock", "system", "security", "manager", "update") ->
                    AppCategory.SYSTEM
                else -> AppCategory.TOOLS
            }
        }

        fun accentForPackage(packageName: String): Color {
            val palette = listOf(
                Color(0xFF28D5A8), // Luminous Mint
                Color(0xFF4C9AFF), // Sky Azure
                Color(0xFFFF7A59), // Coral Flare
                Color(0xFFA77BFF), // Aurora Violet
                Color(0xFFFFC845), // Sun Amber
                Color(0xFF26D0CE), // Aqua Pulse
                Color(0xFFFF5C8D), // Rose Quartz
                Color(0xFF5CE1E6)  // Cyan Ice
            )
            val hash = packageName.hashCode().let { if (it < 0) -it else it }
            return palette[hash % palette.size]
        }

        private fun String.containsAny(vararg needles: String): Boolean =
            needles.any { this.contains(it) }
    }
}
