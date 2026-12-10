package com.nous.customtabs

import android.app.Application
import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import androidx.core.net.toUri

private val Context.orbitDataStore by preferencesDataStore(name = "nous_orbit_preferences")

class AppContainer(context: Context) {
    val context: Context = context.applicationContext
    val preferences = PreferencesRepository(this.context.orbitDataStore)
    val browsers = BrowserRepository(this.context)
    val sessions = TabSessions(this.context)
    val pendingChoice = PendingChoice()
    val pendingHost = PendingChoice()
    internal val linkEngine = OrbitLinkEngine(this.context.packageName, object : LinkTargets {
        override suspend fun browsers(raw: String) = this@AppContainer.browsers.candidatesFor(raw.toUri())
        override suspend fun nativeAvailable(raw: String, pkg: String) = this@AppContainer.browsers.canOpenExternal(pkg, raw.toUri(), TabPresentation.NATIVE)
        override suspend fun hasNative(raw: String) = this@AppContainer.browsers.nativeAppsFor(raw.toUri()).isNotEmpty()
    })
}

class NousApplication : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}
