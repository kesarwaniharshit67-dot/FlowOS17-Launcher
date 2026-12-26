package com.flowos17.launcher

import android.app.Application
import android.content.ComponentCallbacks2
import android.content.Intent
import android.os.Build
import android.os.Process
import android.util.Log
import com.flowos17.launcher.engine.BakedBlurEngine
import com.flowos17.launcher.engine.LaminarFlowEngine
import kotlin.system.exitProcess

class FlowOSApplication : Application() {

    lateinit var laminarEngine: LaminarFlowEngine
        private set

    override fun onCreate() {
        super.onCreate()
        installCrashHandler()
        laminarEngine = LaminarFlowEngine(applicationContext)
    }

    private fun installCrashHandler() {
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            try {
                val report = buildString {
                    appendLine("Device: ${Build.MANUFACTURER} ${Build.MODEL}")
                    appendLine("Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
                    appendLine("Thread: ${thread.name}")
                    appendLine("App: FlowOS 17 v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
                    appendLine()
                    appendLine(Log.getStackTraceString(throwable))
                }
                val intent = Intent(this, CrashActivity::class.java).apply {
                    putExtra(CrashActivity.EXTRA_REPORT, report)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                startActivity(intent)
                Process.killProcess(Process.myPid())
                exitProcess(10)
            } catch (_: Throwable) {
                previous?.uncaughtException(thread, throwable)
            }
        }
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (::laminarEngine.isInitialized) {
            laminarEngine.trimMemory(level)
        }
    }

    override fun onLowMemory() {
        super.onLowMemory()
        if (::laminarEngine.isInitialized) {
            laminarEngine.trimMemory(ComponentCallbacks2.TRIM_MEMORY_BACKGROUND)
        }
        BakedBlurEngine.clear()
    }
}
