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
    val sessionStatus = container.sessions.status
    init { observePreferences() }

    private fun observePreferences() {
        preferenceJob?.cancel()
        preferenceJob = viewModelScope.launch {
            mutableState.update { it.copy(preferencesError = false, preferencesReady = false) }
            try {
                container.preferences.preferences.collect { p ->
                    mutableState.update { it.copy(preferences = p, preferencesReady = true) }
                    if (p.warmup) p.selectedBrowserPackage?.takeIf { pkg -> uiState.value.browsers.any { it.packageName == pkg } }?.let { container.sessions.warm(it) }
                    if (!p.warmup && !p.actions && p.presentation == TabPresentation.FULL && p.rules.none { it.presentation == TabPresentation.ADAPTIVE }) container.sessions.clear()
                }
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
                val prefs = uiState.value.preferences
                if (prefs.warmup) prefs.selectedBrowserPackage?.takeIf { pkg -> list.any { it.packageName == pkg } }?.let { container.sessions.warm(it) }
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
    private fun write(onComplete: (Boolean) -> Unit = {}, action: suspend PreferencesRepository.() -> Unit) {
        if (!uiState.value.preferencesReady) { onComplete(false); return }
        viewModelScope.launch {
            val saved = try { container.preferences.action(); mutableState.update { it.copy(writeError = false) }; true }
            catch (e: CancellationException) { throw e }
            catch (_: Exception) { mutableState.update { it.copy(writeError = true) }; false }
            onComplete(saved)
        }
    }
    fun selectBrowser(pkg: String) = write {
        if (container.browsers.isBrowserAvailable(pkg)) {
            setSelectedBrowserPackage(pkg)
            if (snapshot().warmup) container.sessions.warm(pkg)
        }
        else { loadBrowsers(); error("Provider unavailable") }
    }
    fun setColorScheme(value: PreferencesRepository.ColorScheme) = write { this.setColorScheme(value) }
    fun setShowTitle(value: Boolean) = write { this.setShowTitle(value) }
    fun setUrlBarHiding(value: Boolean) = write { this.setUrlBarHiding(value) }
    fun setShareState(value: Boolean) = write { this.setShareState(value) }
    fun setStripTrackingParams(value: Boolean) = write { this.setStripTrackingParams(value) }

    fun setWarmup(value: Boolean) = write { this.setWarmup(value); if (value) snapshot().selectedBrowserPackage?.let { if (container.browsers.isBrowserAvailable(it)) container.sessions.warm(it) } }
    fun setPresentation(value: TabPresentation) = write { this.setPresentation(value) }
    fun setExpandOnScroll(value: Boolean) = write { this.setExpandOnScroll(value) }
    fun setAnimations(value: Boolean) = write { this.setAnimations(value) }
    fun setDownloadMode(value: DownloadMode) = write { this.setDownloadMode(value) }
    fun setActions(value: Boolean) = write { this.setActions(value) }
    fun setToolbar(value: Boolean) = write { setSecondaryToolbar(value) }
    fun finishOnboarding() = write { this.finishOnboarding() }
    fun restoreBackup(p: OrbitPreferences, onComplete: (Boolean) -> Unit) = recover(onComplete) { restore(p) }
    fun resetCorruptRules(onComplete: (Boolean) -> Unit) = recover(onComplete) { resetRules() }
    private fun recover(onComplete: (Boolean) -> Unit, action: suspend PreferencesRepository.() -> Unit) {
        viewModelScope.launch {
            val success = try { container.preferences.action(); observePreferences(); true }
            catch (e: CancellationException) { throw e }
            catch (_: Exception) { mutableState.update { it.copy(writeError = true) }; false }
            onComplete(success)
        }
    }
    fun setRuleFallback(value: Boolean) = write { this.setRuleFallback(value) }
    fun saveRule(rule: DomainRule, acceptOverlap: Boolean = false, preferFirst: Boolean = false, onComplete: (Boolean) -> Unit = {}) = write(onComplete) {
        val normalized = requireNotNull(RoutingPolicy.normalize(rule))
        require(normalized.provider != container.context.packageName)
        editRules { existing -> RoutingPolicy.upsert(existing, normalized, acceptOverlap, preferFirst) }
    }
    internal fun savePreset(preset: SitePreset, mode: TabPresentation, provider: String?, onComplete: (Boolean) -> Unit) = write(onComplete) {
        if (mode == TabPresentation.NATIVE) require(container.browsers.appsForPreset(preset).any { it.packageName == provider })
        editRules { existing -> SitePresets.append(existing, preset, mode, provider, preset.hosts.map { java.util.UUID.randomUUID().toString() }) }
    }
    fun removeRule(id: String) = write { editRules { rules -> rules.filterNot { it.id == id } } }
    fun toggleRule(id: String, enabled: Boolean) = write { editRules { rules -> rules.map { if (it.id == id) it.copy(enabled = enabled) else it } } }
    fun moveRule(id: String, offset: Int) = write {
        editRules { rules ->
            val index = rules.indexOfFirst { it.id == id }
            val target = index + offset
            if (index < 0 || target !in rules.indices) rules else rules.toMutableList().apply { add(target, removeAt(index)) }
        }
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass == MainViewModel::class.java)
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(container) as T
        }
    }
}
