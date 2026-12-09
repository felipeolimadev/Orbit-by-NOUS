package com.nous.customtabs

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

data class OrbitPreferences(
    val selectedBrowserPackage: String? = null,
    val colorScheme: PreferencesRepository.ColorScheme = PreferencesRepository.ColorScheme.SYSTEM,
    val showTitle: Boolean = true,
    val urlBarHiding: Boolean = true,
    val shareState: Boolean = true,
    val stripTrackingParams: Boolean = false
)

class PreferencesRepository(private val dataStore: DataStore<Preferences>) {
    enum class ColorScheme(val value: String) { SYSTEM("system"), LIGHT("light"), DARK("dark") }
    private object Keys {
        val browser = stringPreferencesKey("selected_browser_package")
        val color = stringPreferencesKey("color_scheme")
        val title = booleanPreferencesKey("show_title")
        val hiding = booleanPreferencesKey("url_bar_hiding")
        val share = booleanPreferencesKey("share_state")
        val strip = booleanPreferencesKey("strip_tracking_params")
    }
    val preferences: Flow<OrbitPreferences> = dataStore.data.map { p ->
        OrbitPreferences(p[Keys.browser], ColorScheme.values().firstOrNull { it.value == p[Keys.color] } ?: ColorScheme.SYSTEM,
            p[Keys.title] ?: true, p[Keys.hiding] ?: true, p[Keys.share] ?: true, p[Keys.strip] ?: false)
    }.distinctUntilChanged()
    suspend fun snapshot(): OrbitPreferences = preferences.first()
    suspend fun setSelectedBrowserPackage(value: String?) { dataStore.edit { if (value.isNullOrBlank()) it.remove(Keys.browser) else it[Keys.browser] = value } }
    suspend fun setColorScheme(value: ColorScheme) { dataStore.edit { it[Keys.color] = value.value } }
    suspend fun setShowTitle(value: Boolean) { dataStore.edit { it[Keys.title] = value } }
    suspend fun setUrlBarHiding(value: Boolean) { dataStore.edit { it[Keys.hiding] = value } }
    suspend fun setShareState(value: Boolean) { dataStore.edit { it[Keys.share] = value } }
    suspend fun setStripTrackingParams(value: Boolean) { dataStore.edit { it[Keys.strip] = value } }
}
