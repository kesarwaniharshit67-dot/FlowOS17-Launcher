package com.flowos17.launcher.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.net.Uri
import android.provider.Settings
import androidx.compose.ui.graphics.Color
import com.flowos17.launcher.engine.LaminarFlowEngine
import com.flowos17.launcher.model.AppCategory
import com.flowos17.launcher.model.AppInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AppRepository(
    private val context: Context,
    private val laminarEngine: LaminarFlowEngine
) {
    private val pm = context.packageManager

    suspend fun loadInstalledApps(
        hiddenPackages: Set<String> = emptySet(),
        pinnedGames: Set<String> = emptySet(),
        badgeCounts: Map<String, Int> = emptyMap(),
        launchCounts: Map<String, Int> = emptyMap()
    ): List<AppInfo> = withContext(Dispatchers.IO) {
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = try {
            pm.queryIntentActivities(intent, 0)
        } catch (_: Throwable) {
            emptyList()
        }

        val tier = laminarEngine.deviceMetrics.value.resolvedTier
        val targetPx = tier.iconSizePx
        val useRgb565 = tier.useRgb565Icons
        val myPkg = context.packageName

        val apps = resolveInfos
            .filter { it.activityInfo != null && it.activityInfo.packageName != myPkg }
            .distinctBy { "${it.activityInfo.packageName}/${it.activityInfo.name}" }
            .mapNotNull { info ->
                try {
                    val pkg = info.activityInfo.packageName
                    val act = info.activityInfo.name
                    val label = runCatching { info.loadLabel(pm).toString().trim() }
                        .getOrNull()
                        .takeUnless { it.isNullOrEmpty() } ?: pkg.substringAfterLast('.')
                    val isSysGame = info.activityInfo.applicationInfo?.category == ApplicationInfo.CATEGORY_GAME
                    val category = LaminarFlowEngine.classifyApp(pkg, label, isSysGame)
                    val isGame = category == AppCategory.GAMES || pinnedGames.contains(pkg)

                    val cacheKey = "$pkg/$act/${targetPx}_$useRgb565"
                    val cached = laminarEngine.getCachedIcon(cacheKey)
                    val iconBmp = cached?.takeIf { !it.isRecycled && it.width > 0 } ?: try {
                        val drawable = info.loadIcon(pm)
                        drawableToBitmap(drawable, targetPx, useRgb565).also {
                            laminarEngine.putCachedIcon(cacheKey, it)
                        }
                    } catch (_: Throwable) {
                        null
                    }

                    AppInfo(
                        packageName = pkg,
                        activityName = act,
                        label = label,
                        category = if (isGame) AppCategory.GAMES else category,
                        accentColor = LaminarFlowEngine.accentForPackage(pkg),
                        badgeCount = badgeCounts[pkg] ?: 0,
                        isHidden = hiddenPackages.contains(pkg),
                        isGame = isGame,
                        launchCount = launchCounts[pkg] ?: 0,
                        iconBitmap = iconBmp
                    )
                } catch (_: Throwable) {
                    null
                }
            }
            .sortedBy { it.label.lowercase() }

        if (apps.isNotEmpty()) apps else fallbackDemoApps(pinnedGames)
    }

    fun launchApp(app: AppInfo): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                component = ComponentName(app.packageName, app.activityName)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
            }
            context.startActivity(intent)
            true
        } catch (_: Throwable) {
            try {
                val fallback = pm.getLaunchIntentForPackage(app.packageName)
                if (fallback != null) {
                    fallback.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    context.startActivity(fallback)
                    true
                } else false
            } catch (_: Throwable) {
                false
            }
        }
    }

    fun openAppInfo(packageName: String) {
        runCatching {
            context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:$packageName")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            })
        }
    }

    fun requestUninstall(packageName: String) {
        runCatching {
            context.startActivity(Intent(Intent.ACTION_DELETE).apply {
                data = Uri.parse("package:$packageName")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            })
        }
    }

    fun openDefaultHomeChooser() {
        val ok = runCatching {
            context.startActivity(Intent(Settings.ACTION_HOME_SETTINGS).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            })
        }.isSuccess
        if (!ok) {
            runCatching {
                context.startActivity(Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_HOME)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                })
            }
        }
    }

    private fun drawableToBitmap(drawable: Drawable, sizePx: Int, useRgb565: Boolean): Bitmap {
        val config = if (useRgb565) Bitmap.Config.RGB_565 else Bitmap.Config.ARGB_8888
        val bmp = Bitmap.createBitmap(sizePx, sizePx, config)
        val canvas = Canvas(bmp)
        if (useRgb565) {
            canvas.drawColor(0xFF141B29.toInt())
        }
        drawable.setBounds(0, 0, sizePx, sizePx)
        drawable.draw(canvas)
        return bmp
    }

    companion object {
        fun fallbackDemoApps(pinnedGames: Set<String> = emptySet()): List<AppInfo> = listOf(
            AppInfo("com.coloros.phone", "Main", "Phone", AppCategory.COMMUNICATION, Color(0xFF2CE59B), badgeCount = 2),
            AppInfo("com.coloros.messages", "Main", "Messages", AppCategory.COMMUNICATION, Color(0xFF39A0FF), badgeCount = 5),
            AppInfo("com.coloros.camera", "Main", "Camera", AppCategory.MEDIA, Color(0xFF4C566A)),
            AppInfo("com.coloros.gallery", "Main", "Photos", AppCategory.MEDIA, Color(0xFFFF7A59)),
            AppInfo("com.spotify.music", "Main", "Spotify", AppCategory.MEDIA, Color(0xFF1DB954)),
            AppInfo("com.google.android.youtube", "Main", "YouTube", AppCategory.MEDIA, Color(0xFFFF3B30), badgeCount = 3),
            AppInfo("com.whatsapp", "Main", "WhatsApp", AppCategory.COMMUNICATION, Color(0xFF25D366), badgeCount = 7),
            AppInfo("com.instagram.android", "Main", "Instagram", AppCategory.SOCIAL, Color(0xFFE1306C), badgeCount = 4),
            AppInfo("com.coloros.browser", "Main", "Browser", AppCategory.TOOLS, Color(0xFF3B82F6)),
            AppInfo("com.coloros.notes", "Main", "Notes", AppCategory.PRODUCTIVITY, Color(0xFFFFC845)),
            AppInfo("com.coloros.files", "Main", "My Files", AppCategory.TOOLS, Color(0xFF5386E4)),
            AppInfo("com.coloros.calendar", "Main", "Calendar", AppCategory.PRODUCTIVITY, Color(0xFFFF5C8D)),
            AppInfo("com.coloros.clock", "Main", "Clock", AppCategory.SYSTEM, Color(0xFF7B61FF)),
            AppInfo("com.coloros.calculator", "Main", "Calculator", AppCategory.TOOLS, Color(0xFF26D0CE)),
            AppInfo("com.android.vending", "Main", "Play Store", AppCategory.SYSTEM, Color(0xFF34A853)),
            AppInfo("com.android.settings", "Main", "Settings", AppCategory.SYSTEM, Color(0xFF64748B)),
            AppInfo("com.phonepe.app", "Main", "PhonePe", AppCategory.FINANCE, Color(0xFF5F259F)),
            AppInfo("com.google.android.apps.maps", "Main", "Maps", AppCategory.TOOLS, Color(0xFF4285F4)),
            AppInfo("com.coloros.weather", "Main", "Weather", AppCategory.TOOLS, Color(0xFF38BDF8)),
            AppInfo("com.supercell.clashofclans", "Main", "Clash", AppCategory.GAMES, Color(0xFFFF9F1C), isGame = true),
            AppInfo("com.dts.freefireth", "Main", "Free Fire", AppCategory.GAMES, Color(0xFFF43F5E), isGame = true)
        ).map { if (pinnedGames.contains(it.packageName)) it.copy(isGame = true, category = AppCategory.GAMES) else it }
    }
}
