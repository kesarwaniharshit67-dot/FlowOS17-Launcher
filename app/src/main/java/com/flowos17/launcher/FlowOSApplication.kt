package com.flowos17.launcher

import android.app.Application
import android.content.ComponentCallbacks2
import com.flowos17.launcher.engine.LaminarFlowEngine

class FlowOSApplication : Application() {

    lateinit var laminarEngine: LaminarFlowEngine
        private set

    override fun onCreate() {
        super.onCreate()
        laminarEngine = LaminarFlowEngine(applicationContext)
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
            laminarEngine.trimMemory(ComponentCallbacks2.TRIM_MEMORY_COMPLETE)
        }
    }
}
