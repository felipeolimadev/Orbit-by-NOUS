package com.nous.customtabs

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.lifecycleScope
import com.felipeserver.nous.designsystem.components.*
import com.felipeserver.nous.designsystem.foundation.NousSpacing
import com.felipeserver.nous.designsystem.foundation.NousTheme
import com.felipeserver.nous.designsystem.patterns.NousScreenHeader
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.CancellationException
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import com.nous.customtabs.ui.components.PresentationOptions
import com.felipeserver.nous.designsystem.components.NousSelectField

class LinkChooserActivity : ComponentActivity() {
    companion object { const val TOKEN = "choice_token" }
    private val container get() = (application as NousApplication).container
    private var token: String? = null
    override fun onDestroy() { if (isFinishing) container.pendingChoice.cancel(token); super.onDestroy() }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        token = intent.getStringExtra(TOKEN)
        val choice = container.pendingChoice.peek(token) ?: run { finish(); return }
        lifecycleScope.launch { delay(container.pendingChoice.remainingMillis(token)); if (!isFinishing) finish() }
        lifecycleScope.launch {
            val allowed = safely(emptyList()) { container.browsers.candidatesFor(choice.uri) }
            val providers = safely(emptyList()) { container.browsers.getBrowsers() }.filter { it.packageName in allowed }
            val nativeApps = if (choice.browserOnly) emptyList() else safely(emptyList()) { container.browsers.nativeAppsFor(choice.uri) }
            setContent {
                NousTheme {
                    var opening by remember { mutableStateOf(false) }
                    var browser by rememberSaveable { mutableStateOf(choice.download || choice.browserOnly) }
                    Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(NousSpacing.lg).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(NousSpacing.md)) {
                        NousScreenHeader(stringResource(R.string.action_open_with))
                        if (providers.isEmpty() && (browser || nativeApps.isEmpty())) Text(stringResource(R.string.empty_browsers))
                        var provider by rememberSaveable { mutableStateOf(choice.preferredProvider?.takeIf { pkg -> (providers + nativeApps).any { it.packageName == pkg } } ?: providers.singleOrNull()?.packageName) }
                        var mode by rememberSaveable { mutableStateOf(when { choice.presentation == TabPresentation.NATIVE && nativeApps.isNotEmpty() -> TabPresentation.NATIVE; choice.presentation == TabPresentation.ADAPTIVE -> TabPresentation.ADAPTIVE; choice.presentation == TabPresentation.HOST -> TabPresentation.HOST; providers.isEmpty() && nativeApps.isNotEmpty() -> TabPresentation.NATIVE; else -> TabPresentation.FULL }) }
                        val options = if (!browser && mode == TabPresentation.NATIVE) nativeApps else providers
                        val selectedProvider = provider?.takeIf { p -> options.any { it.packageName == p } } ?: options.singleOrNull()?.packageName
                        Text(stringResource(R.string.presentation_title))
                        if (choice.download || choice.browserOnly) {
                            Text(stringResource(if (choice.download) R.string.download_detected else R.string.open_in_browser))
                            if (!choice.browserOnly) {
                                NousButton(onClick = { browser = true; provider = null }, enabled = !opening, modifier = Modifier.fillMaxWidth(), style = if (browser) NousButtonStyle.Primary else NousButtonStyle.Secondary) { Text(stringResource(R.string.open_in_browser)) }
                                NousButton(onClick = { browser = false; provider = null }, enabled = !opening, modifier = Modifier.fillMaxWidth(), style = if (!browser) NousButtonStyle.Primary else NousButtonStyle.Secondary) { Text(stringResource(R.string.download_use_tab)) }
                            }
                        }
                        if (!browser) PresentationOptions(mode, { mode = it; provider = null }, enabled = !opening, ask = false, native = nativeApps.isNotEmpty())
                        Text(stringResource(R.string.target_app))
                        NousSelectField(stringResource(R.string.target_app), options.map { it.packageName to it.appName },
                            selectedProvider, { provider = it }, Modifier.fillMaxWidth(), !opening && options.isNotEmpty())
                        NousButton(onClick = {
                            val selected = selectedProvider ?: return@NousButton
                            if (opening) return@NousButton
                            opening = true
                            lifecycleScope.launch {
                                val valid = safely(false) { if (!browser && mode.external) container.browsers.canOpenExternal(selected, choice.uri, mode) else selected in container.browsers.candidatesFor(choice.uri) }
                                val active = container.pendingChoice.peek(token)
                                val opened = if (!valid || active == null) false else if (browser) TabLauncher.openBrowser(this@LinkChooserActivity, container, selected, active.uri) { container.pendingChoice.take(token) != null }
                                else TabLauncher.open(this@LinkChooserActivity, container, selected, active.uri, active.preferences, mode) { container.pendingChoice.take(token) != null }
                                if (!opened)
                                    Toast.makeText(this@LinkChooserActivity, R.string.redirect_failed, Toast.LENGTH_LONG).show()
                                finish()
                            }
                        }, enabled = selectedProvider != null && !opening, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.open_link)) }
                        NousButton(onClick = { finish() }, style = NousButtonStyle.Secondary) { Text(stringResource(R.string.cancel_action)) }
                    }
                }
            }
        }
    }
    private suspend fun <T> safely(fallback: T, block: suspend () -> T): T =
        try { block() } catch (e: CancellationException) { throw e } catch (_: Exception) { fallback }
}
