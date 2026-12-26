package com.flowos17.launcher.engine

import android.app.ActivityManager
import android.content.ComponentCallbacks2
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
 * Laminar Flow Engine v2:
 * - Auto-detects 2GB/<=3GB RAM entry-level phones and enables Hyper-Lite RGB_565 + Baked 9KB glass
 * - Reports real JVM heap usage, free RAM, low-memory threshold, and Game-Ready RAM score
 * - Aggressively trims LRU icon cache on trimMemory() or Game Mode boost
 */
class LaminarFlowEngine(private val context: Context) {

    private val _deviceMetrics = MutableStateFlow(profileDevice(PerformanceTier.AUTO))
    val deviceMetrics: StateFlow<DeviceMetrics> = _deviceMetrics.asStateFlow()

    private val _liveFps = MutableStateFlow(60f)
    val liveFps: StateFlow<Float> = _liveFps.asStateFlow()

    private var iconCache: LruCache<String, Bitmap>

    init {
        val cacheKb = (_deviceMetrics.value.resolvedTier.targetIconCacheMb * 1024).coerceAtLeast(4096)
        iconCache = object : LruCache<String, Bitmap>(cacheKb) {
            override fun sizeOf(key: String, value: Bitmap): Int {
                return (value.byteCount / 1024).coerceAtLeast(1)
            }
        }
    }

    fun profileDevice(requestedTier: PerformanceTier): DeviceMetrics {
        val rt = Runtime.getRuntime()
        val heapUsedMb = ((rt.totalMemory() - rt.freeMemory()) / (1024L * 1024L)).toInt().coerceAtLeast(1)
        val heapMaxMb = (rt.maxMemory() / (1024L * 1024L)).toInt().coerceAtLeast(64)

        val metrics = try {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            val memInfo = ActivityManager.MemoryInfo()
            am?.getMemoryInfo(memInfo)

            val totalRamMb = (memInfo.totalMem / (1024L * 1024L)).toInt().coerceAtLeast(1536)
            val availRamMb = (memInfo.availMem / (1024L * 1024L)).toInt().coerceAtLeast(128)
            val cpuCores = rt.availableProcessors().coerceAtLeast(1)
            val isLowRam = am?.isLowRamDevice ?: (totalRamMb <= 3072)
            val isLowMemoryState = memInfo.lowMemory
            val apiLevel = Build.VERSION.SDK_INT

            val refreshRate = try {
                val dm = context.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
                val display = dm?.getDisplay(Display.DEFAULT_DISPLAY)
                display?.mode?.refreshRate ?: 60f
            } catch (_: Throwable) {
                60f
            }

            // Aggressive low-RAM auto-routing so <=2.5GB/3GB Android 10+ devices stay silky smooth
            val resolved = if (requestedTier != PerformanceTier.AUTO) {
                requestedTier
            } else {
                when {
                    isLowRam || totalRamMb <= 3200 || isLowMemoryState -> PerformanceTier.FEATHER
                    totalRamMb >= 7500 && cpuCores >= 8 && apiLevel >= Build.VERSION_CODES.S -> PerformanceTier.FLAGSHIP
                    else -> PerformanceTier.BALANCED
                }
            }

            val availRatio = (availRamMb.toFloat() / totalRamMb.toFloat()).coerceIn(0f, 1f)
            val heapRatio = (heapUsedMb.toFloat() / heapMaxMb.toFloat()).coerceIn(0f, 1f)
            val score = ((availRatio * 75f) + ((1f - heapRatio) * 25f) - (if (isLowMemoryState) 25f else 0f))
                .roundToInt().coerceIn(10, 99)

            DeviceMetrics(
                totalRamMb = totalRamMb,
                availableRamMb = availRamMb,
                appHeapUsedMb = heapUsedMb,
                appHeapMaxMb = heapMaxMb,
                cpuCores = cpuCores,
                refreshRateHz = refreshRate,
                apiLevel = apiLevel,
                isLowRamDevice = isLowRam,
                isLowMemoryState = isLowMemoryState,
                ramReadyScore = score,
                resolvedTier = resolved
            )
        } catch (_: Throwable) {
            DeviceMetrics(
                totalRamMb = 2048,
                availableRamMb = 768,
                appHeapUsedMb = heapUsedMb,
                appHeapMaxMb = heapMaxMb,
                cpuCores = 4,
                refreshRateHz = 60f,
                apiLevel = Build.VERSION.SDK_INT,
                isLowRamDevice = true,
                isLowMemoryState = false,
                ramReadyScore = 72,
                resolvedTier = if (requestedTier == PerformanceTier.AUTO) PerformanceTier.FEATHER else requestedTier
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

    fun cacheSizeKb(): Int = iconCache.size().coerceAtLeast(0)

    fun cacheUsagePercent(): Int {
        val max = iconCache.maxSize().coerceAtLeast(1)
        return ((iconCache.size().toFloat() / max.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
    }

    fun updateFpsSample(fps: Float) {
        val current = _liveFps.value
        _liveFps.value = (current * 0.80f + fps.coerceIn(1f, 165f) * 0.20f)
    }

    fun aggressiveGameBoostTrim() {
        iconCache.trimToSize((iconCache.maxSize() / 4).coerceAtLeast(512))
        BakedBlurEngine.clear()
        System.gc()
    }

    fun trimMemory(level: Int) {
        when {
            level >= ComponentCallbacks2.TRIM_MEMORY_BACKGROUND -> {
                iconCache.trimToSize((iconCache.maxSize() / 2).coerceAtLeast(1024))
                BakedBlurEngine.clear()
            }
            level >= ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN -> {
                iconCache.trimToSize((iconCache.maxSize() * 3) / 4)
            }
        }
    }

    companion object {
        fun classifyApp(packageName: String, label: String, isSystemGameFlag: Boolean = false): AppCategory {
            if (isSystemGameFlag) return AppCategory.GAMES
            val key = "${packageName.lowercase()} ${label.lowercase()}"
            return when {
                key.containsAny("game", "bgmi", "pubg", "cod", "freefire", "free fire", "minecraft", "roblox", "chess", "genshin", "clash", "ludo", "candy", "subway", "asphalt", "ea.", "garena", "supercell", "honkai", "valorant", "stumble", "fifa", "efootball") ->
                    AppCategory.GAMES
                key.containsAny("whatsapp", "telegram", "signal", "messages", "dialer", "phone", "contacts", "mail", "gmail", "meet", "zoom") ->
                    AppCategory.COMMUNICATION
                key.containsAny("instagram", "facebook", "twitter", "x.", "snapchat", "reddit", "threads", "linkedin", "sharechat", "moj") ->
                    AppCategory.SOCIAL
                key.containsAny("youtube", "spotify", "netflix", "music", "video", "gallery", "photos", "camera", "hotstar", "prime", "jio", "vlc") ->
                    AppCategory.MEDIA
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
                Color(0xFF28D5A8),
                Color(0xFF4C9AFF),
                Color(0xFFFF7A59),
                Color(0xFF8B5CF6),
                Color(0xFFFFC845),
                Color(0xFF26D0CE),
                Color(0xFFF43F5E),
                Color(0xFF5CE1E6)
            )
            val hash = packageName.hashCode().let { if (it < 0) -it else it }
            return palette[hash % palette.size]
        }

        private fun String.containsAny(vararg needles: String): Boolean =
            needles.any { this.contains(it) }
    }
}
