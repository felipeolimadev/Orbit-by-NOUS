package com.nous.customtabs

import android.app.Application
import android.content.Context
import androidx.datastore.preferences.preferencesDataStore

private val Context.orbitDataStore by preferencesDataStore(name = "nous_orbit_preferences")

class AppContainer(context: Context) {
    val context: Context = context.applicationContext
    val preferences = PreferencesRepository(this.context.orbitDataStore)
    val browsers = BrowserRepository(this.context)
    val sessions = TabSessions(this.context)
    val pendingChoice = PendingChoice()
}

class NousApplication : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}
