package com.nous.customtabs

import android.content.Context
import android.content.pm.PackageManager
import androidx.datastore.preferences.core.PreferencesKeys
import androidx.datastore.preferences.core.preferencesKey
import androidx.datastore.preferences.rxjava3.RxPreferenceDataStoreBuilder
import androidx.datastore.preferences.rxjava3.RxDataStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.reactivex.rxjava3.core.Flowable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * ViewModel for MainActivity settings screen.
 * Exposes UI state via StateFlow and handles user actions.
 */
class MainViewModel(
    private val context: Context,
    private val browserRepository: BrowserRepository = BrowserRepository(context),
    private val prefsRepository: PreferencesRepository = PreferencesRepository(context)
) : ViewModel() {

    // Browser list state
    private val _browsers = MutableStateFlow<List<BrowserRepository.BrowserInfo>>(emptyList())
    val browsers: StateFlow<List<BrowserRepository.BrowserInfo>> = _browsers
    private val _isLoadingBrowsers = MutableStateFlow(true)
    val isLoadingBrowsers: StateFlow<Boolean> = _isLoadingBrowsers

    // Default browser role state
    private val _isDefaultBrowser = MutableStateFlow(false)
    val isDefaultBrowser: StateFlow<Boolean> = _isDefaultBrowser
    private val _isCheckingDefaultBrowser = MutableStateFlow(true)
    val isCheckingDefaultBrowser: StateFlow<Boolean> = _isCheckingDefaultBrowser

    // Selected browser package
    val selectedBrowserPackage: StateFlow<String?> = prefsRepository.selectedBrowserPackage
        .toFlow()
        .map { it }
        .distinctUntilChanged()
        .stateIn(viewModelScope, started = SharingStarted.WhileSubscribed(), initialValue = null)

    // Preferences
    val colorScheme: StateFlow<PreferencesRepository.ColorScheme> = prefsRepository.colorScheme
        .toFlow()
        .map { it }
        .distinctUntilChanged()
        .stateIn(viewModelScope, started = SharingStarted.WhileSubscribed(), initialValue = PreferencesRepository.ColorScheme.SYSTEM)

    val showTitle: StateFlow<Boolean> = prefsRepository.showTitle
        .toFlow()
        .map { it }
        .distinctUntilChanged()
        .stateIn(viewModelScope, started = SharingStarted.WhileSubscribed(), initialValue = true)

    val urlBarHiding: StateFlow<Boolean> = prefsRepository.urlBarHiding
        .toFlow()
        .map { it }
        .distinctUntilChanged()
        .stateIn(viewModelScope, started = SharingStarted.WhileSubscribed(), initialValue = true)

    val shareState: StateFlow<Boolean> = prefsRepository.shareState
        .toFlow()
        .map { it }
        .distinctUntilChanged()
        .stateIn(viewModelScope, started = SharingStarted.WhileSubscribed(), initialValue = true)

    val stripTrackingParams: StateFlow<Boolean> = prefsRepository.stripTrackingParams
        .toFlow()
        .map { it }
        .distinctUntilChanged()
        .stateIn(viewModelScope, started = SharingStarted.WhileSubscribed(), initialValue = false)

    // Derived state
    val hasBrowserSelection: StateFlow<Boolean> = selectedBrowserPackage.map { !it.isNullOrEmpty() }

    init {
        loadBrowsers()
        checkDefaultBrowserRole()
    }

    /** Load browsers from repository */
    fun loadBrowsers() {
        viewModelScope.launch {
            _isLoadingBrowsers.value = true
            try {
                val list = browserRepository.getBrowsers()
                _browsers.value = list
                
                // Handle stale selection (auto-fallback to first browser)
                val currentSelection = prefsRepository.getSelectedBrowserPackageSync()
                if (!currentSelection.isNullOrEmpty()) {
                    val isAvailable = browserRepository.isBrowserAvailable(currentSelection!!).blockingFirst()
                    if (!isAvailable) {
                        val firstBrowser = list.firstOrNull()
                        if (firstBrowser != null) {
                            selectBrowser(firstBrowser.packageName)
                        } else {
                            prefsRepository.setSelectedBrowserPackage(null)
                        }
                    }
                }
            } finally {
                _isLoadingBrowsers.value = false
            }
        }
    }

    /** Check if this app holds the default browser role */
    fun checkDefaultBrowserRole() {
        viewModelScope.launch {
            _isCheckingDefaultBrowser.value = true
            try {
                val roleManager = context.getSystemService(Context.ROLE_SERVICE) as? android.app.role.RoleManager
                val isHeld = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                    roleManager?.isRoleHeld(PackageManager.ROLE_BROWSER) == true
                } else {
                    // Fallback for API 26-29: check if we can resolve browser intent
                    val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(https://example.com)).apply {
                        addCategory(android.content.Intent.CATEGORY_BROWSABLE)
                    }
                    val resolveInfo = context.packageManager.resolveActivity(intent, PackageManager.MATCH_ALL)
                    resolveInfo?.activityInfo?.packageName == context.packageName
                }
                _isDefaultBrowser.value = isHeld
            } finally {
                _isCheckingDefaultBrowser.value = false
            }
        }
    }

    /** Re-check default browser role (called after role request) */
    fun recheckDefaultBrowser() {
        checkDefaultBrowserRole()
    }

    /** Select a browser and persist to DataStore */
    fun selectBrowser(packageName: String) {
        viewModelScope.launch {
            prefsRepository.setSelectedBrowserPackage(packageName)
        }
    }

    /** Set color scheme preference */
    fun setColorScheme(scheme: PreferencesRepository.ColorScheme) {
        viewModelScope.launch {
            prefsRepository.setColorScheme(scheme)
        }
    }

    /** Set show title preference */
    fun setShowTitle(show: Boolean) {
        viewModelScope.launch {
            prefsRepository.setShowTitle(show)
        }
    }

    /** Set URL bar hiding preference */
    fun setUrlBarHiding(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepository.setUrlBarHiding(enabled)
        }
    }

    /** Set share state preference */
    fun setShareState(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepository.setShareState(enabled)
        }
    }

    /** Set strip tracking params preference */
    fun setStripTrackingParams(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepository.setStripTrackingParams(enabled)
        }
    }
}

// Extension to convert RxJava Flowable to Kotlin Flow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.SharingStarted

@Suppress(UNUSED_PARAMETER)
private fun <T> Flowable<T>.toFlow(): kotlinx.coroutines.flow.Flow<T> = kotlinx.coroutines.flow.channelFlow {
    val subscription = this@toFlow.subscribe(
        { send(it) },
        { close(it) },
        { close() }
    )
    awaitClose { subscription.dispose() }
}
