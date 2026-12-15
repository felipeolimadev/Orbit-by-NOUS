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
    val stripTrackingParams: Boolean = false,
    val warmup: Boolean = false,
    val presentation: TabPresentation = TabPresentation.FULL,
    val animations: Boolean = false,
    val actions: Boolean = false,
    val secondaryToolbar: Boolean = false,
    val allowRuleFallback: Boolean = false,
    val rules: List<DomainRule> = emptyList(),
    val onboardingDone: Boolean = false,
    val downloadMode: DownloadMode = DownloadMode.AUTO,
    val expandOnScroll: Boolean = true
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
        val warmup = booleanPreferencesKey("warmup")
        val presentation = stringPreferencesKey("tab_presentation")
        val animations = booleanPreferencesKey("tab_animations")
        val actions = booleanPreferencesKey("orbit_actions")
        val toolbar = booleanPreferencesKey("secondary_toolbar")
        val fallback = booleanPreferencesKey("rule_fallback")
        val rules = stringPreferencesKey("domain_rules_v1")
        val onboarding = booleanPreferencesKey("onboarding_done")
        val downloadMode = stringPreferencesKey("download_mode")
        val expandOnScroll = booleanPreferencesKey("expand_on_scroll")
    }
    val preferences: Flow<OrbitPreferences> = dataStore.data.map { p ->
        OrbitPreferences(p[Keys.browser], ColorScheme.values().firstOrNull { it.value == p[Keys.color] } ?: ColorScheme.SYSTEM,
            p[Keys.title] ?: true, p[Keys.hiding] ?: true, p[Keys.share] ?: true, p[Keys.strip] ?: false,
            p[Keys.warmup] ?: false, TabPresentation.fromStored(p[Keys.presentation])?.takeUnless { it == TabPresentation.DEFAULT || it == TabPresentation.NATIVE } ?: TabPresentation.FULL,
            p[Keys.animations] ?: false, (p[Keys.actions] ?: false) || (p[Keys.toolbar] ?: false), (p[Keys.actions] ?: false) || (p[Keys.toolbar] ?: false),
            p[Keys.fallback] ?: false, RuleStorage.decode(p[Keys.rules]), p[Keys.onboarding] ?: false, DownloadMode.fromStored(p[Keys.downloadMode]), p[Keys.expandOnScroll] ?: true)
    }.distinctUntilChanged()
    suspend fun snapshot(): OrbitPreferences = preferences.first()
    suspend fun setSelectedBrowserPackage(value: String?) { dataStore.edit { if (value.isNullOrBlank()) it.remove(Keys.browser) else it[Keys.browser] = value } }
    suspend fun setColorScheme(value: ColorScheme) { dataStore.edit { it[Keys.color] = value.value } }
    suspend fun setShowTitle(value: Boolean) { dataStore.edit { it[Keys.title] = value } }
    suspend fun setUrlBarHiding(value: Boolean) { dataStore.edit { it[Keys.hiding] = value } }
    suspend fun setShareState(value: Boolean) { dataStore.edit { it[Keys.share] = value } }
    suspend fun setStripTrackingParams(value: Boolean) { dataStore.edit { it[Keys.strip] = value } }
    suspend fun setWarmup(value: Boolean) { dataStore.edit { it[Keys.warmup] = value } }
    suspend fun setPresentation(value: TabPresentation) { require(value != TabPresentation.DEFAULT && value != TabPresentation.NATIVE); dataStore.edit { it[Keys.presentation] = value.name } }
    suspend fun setExpandOnScroll(value: Boolean) { dataStore.edit { it[Keys.expandOnScroll] = value } }
    suspend fun setAnimations(value: Boolean) { dataStore.edit { it[Keys.animations] = value } }
    suspend fun setActions(value: Boolean) { dataStore.edit { it[Keys.actions] = value; it[Keys.toolbar] = value } }
    suspend fun setSecondaryToolbar(value: Boolean) { dataStore.edit { it[Keys.toolbar] = value } }
    suspend fun setRuleFallback(value: Boolean) { dataStore.edit { it[Keys.fallback] = value } }
    suspend fun setDownloadMode(value: DownloadMode) { dataStore.edit { it[Keys.downloadMode] = value.name } }
    suspend fun finishOnboarding() { dataStore.edit { it[Keys.onboarding] = true } }
    suspend fun resetRules() { dataStore.edit { it.remove(Keys.rules) } }
    suspend fun restore(p: OrbitPreferences) {
        val rules = RuleStorage.encode(p.rules)
        require(p.presentation != TabPresentation.NATIVE && p.presentation != TabPresentation.DEFAULT)
        dataStore.edit {
            if (p.selectedBrowserPackage == null) it.remove(Keys.browser) else it[Keys.browser] = p.selectedBrowserPackage
            it[Keys.color] = p.colorScheme.value
            it[Keys.title] = p.showTitle; it[Keys.hiding] = p.urlBarHiding; it[Keys.share] = p.shareState
            it[Keys.strip] = p.stripTrackingParams; it[Keys.warmup] = p.warmup; it[Keys.presentation] = p.presentation.name
            it[Keys.animations] = p.animations; it[Keys.actions] = p.actions || p.secondaryToolbar; it[Keys.toolbar] = p.actions || p.secondaryToolbar
            it[Keys.fallback] = p.allowRuleFallback; it[Keys.rules] = rules; it[Keys.onboarding] = p.onboardingDone; it[Keys.downloadMode] = p.downloadMode.name
            it[Keys.expandOnScroll] = p.expandOnScroll
        }
    }
    suspend fun editRules(change: (List<DomainRule>) -> List<DomainRule>) {
        dataStore.edit { it[Keys.rules] = RuleStorage.encode(change(RuleStorage.decode(it[Keys.rules]))) }
    }
}
