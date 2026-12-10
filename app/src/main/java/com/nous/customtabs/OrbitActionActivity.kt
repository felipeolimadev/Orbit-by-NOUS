package com.nous.customtabs

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import androidx.core.net.toUri
import android.os.Bundle
import android.os.PersistableBundle
import android.content.ClipDescription
import androidx.compose.runtime.*
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nous.customtabs.ui.components.SiteEditor
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.lifecycleScope
import com.felipeserver.nous.designsystem.components.*
import com.felipeserver.nous.designsystem.foundation.NousSpacing
import com.felipeserver.nous.designsystem.foundation.NousTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class OrbitActionActivity : ComponentActivity() {
    companion object {
        const val COPY = "com.nous.customtabs.COPY"
        const val SHARE = "com.nous.customtabs.SHARE"
        const val OPEN_WITH = "com.nous.customtabs.OPEN_WITH"
        const val FOLIO = "com.nous.customtabs.FOLIO"
        const val BROWSER_HANDOFF = "com.nous.customtabs.BROWSER_HANDOFF"
        const val MORE = "com.nous.customtabs.MORE"
        const val DOCK = "com.nous.customtabs.DOCK"
        const val DOCK_NO_FOLIO = "com.nous.customtabs.DOCK_NO_FOLIO"
        const val RULE = "com.nous.customtabs.RULE"
    }
    private val viewModel: MainViewModel by viewModels { MainViewModel.Factory(container) }
    private val container get() = (application as NousApplication).container
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val uri = intent.data
        val action = when (val requested = intent.action) {
            DOCK, DOCK_NO_FOLIO -> when (runCatching { intent.getIntExtra(androidx.browser.customtabs.CustomTabsIntent.EXTRA_REMOTEVIEWS_CLICKED_ID, -1) }.getOrDefault(-1)) {
                R.id.orbit_toolbar_copy -> COPY
                R.id.orbit_toolbar_share -> SHARE
                R.id.orbit_toolbar_folio -> if (requested == DOCK) FOLIO else BROWSER_HANDOFF
                R.id.orbit_toolbar_more -> MORE
                else -> null
            }
            else -> requested
        }
        if (savedInstanceState != null || uri == null || !WebUrlPolicy.isValid(uri.toString()) ||
            action !in setOf(COPY, SHARE, OPEN_WITH, RULE, FOLIO, MORE, BROWSER_HANDOFF)) { fail(); return }
        val analysis = LinkAnalysis.inspect(uri.toString()) ?: run { fail(); return }
        val clean = analysis.cleaned.toUri()
        lifecycleScope.launch {
            try {
                val prefs = container.preferences.snapshot()
                if (!prefs.actions) { fail(); return@launch }
                when (action) {
                    COPY -> {
                        val clipboard = getSystemService(ClipboardManager::class.java) ?: run { fail(); return@launch }
                        val clip = ClipData.newPlainText(getString(R.string.action_copy), clean.toString())
                        if (android.os.Build.VERSION.SDK_INT >= 33) {
                            clip.description.extras = PersistableBundle().apply { putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true) }
                        }
                        clipboard.setPrimaryClip(clip)
                        if (android.os.Build.VERSION.SDK_INT < 33) Toast.makeText(this@OrbitActionActivity, R.string.link_copied, Toast.LENGTH_SHORT).show()
                        finish()
                    }
                    SHARE -> {
                        startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, clean.toString()), getString(R.string.action_share)))
                        finish()
                    }
                    OPEN_WITH -> {
                        val matched = RoutingPolicy.match(uri.toString(), prefs.rules)
                        val token = container.pendingChoice.offer(LinkChoice(uri, prefs, RoutingPolicy.presentation(prefs.presentation, matched), matched?.provider ?: prefs.selectedBrowserPackage))
                        startActivity(Intent(this@OrbitActionActivity, LinkChooserActivity::class.java).putExtra(LinkChooserActivity.TOKEN, token))
                        finish()
                    }
                    BROWSER_HANDOFF -> {
                        val target = prefs.selectedBrowserPackage
                        if (target != null && TabLauncher.openBrowser(this@OrbitActionActivity, container, target, uri)) {
                            finish(); return@launch
                        }
                        val token = container.pendingChoice.offer(LinkChoice(uri, prefs, TabPresentation.FULL, target, browserOnly = true))
                        startActivity(Intent(this@OrbitActionActivity, LinkChooserActivity::class.java).putExtra(LinkChooserActivity.TOKEN, token))
                        finish()
                    }
                    MORE -> {
                        // Explicit handoff to our own UI; no stale URL fallback.
                        startActivity(Intent(this@OrbitActionActivity, LinkToolsActivity::class.java)
                            .setAction(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, uri.toString()))
                        finish()
                    }
                    FOLIO -> { if (!FolioBridge.open(this@OrbitActionActivity, clean)) { fail(); return@launch }; finish() }
                    RULE -> {
                        val host = RoutingPolicy.normalizeHost(uri.host.orEmpty()) ?: run { fail(); return@launch }
                        val existing = prefs.rules.firstOrNull { it.host == host && it.pathPrefix.isEmpty() }
                        viewModel.loadBrowsers()
                        setContent {
                            NousTheme {
                                val state by viewModel.uiState.collectAsStateWithLifecycle()
                                Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
                                    if (state.preferencesError) {
                                        Text(stringResource(R.string.settings_error))
                                        NousButton(onClick = viewModel::retry) { Text(stringResource(R.string.retry)) }
                                    }
                                    SiteEditor(existing, host, state,
                                        onSave = { draft, accept, first, complete ->
                                            viewModel.saveRule(draft, accept, first) { success ->
                                                complete(success)
                                                if (success) {
                                                    Toast.makeText(this@OrbitActionActivity, R.string.rule_saved, Toast.LENGTH_SHORT).show()
                                                    finish()
                                                }
                                            }
                                        }, onCancel = { finish() })
                                }
                            }
                        }
                    }
                }
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { fail() }
        }
    }
    private fun fail() { Toast.makeText(this, R.string.action_unavailable, Toast.LENGTH_SHORT).show(); finish() }
}
