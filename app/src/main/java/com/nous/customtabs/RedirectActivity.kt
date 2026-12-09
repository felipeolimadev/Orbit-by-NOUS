package com.nous.customtabs

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Build
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.browser.customtabs.CustomTabsIntent
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

internal sealed interface DispatchResult {
    data class Open(val targetPackage: String, val uri: Uri, val preferences: OrbitPreferences) : DispatchResult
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
        val finalUri = if (preferences.stripTrackingParams) UrlCleaner.clean(uri) else uri
        val target = container.browsers.targetFor(preferences.selectedBrowserPackage, finalUri) ?: return DispatchResult.NoProvider
        return DispatchResult.Open(target, finalUri, preferences)
    }

    private fun handleIntent(incoming: Intent?) {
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
                }
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (_: Exception) { notifyFailure(R.string.redirect_failed) }
            finishWithAnimation()
        }
    }

    private fun launchTab(result: DispatchResult.Open) {
        if (result.targetPackage == packageName || result.targetPackage.isBlank()) {
            notifyFailure(R.string.redirect_failed)
            return
        }
        val prefs = result.preferences
        val tab = CustomTabsIntent.Builder()
            .setShowTitle(prefs.showTitle)
            .setUrlBarHidingEnabled(prefs.urlBarHiding)
            .setColorScheme(when (prefs.colorScheme) {
                PreferencesRepository.ColorScheme.LIGHT -> CustomTabsIntent.COLOR_SCHEME_LIGHT
                PreferencesRepository.ColorScheme.DARK -> CustomTabsIntent.COLOR_SCHEME_DARK
                PreferencesRepository.ColorScheme.SYSTEM -> CustomTabsIntent.COLOR_SCHEME_SYSTEM
            })
            .setShareState(if (prefs.shareState) CustomTabsIntent.SHARE_STATE_ON else CustomTabsIntent.SHARE_STATE_OFF)
            .build()
        // Fresh intent: never copy untrusted extras, selectors, ClipData or grants.
        tab.intent.setPackage(result.targetPackage)
        tab.intent.addCategory(Intent.CATEGORY_BROWSABLE)
        try { tab.launchUrl(this, result.uri) }
        catch (_: ActivityNotFoundException) { notifyFailure(R.string.redirect_failed) }
        catch (_: SecurityException) { notifyFailure(R.string.redirect_failed) }
    }
    private fun notifyFailure(message: Int) = Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    private fun finishWithAnimation() {
        finish()
        if (Build.VERSION.SDK_INT >= 34) overrideActivityTransition(OVERRIDE_TRANSITION_CLOSE, 0, 0)
        else @Suppress("DEPRECATION") overridePendingTransition(0, 0)
    }
}
