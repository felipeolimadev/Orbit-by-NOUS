package com.nous.customtabs.ui.components

import android.os.SystemClock
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.felipeserver.nous.designsystem.components.NousCard
import com.felipeserver.nous.designsystem.components.NousSelectField
import com.felipeserver.nous.designsystem.components.NousSheet
import com.felipeserver.nous.designsystem.foundation.NousSpacing
import com.nous.customtabs.MainViewModel
import com.nous.customtabs.NousApplication
import com.nous.customtabs.R
import com.nous.customtabs.TabLauncher
import com.nous.customtabs.TabPresentation
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
fun BrowserDiagnostics(viewModel: MainViewModel) {
    var show by remember { mutableStateOf(false) }
    NousButton(onClick = { show = true }, modifier = Modifier.fillMaxWidth(), style = NousButtonStyle.Secondary) { Text(stringResource(R.string.diagnostics_title)) }
    if (show) NousSheet(onDismissRequest = { show = false }) { DiagnosticsBody(viewModel) }
}

@Composable
private fun DiagnosticsBody(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = LocalActivity.current
    val container = (context.applicationContext as NousApplication).container
    val scope = rememberCoroutineScope()
    var target by remember { mutableStateOf(state.preferences.selectedBrowserPackage) }
    val selected = state.browsers.firstOrNull { it.packageName == target } ?: state.browsers.firstOrNull()
    var warm by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var elapsed by remember { mutableStateOf<Long?>(null) }
    var failed by remember { mutableStateOf(false) }
    val version = remember(selected?.packageName) { selected?.let { runCatching { context.packageManager.getPackageInfo(it.packageName, 0).versionName }.getOrNull() } }
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(NousSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(NousSpacing.md)) {
        Text(stringResource(R.string.diagnostics_title), style = MaterialTheme.typography.headlineSmall)
        Text(stringResource(R.string.diagnostics_note))
        NousSelectField(stringResource(R.string.which_browser), state.browsers.map { it.packageName to it.appName }, selected?.packageName, {
            target = it; elapsed = null; failed = false
        }, Modifier.fillMaxWidth(), !busy && state.browsers.isNotEmpty())
        selected?.let {
            NousCard {
                Text(it.appName, style = MaterialTheme.typography.titleMedium)
                Text(version.orEmpty())
                Text(stringResource(R.string.capability_available))
                Text(stringResource(R.string.diagnostics_width, LocalConfiguration.current.screenWidthDp))
                Text(stringResource(R.string.diagnostics_optional))
            }
            com.felipeserver.nous.designsystem.patterns.NousSettingsSwitch(stringResource(R.string.warmup_title), null, warm, { warm = it }, enabled = !busy)
            for (mode in listOf(TabPresentation.FULL, TabPresentation.ADAPTIVE)) {
                NousButton(onClick = {
                    if (activity == null) return@NousButton
                    busy = true; failed = false; elapsed = null
                    scope.launch {
                        try {
                            val uri = "https://example.com".toUri()
                            container.sessions.clear()
                            val started = SystemClock.elapsedRealtime()
                            val ok = it.packageName in container.browsers.candidatesFor(uri) &&
                                TabLauncher.open(activity, container, it.packageName, uri, state.preferences.copy(warmup = warm), mode)
                            if (ok) elapsed = SystemClock.elapsedRealtime() - started else failed = true
                        } catch (e: CancellationException) { throw e } catch (_: Exception) { failed = true }
                        finally { busy = false }
                    }
                }, enabled = !busy && activity != null && state.preferencesReady, modifier = Modifier.fillMaxWidth(), style = NousButtonStyle.Secondary) { Text(stringResource(R.string.diagnostics_test, modeLabel(mode))) }
            }
        }
        elapsed?.let { Text(stringResource(R.string.diagnostics_elapsed, it)) }
        if (failed) Text(stringResource(R.string.redirect_failed))
    }
}
