package com.nous.customtabs

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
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

    @Test fun scrollExpansionDefaultsOnAndPersistsThroughUpdatesAndRestore() = runBlocking {
        val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        try {
            val store = PreferenceDataStoreFactory.create(scope = scope) { directory.root.resolve("scroll.preferences_pb") }
            val repo = PreferencesRepository(store)
            assertEquals(true, repo.snapshot().expandOnScroll)
            repo.setExpandOnScroll(false)
            repo.setPresentation(TabPresentation.ADAPTIVE)
            assertEquals(false, PreferencesRepository(store).snapshot().expandOnScroll)
            repo.restore(OrbitPreferences(expandOnScroll = true))
            assertEquals(true, repo.snapshot().expandOnScroll)
            repo.restore(OrbitPreferences(expandOnScroll = false))
            assertEquals(false, repo.snapshot().expandOnScroll)
        } finally { scope.cancel() }
    }

    @Test fun legacyGlobalPresentationIsReadAsAdaptive() = runBlocking {
        val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        try {
            val store = PreferenceDataStoreFactory.create(scope = scope) { directory.root.resolve("legacy.preferences_pb") }
            val repo = PreferencesRepository(store)
            for (legacy in listOf("BOTTOM", "SIDE", "HOST")) {
                store.edit { it[stringPreferencesKey("tab_presentation")] = legacy }
                assertEquals(TabPresentation.ADAPTIVE, repo.snapshot().presentation)
            }
            repo.setPresentation(TabPresentation.FULL)
            assertEquals(TabPresentation.FULL, repo.snapshot().presentation)
        } finally { scope.cancel() }
    }

    @Test fun legacyBrowserAndCopyBarMigrateToUnifiedActions() = runBlocking {
        val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        try {
            val store = PreferenceDataStoreFactory.create(scope = scope) { directory.root.resolve("dock.preferences_pb") }
            val repo = PreferencesRepository(store)
            store.edit {
                it[stringPreferencesKey("tab_presentation")] = "BROWSER"
                it[androidx.datastore.preferences.core.booleanPreferencesKey("secondary_toolbar")] = true
            }
            assertEquals(TabPresentation.FULL, repo.snapshot().presentation)
            assertEquals(true, repo.snapshot().actions)
            repo.setActions(false)
            assertEquals(false, repo.snapshot().actions)
            assertEquals(false, repo.snapshot().secondaryToolbar)
            repo.setActions(true)
            assertEquals(true, repo.snapshot().secondaryToolbar)
        } finally { scope.cancel() }
    }
}
