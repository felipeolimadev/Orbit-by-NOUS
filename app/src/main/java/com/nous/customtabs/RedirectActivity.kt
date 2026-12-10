package com.nous.customtabs

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Build
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

internal sealed interface DispatchResult {
    data class Open(val targetPackage: String, val uri: Uri, val preferences: OrbitPreferences, val mode: TabPresentation, val browser: Boolean = false) : DispatchResult
    data class Ask(val uri: Uri, val preferences: OrbitPreferences, val mode: TabPresentation = TabPresentation.FULL, val preferredProvider: String? = null, val download: Boolean = false) : DispatchResult
    data object Invalid : DispatchResult
    data object NoProvider : DispatchResult
}

class RedirectActivity : ComponentActivity() {
    private val container get() = (application as NousApplication).container
    private var request: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleIntent(intent)
    }
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private suspend fun resolve(incoming: Intent?): DispatchResult {
        val uri = incoming?.data ?: return DispatchResult.Invalid
        if (incoming.action != Intent.ACTION_VIEW || !uri.isHierarchical || !WebUrlPolicy.isValid(uri.toString())) return DispatchResult.Invalid
        val preferences = container.preferences.snapshot()
        val download = preferences.downloadMode != DownloadMode.OFF && DownloadPolicy.likely(uri.toString())
        val finalUri = if (!download && preferences.stripTrackingParams) UrlCleaner.clean(uri) else uri
        val rule = RoutingPolicy.match(finalUri.toString(), preferences.rules)
        val candidates = container.browsers.candidatesFor(finalUri)
        val mode = RoutingPolicy.presentation(preferences.presentation, rule)
        if (mode == TabPresentation.NATIVE) {
            val target = rule?.provider
            if (target != null && container.browsers.canOpenExternal(target, finalUri, mode)) return DispatchResult.Open(target, finalUri, preferences, mode)
            val fallback = RoutingPolicy.nativeFallback(preferences.selectedBrowserPackage, candidates, preferences.allowRuleFallback)
            if (fallback != null) {
                if (download && preferences.downloadMode == DownloadMode.ASK) return DispatchResult.Ask(finalUri, preferences, TabPresentation.FULL, fallback, download = true)
                return DispatchResult.Open(fallback, finalUri, preferences, TabPresentation.FULL, browser = download)
            }
            return DispatchResult.Ask(finalUri, preferences, mode)
        }
        if (candidates.isEmpty() && container.browsers.nativeAppsFor(finalUri).isEmpty()) return DispatchResult.NoProvider
        val target = RoutingPolicy.chooseProvider(packageName, preferences.selectedBrowserPackage, rule, candidates, preferences.allowRuleFallback)
        if (download && candidates.isNotEmpty()) {
            if (preferences.downloadMode == DownloadMode.ASK || mode == TabPresentation.ASK || target == null)
                return DispatchResult.Ask(finalUri, preferences, mode, target, download = true)
            return DispatchResult.Open(target, finalUri, preferences, mode, browser = true)
        }
        if (mode == TabPresentation.ASK || target == null) return DispatchResult.Ask(finalUri, preferences, mode, target)
        return DispatchResult.Open(target, finalUri, preferences, mode)
    }

    private fun handleIntent(incoming: Intent?) {
        container.pendingChoice.clear()
        request?.cancel() // Newest link wins; no durable pending queue or URL logging.
        request = lifecycleScope.launch {
            try {
                when (val result = resolve(incoming)) {
                    DispatchResult.Invalid -> notifyFailure(R.string.invalid_web_link)
                    DispatchResult.NoProvider -> {
                        notifyFailure(R.string.select_browser_prompt)
                        startActivity(Intent(this@RedirectActivity, MainActivity::class.java))
                    }
                    is DispatchResult.Open -> launchTab(result)
                    is DispatchResult.Ask -> {
                        val token = container.pendingChoice.offer(LinkChoice(result.uri, result.preferences, result.mode, result.preferredProvider, result.download))
                        startActivity(Intent(this@RedirectActivity, LinkChooserActivity::class.java).putExtra(LinkChooserActivity.TOKEN, token))
                    }
                }
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (_: Exception) { notifyFailure(R.string.redirect_failed) }
            finishWithAnimation()
        }
    }

    private suspend fun launchTab(result: DispatchResult.Open) {
        val opened = if (result.browser) TabLauncher.openBrowser(this, container, result.targetPackage, result.uri)
            else TabLauncher.open(this, container, result.targetPackage, result.uri, result.preferences, result.mode)
        if (!opened)
            notifyFailure(R.string.redirect_failed)
    }
    private fun notifyFailure(message: Int) = Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    private fun finishWithAnimation() {
        finish()
        if (Build.VERSION.SDK_INT >= 34) overrideActivityTransition(OVERRIDE_TRANSITION_CLOSE, 0, 0)
        else @Suppress("DEPRECATION") overridePendingTransition(0, 0)
    }
}
