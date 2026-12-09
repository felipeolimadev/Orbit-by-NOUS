package com.nous.customtabs

import android.app.Application

/**
 * Application class for NOUS-Orbit.
 * Currently minimal; can be extended for dependency injection (Hilt) or
 * global initialization if needed in the future.
 */
class NousApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Initialize any global components here if needed
    }
}
