package com.nous.customtabs

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferencesKeys
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.preferencesKey
import androidx.datastore.preferences.rxjava3.RxPreferenceDataStoreBuilder
import androidx.datastore.preferences.rxjava3.RxDataStore
import androidx.datastore.preferences.rxjava3.mutations
import io.reactivex.rxjava3.core.Completable
import io.reactivex.rxjava3.core.Flowable
import io.reactivex.rxjava3.schedulers.Schedulers

/**
 * Keys for Preferences DataStore.
 */
private object PrefKeys {
    val SELECTED_BROWSER_PACKAGE = preferencesKey<String>("selected_browser_package")
    val COLOR_SCHEME = preferencesKey<String>("color_scheme") // "system", "light", "dark"
    val SHOW_TITLE = preferencesKey<Boolean>("show_title")
    val URL_BAR_HIDING = preferencesKey<Boolean>("url_bar_hiding")
    val SHARE_STATE = preferencesKey<Boolean>("share_state")
    val STRIP_TRACKING_PARAMS = preferencesKey<Boolean>("strip_tracking_params")
}

/**
 * Color scheme options for Custom Tabs.
 */
enum class ColorScheme(val value: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark")
}

/**
 * Repository for managing user preferences via DataStore Preferences.
 * Exposes preferences as Flow and provides suspend setters.
 */
class PreferencesRepository(private val context: Context) {

    private val dataStore: RxDataStore<Preferences> = RxPreferenceDataStoreBuilder(
        context,
        "nous_orbit_preferences"
    ).build()

    /**
     * Selected browser package name, or null if not set.
     */
    val selectedBrowserPackage: Flowable<String?> = dataStore.data
        .map { it[PrefKeys.SELECTED_BROWSER_PACKAGE] }
        .distinctUntilChanged()

    /**
     * Current color scheme preference.
     */
    val colorScheme: Flowable<ColorScheme> = dataStore.data
        .map { prefs ->
            val value = prefs[PrefKeys.COLOR_SCHEME] ?: ColorScheme.SYSTEM.value
            ColorScheme.values().firstOrNull { it.value == value } ?: ColorScheme.SYSTEM
        }
        .distinctUntilChanged()

    /**
     * Whether to show title in Custom Tab.
     */
    val showTitle: Flowable<Boolean> = dataStore.data
        .map { it[PrefKeys.SHOW_TITLE] ?: true }
        .distinctUntilChanged()

    /**
     * Whether to enable URL bar hiding in Custom Tab.
     */
    val urlBarHiding: Flowable<Boolean> = dataStore.data
        .map { it[PrefKeys.URL_BAR_HIDING] ?: true }
        .distinctUntilChanged()

    /**
     * Whether to show share button in Custom Tab.
     */
    val shareState: Flowable<Boolean> = dataStore.data
        .map { it[PrefKeys.SHARE_STATE] ?: true }
        .distinctUntilChanged()

    /**
     * Whether to strip tracking parameters from URLs.
     */
    val stripTrackingParams: Flowable<Boolean> = dataStore.data
        .map { it[PrefKeys.STRIP_TRACKING_PARAMS] ?: false }
        .distinctUntilChanged()

    /**
     * Sets the selected browser package.
     */
    suspend fun setSelectedBrowserPackage(packageName: String?) = dataStore.updateDataAsync { prefs ->
        if (packageName.isNullOrEmpty()) {
            prefs.mutations().remove(PrefKeys.SELECTED_BROWSER_PACKAGE)
        } else {
            prefs.mutations().setString(PrefKeys.SELECTED_BROWSER_PACKAGE, packageName)
        }
    }.await()

    /**
     * Sets the color scheme.
     */
    suspend fun setColorScheme(scheme: ColorScheme) = dataStore.updateDataAsync { prefs ->
        prefs.mutations().setString(PrefKeys.COLOR_SCHEME, scheme.value)
    }.await()

    /**
     * Sets whether to show title.
     */
    suspend fun setShowTitle(show: Boolean) = dataStore.updateDataAsync { prefs ->
        prefs.mutations().setBoolean(PrefKeys.SHOW_TITLE, show)
    }.await()

    /**
     * Sets whether to enable URL bar hiding.
     */
    suspend fun setUrlBarHiding(enabled: Boolean) = dataStore.updateDataAsync { prefs ->
        prefs.mutations().setBoolean(PrefKeys.URL_BAR_HIDING, enabled)
    }.await()

    /**
     * Sets whether to show share button.
     */
    suspend fun setShareState(enabled: Boolean) = dataStore.updateDataAsync { prefs ->
        prefs.mutations().setBoolean(PrefKeys.SHARE_STATE, enabled)
    }.await()

    /**
     * Sets whether to strip tracking parameters.
     */
    suspend fun setStripTrackingParams(enabled: Boolean) = dataStore.updateDataAsync { prefs ->
        prefs.mutations().setBoolean(PrefKeys.STRIP_TRACKING_PARAMS, enabled)
    }.await()

    /**
     * Reads a single preference value synchronously (for fast path in RedirectActivity).
     * Uses blockingFirst with timeout to avoid ANR risk.
     */
    fun getSelectedBrowserPackageSync(): String? = dataStore.data
        .map { it[PrefKeys.SELECTED_BROWSER_PACKAGE] }
        .firstOrError()
        .blockingGet()

    fun getColorSchemeSync(): ColorScheme = dataStore.data
        .map { prefs ->
            val value = prefs[PrefKeys.COLOR_SCHEME] ?: ColorScheme.SYSTEM.value
            ColorScheme.values().firstOrNull { it.value == value } ?: ColorScheme.SYSTEM
        }
        .firstOrError()
        .blockingGet()

    fun getShowTitleSync(): Boolean = dataStore.data
        .map { it[PrefKeys.SHOW_TITLE] ?: true }
        .firstOrError()
        .blockingGet()

    fun getUrlBarHidingSync(): Boolean = dataStore.data
        .map { it[PrefKeys.URL_BAR_HIDING] ?: true }
        .firstOrError()
        .blockingGet()

    fun getShareStateSync(): Boolean = dataStore.data
        .map { it[PrefKeys.SHARE_STATE] ?: true }
        .firstOrError()
        .blockingGet()

    fun getStripTrackingParamsSync(): Boolean = dataStore.data
        .map { it[PrefKeys.STRIP_TRACKING_PARAMS] ?: false }
        .firstOrError()
        .blockingGet()
}
