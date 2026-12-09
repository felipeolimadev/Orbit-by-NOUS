package com.nous.customtabs

import android.app.role.RoleManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OrbitUiState(
    val browsers: List<BrowserRepository.BrowserInfo> = emptyList(),
    val preferences: OrbitPreferences = OrbitPreferences(),
    val preferencesReady: Boolean = false,
    val isLoadingBrowsers: Boolean = true,
    val isDefaultBrowser: Boolean = false,
    val isCheckingDefaultBrowser: Boolean = true,
    val preferencesError: Boolean = false,
    val browserError: Boolean = false,
    val roleError: Boolean = false,
    val writeError: Boolean = false
) {
    val hasBrowserSelection get() = preferencesReady && browsers.any { it.packageName == preferences.selectedBrowserPackage }
    val hasError get() = preferencesError || browserError || roleError || writeError
}

class MainViewModel(private val container: AppContainer) : ViewModel() {
    private val mutableState = MutableStateFlow(OrbitUiState())
    val uiState: StateFlow<OrbitUiState> = mutableState.asStateFlow()
    private var preferenceJob: Job? = null
    private var browserJob: Job? = null
    init { observePreferences() }

    private fun observePreferences() {
        preferenceJob?.cancel()
        preferenceJob = viewModelScope.launch {
            mutableState.update { it.copy(preferencesError = false, preferencesReady = false) }
            try {
                container.preferences.preferences.collect { p -> mutableState.update { it.copy(preferences = p, preferencesReady = true) } }
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { mutableState.update { it.copy(preferencesReady = false, preferencesError = true) } }
        }
    }
    fun loadBrowsers() {
        if (browserJob?.isActive == true) return
        browserJob = viewModelScope.launch {
            mutableState.update { it.copy(isLoadingBrowsers = true, browserError = false) }
            try {
                val list = container.browsers.getBrowsers()
                mutableState.update { it.copy(browsers = list) }
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { mutableState.update { it.copy(browsers = emptyList(), browserError = true) } }
            finally { mutableState.update { it.copy(isLoadingBrowsers = false) } }
        }
    }
    fun recheckDefaultBrowser() {
        mutableState.update { it.copy(isCheckingDefaultBrowser = true, roleError = false) }
        try {
            val roles = container.context.getSystemService(RoleManager::class.java)
            val held = roles?.isRoleAvailable(RoleManager.ROLE_BROWSER) == true && roles.isRoleHeld(RoleManager.ROLE_BROWSER)
            mutableState.update { it.copy(isDefaultBrowser = held) }
        } catch (_: Exception) { mutableState.update { it.copy(roleError = true, isDefaultBrowser = false) } }
        finally { mutableState.update { it.copy(isCheckingDefaultBrowser = false) } }
    }
    fun retry() { observePreferences(); loadBrowsers(); recheckDefaultBrowser(); mutableState.update { it.copy(writeError = false) } }
    private fun write(action: suspend PreferencesRepository.() -> Unit) {
        if (!uiState.value.preferencesReady) return
        viewModelScope.launch {
            try { container.preferences.action(); mutableState.update { it.copy(writeError = false) } }
            catch (e: CancellationException) { throw e }
            catch (_: Exception) { mutableState.update { it.copy(writeError = true) } }
        }
    }
    fun selectBrowser(pkg: String) = write {
        if (container.browsers.isBrowserAvailable(pkg)) setSelectedBrowserPackage(pkg)
        else { loadBrowsers(); error("Provider unavailable") }
    }
    fun setColorScheme(value: PreferencesRepository.ColorScheme) = write { this.setColorScheme(value) }
    fun setShowTitle(value: Boolean) = write { this.setShowTitle(value) }
    fun setUrlBarHiding(value: Boolean) = write { this.setUrlBarHiding(value) }
    fun setShareState(value: Boolean) = write { this.setShareState(value) }
    fun setStripTrackingParams(value: Boolean) = write { this.setStripTrackingParams(value) }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass == MainViewModel::class.java)
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(container) as T
        }
    }
}
