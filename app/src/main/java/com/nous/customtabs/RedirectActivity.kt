package com.nous.customtabs

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.browser.customtabs.CustomTabsIntent
import androidx.lifecycle.ProcessLifecycleOwner

/**
 * Invisible trampoline activity that intercepts http/https VIEW intents
 * and opens them in a Chrome Custom Tab using the user's selected browser.
 *
 * Attributes (from AndroidManifest.xml):
 * - android:theme="@android:style/Theme.Translucent.NoTitleBar"
 * - android:excludeFromRecents="true"
 * - android:noHistory="true"
 * - android:taskAffinity=""
 * - android:launchMode="singleInstance"
 */
class RedirectActivity : Activity() {

    private lateinit var prefsRepository: PreferencesRepository
    private lateinit var browserRepository: BrowserRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        prefsRepository = PreferencesRepository(this)
        browserRepository = BrowserRepository(this)

        handleIntent(intent)
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        intent?.let { handleIntent(it) }
    }

    private fun handleIntent(intent: Intent?) {
        val uri = intent?.data
        if (uri == null || !isHttpScheme(uri)) {
            finishWithAnimation()
            return
        }

        // Read preferences synchronously for fast path
        val selectedPackage = prefsRepository.getSelectedBrowserPackageSync()
        val targetPackage = resolveTargetPackage(selectedPackage)

        if (targetPackage == null) {
            // No browser available, launch MainActivity to prompt user
            launchMainActivityWithToast()
            finishWithAnimation()
            return
        }

        // Hard guard: never allow targeting ourselves
        if (targetPackage == packageName) {
            launchMainActivityWithToast()
            finishWithAnimation()
            return
        }

        val finalUri = if (prefsRepository.getStripTrackingParamsSync()) {
            UrlCleaner.clean(uri)
        } else {
            uri
        }

        launchCustomTab(targetPackage, finalUri)
    }

    private fun isHttpScheme(uri: Uri): Boolean {
        val scheme = uri.scheme?.lowercase()
        return scheme == "http" || scheme == "https"
    }

    private fun resolveTargetPackage(selectedPackage: String?): String? {
        // If user has a selection, verify it's still available
        if (!selectedPackage.isNullOrEmpty()) {
            val isAvailable = browserRepository.isBrowserAvailable(selectedPackage!!).blockingFirst()
            if (isAvailable && selectedPackage != packageName) {
                return selectedPackage
            }
        }

        // Fallback: first available Custom Tabs browser
        val firstCustomTabsBrowser = browserRepository.getFirstCustomTabsBrowser().blockingFirst()
        return firstCustomTabsBrowser?.packageName
    }

    private fun launchCustomTab(targetPackage: String, uri: Uri) {
        val builder = CustomTabsIntent.Builder()

        // Apply user preferences
        builder.setShowTitle(prefsRepository.getShowTitleSync())
        builder.setUrlBarHidingEnabled(prefsRepository.getUrlBarHidingSync())

        val colorScheme = prefsRepository.getColorSchemeSync()
        when (colorScheme) {
            PreferencesRepository.ColorScheme.LIGHT -> builder.setColorScheme(CustomTabsIntent.COLOR_SCHEME_LIGHT)
            PreferencesRepository.ColorScheme.DARK -> builder.setColorScheme(CustomTabsIntent.COLOR_SCHEME_DARK)
            else -> builder.setColorScheme(CustomTabsIntent.COLOR_SCHEME_SYSTEM)
        }

        if (prefsRepository.getShareStateSync()) {
            builder.setShareState(CustomTabsIntent.SHARE_STATE_ON)
        } else {
            builder.setShareState(CustomTabsIntent.SHARE_STATE_OFF)
        }

        val customTabsIntent = builder.build()
        customTabsIntent.intent.setPackage(targetPackage)

        try {
            customTabsIntent.launchUrl(this, uri)
        } catch (e: ActivityNotFoundException) {
            // Fallback: plain ACTION_VIEW intent
            launchPlainViewIntent(targetPackage, uri)
        } finally {
            finishWithAnimation()
        }
    }

    private fun launchPlainViewIntent(targetPackage: String, uri: Uri) {
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            setPackage(targetPackage)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        }
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            // Last resort: no package restriction
            val fallbackIntent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            }
            startActivity(fallbackIntent)
        }
    }

    private fun launchMainActivityWithToast() {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            putExtra("show_browser_selection_prompt", true)
        }
        startActivity(intent)

        Toast.makeText(
            this,
            getString(R.string.select_browser_prompt),
            Toast.LENGTH_LONG
        ).show()
    }

    private fun finishWithAnimation() {
        finish()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) { // API 34+
            overrideActivityTransition(0, 0)
        } else {
            overridePendingTransition(0, 0)
        }
    }

    companion object {
        /**
         * Checks if this activity is currently in the foreground.
         * Used to avoid launching Custom Tabs when app is backgrounded.
         */
        fun isInForeground(context: Context): Boolean {
            return ProcessLifecycleOwner.get().lifecycle.currentState.isAtLeast(
                androidx.lifecycle.Lifecycle.State.STARTED
            )
        }
    }
}
