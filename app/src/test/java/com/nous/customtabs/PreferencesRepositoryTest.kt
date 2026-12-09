package com.nous.customtabs

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.Rule
import org.junit.rules.TemporaryFolder

class PreferencesRepositoryTest {
    @get:Rule val directory = TemporaryFolder()

    @Test fun defaultsAndUpdatesShareOneSnapshot() = runBlocking {
        val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        try {
            val file = directory.root.resolve("orbit.preferences_pb")
            val store = PreferenceDataStoreFactory.create(scope = scope) { file }
            val repository = PreferencesRepository(store)
            assertEquals(OrbitPreferences(), repository.snapshot())
            repository.setSelectedBrowserPackage("browser.example")
            repository.setColorScheme(PreferencesRepository.ColorScheme.DARK)
            repository.setShowTitle(false)
            repository.setStripTrackingParams(true)
            assertEquals(OrbitPreferences("browser.example", PreferencesRepository.ColorScheme.DARK, false, true, true, true), repository.snapshot())
            repository.setSelectedBrowserPackage(null)
            assertEquals(null, repository.snapshot().selectedBrowserPackage)
        } finally { scope.cancel() }
    }
}
