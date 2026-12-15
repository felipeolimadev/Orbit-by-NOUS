package com.nous.customtabs.ui.components

import com.nous.customtabs.ui.artefact.*
import com.nous.designsystem.ui.theme.ClearType
import com.nous.designsystem.ui.LucideIcons

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nous.customtabs.MainViewModel
import com.nous.customtabs.OrbitPreferences
import com.nous.customtabs.R
import com.nous.customtabs.SettingsBackup
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun BackupSettings(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<Int?>(null) }
    var pending by remember { mutableStateOf<OrbitPreferences?>(null) }
    var reset by remember { mutableStateOf(false) }
    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            val snapshot = state.preferences
            busy = true
            scope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        val payload = SettingsBackup.encode(snapshot).toByteArray(Charsets.UTF_8)
                        require(payload.size <= SettingsBackup.MAX_BYTES)
                        requireNotNull(context.contentResolver.openOutputStream(uri, "wt")).use { it.write(payload) }
                    }
                    message = R.string.backup_exported
                } catch (e: CancellationException) { throw e } catch (_: Exception) { message = R.string.backup_failed }
                finally { busy = false }
            }
        }
    }
    val import = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            busy = true
            scope.launch {
                try {
                    pending = withContext(Dispatchers.IO) {
                        val raw = requireNotNull(context.contentResolver.openInputStream(uri)).use { SettingsBackup.readBounded(it) }
                        SettingsBackup.decode(raw, context.packageName)
                    }
                } catch (e: CancellationException) { throw e } catch (_: Exception) { message = R.string.backup_failed }
                finally { busy = false }
            }
        }
    }
    OrbitSettingsGroup(stringResource(R.string.backup_title)) {
        Text(stringResource(R.string.backup_note))
        OrbitButton(onClick = { export.launch("orbit-settings.json") }, enabled = state.preferencesReady && !busy, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.backup_export)) }
        OrbitButton(onClick = { import.launch(arrayOf("application/json", "text/plain", "application/octet-stream")) }, enabled = !busy, modifier = Modifier.fillMaxWidth(), style = OrbitButtonStyle.Secondary) { Text(stringResource(R.string.backup_import)) }
        if (state.preferencesError) OrbitButton(onClick = { reset = true }, enabled = !busy, style = OrbitButtonStyle.Text) { Text(stringResource(R.string.reset_rules)) }
        message?.let { Text(stringResource(it)) }
    }
    pending?.let { p ->
        OrbitDialog(stringResource(R.string.backup_import), stringResource(R.string.backup_confirm, p.rules.size),
            stringResource(R.string.backup_replace), stringResource(R.string.cancel_action),
            onConfirm = { pending = null; busy = true; viewModel.restoreBackup(p) { ok -> busy = false; message = if (ok) R.string.backup_restored else R.string.backup_failed } },
            onDismiss = { pending = null })
    }
    if (reset) OrbitDialog(stringResource(R.string.reset_rules), stringResource(R.string.reset_rules_confirm),
        stringResource(R.string.reset_rules), stringResource(R.string.cancel_action),
        onConfirm = { reset = false; viewModel.resetCorruptRules { ok -> message = if (ok) R.string.backup_restored else R.string.backup_failed } }, onDismiss = { reset = false })
}
