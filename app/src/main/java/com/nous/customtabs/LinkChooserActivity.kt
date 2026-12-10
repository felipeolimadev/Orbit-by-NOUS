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
            setContent {
                NousTheme {
                    var opening by remember { mutableStateOf(false) }
                    Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(NousSpacing.lg).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(NousSpacing.md)) {
                        NousScreenHeader(stringResource(R.string.action_open_with))
                        if (providers.isEmpty()) Text(stringResource(R.string.empty_browsers))
                        var provider by rememberSaveable { mutableStateOf(choice.preferredProvider?.takeIf { pkg -> providers.any { it.packageName == pkg } } ?: providers.singleOrNull()?.packageName) }
                        var mode by rememberSaveable { mutableStateOf(if (choice.presentation == TabPresentation.ADAPTIVE) TabPresentation.ADAPTIVE else TabPresentation.FULL) }
                        Text(stringResource(R.string.which_browser))
                        NousSelectField(stringResource(R.string.which_browser), providers.map { it.packageName to it.appName },
                            provider, { provider = it }, Modifier.fillMaxWidth(), !opening && providers.isNotEmpty())
                        Text(stringResource(R.string.presentation_title))
                        PresentationOptions(mode, { mode = it }, enabled = !opening, ask = false)
                        NousButton(onClick = {
                            val selected = provider ?: return@NousButton
                            if (opening) return@NousButton
                            opening = true
                            lifecycleScope.launch {
                                val valid = safely(false) { selected in container.browsers.candidatesFor(choice.uri) }
                                val active = container.pendingChoice.peek(token)
                                if (!valid || active == null || !TabLauncher.open(this@LinkChooserActivity, container, selected, active.uri, active.preferences, mode) { container.pendingChoice.take(token) != null })
                                    Toast.makeText(this@LinkChooserActivity, R.string.redirect_failed, Toast.LENGTH_LONG).show()
                                finish()
                            }
                        }, enabled = provider != null && !opening, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.open_link)) }
                        NousButton(onClick = { finish() }, style = NousButtonStyle.Secondary) { Text(stringResource(R.string.cancel_action)) }
                    }
                }
            }
        }
    }
    private suspend fun <T> safely(fallback: T, block: suspend () -> T): T =
        try { block() } catch (e: CancellationException) { throw e } catch (_: Exception) { fallback }
}
