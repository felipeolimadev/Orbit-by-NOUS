package com.nous.customtabs.ui.components

import android.content.Context
import android.os.SystemClock
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.felipeserver.nous.designsystem.components.NousButton
import com.felipeserver.nous.designsystem.components.NousButtonStyle
import com.felipeserver.nous.designsystem.components.NousSelectField
import com.felipeserver.nous.designsystem.foundation.NousSpacing
import com.nous.customtabs.BrowserRepository
import com.nous.customtabs.MainViewModel
import com.nous.customtabs.NousApplication
import com.nous.customtabs.R
import com.nous.customtabs.TabLauncher
import com.nous.customtabs.TabPresentation
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
internal fun BrowserDiagnostics(viewModel: MainViewModel, browser: BrowserRepository.BrowserInfo) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = LocalActivity.current
    val container = (context.applicationContext as NousApplication).container
    val scope = rememberCoroutineScope()
    val info = remember(browser.packageName, browser.icon) { runCatching { context.packageManager.getPackageInfo(browser.packageName, 0) }.getOrNull() }
    val versionKey = info?.let { browser.packageName + ":" + it.longVersionCode + ":" + it.lastUpdateTime }
    val store = remember(context) { context.applicationContext.getSharedPreferences("browser_compatibility", Context.MODE_PRIVATE) }
    var revision by remember { mutableIntStateOf(0) }
    var busy by remember { mutableStateOf(false) }
    var elapsed by remember { mutableStateOf<Long?>(null) }
    var failed by remember { mutableStateOf(false) }
    var warm by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().padding(NousSpacing.sm), verticalArrangement = Arrangement.spacedBy(NousSpacing.sm)) {
        Text(browser.packageName, style = MaterialTheme.typography.bodySmall)
        Text(info?.versionName.orEmpty(), style = MaterialTheme.typography.bodySmall)
        Text(stringResource(R.string.capability_available))
        Text(stringResource(R.string.diagnostics_width, LocalConfiguration.current.screenWidthDp))
        Text(stringResource(R.string.manual_compatibility_help), style = MaterialTheme.typography.bodySmall)
        for ((feature, label) in listOf("adaptive" to R.string.mode_adaptive, "menu" to R.string.orbit_actions_title, "dock" to R.string.dock_name, "minimize" to R.string.minimize_label)) {
            val key = versionKey?.let { "$it:$feature" }
            val observed = remember(key, revision) { key?.let { store.getString(it, "unknown") } ?: "unknown" }
            Text(stringResource(label))
            NousSelectField(stringResource(R.string.compatibility_unknown),
                listOf("unknown" to stringResource(R.string.compatibility_unknown), "yes" to stringResource(R.string.compatibility_yes), "no" to stringResource(R.string.compatibility_no)),
                observed, { value -> if (key != null) { store.edit().putString(key, value).apply(); revision++ } }, Modifier.fillMaxWidth(), enabled = key != null && !busy)
        }
        com.felipeserver.nous.designsystem.patterns.NousSettingsSwitch(stringResource(R.string.warmup_title), null, warm, { warm = it }, enabled = !busy)
        if (!state.preferences.actions) Text(stringResource(R.string.enable_actions_for_test))
        for (mode in listOf(TabPresentation.FULL, TabPresentation.ADAPTIVE)) {
            NousButton(onClick = {
                val owner = activity ?: return@NousButton
                busy = true; failed = false; elapsed = null
                scope.launch {
                    try {
                        val uri = "https://example.com".toUri()
                        container.sessions.clear()
                        val start = SystemClock.elapsedRealtime()
                        val ok = browser.packageName in container.browsers.candidatesFor(uri) &&
                            TabLauncher.open(owner, container, browser.packageName, uri,
                                state.preferences.copy(warmup = warm), mode)
                        if (ok) elapsed = SystemClock.elapsedRealtime() - start else failed = true
                    } catch (e: CancellationException) { throw e } catch (_: Exception) { failed = true }
                    finally { busy = false }
                }
            }, enabled = !busy && activity != null && state.preferencesReady, modifier = Modifier.fillMaxWidth(), style = NousButtonStyle.Secondary) { Text(stringResource(R.string.diagnostics_test, modeLabel(mode))) }
        }
        elapsed?.let { Text(stringResource(R.string.diagnostics_elapsed, it)) }
        if (failed) Text(stringResource(R.string.redirect_failed))
    }
}
