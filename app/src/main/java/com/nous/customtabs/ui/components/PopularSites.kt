package com.nous.customtabs.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.felipeserver.nous.designsystem.components.*
import com.felipeserver.nous.designsystem.foundation.NousSpacing
import com.nous.customtabs.BrowserRepository
import com.nous.customtabs.MainViewModel
import com.nous.customtabs.R
import com.nous.customtabs.SitePreset
import com.nous.customtabs.SitePresets
import com.nous.customtabs.TabPresentation
import kotlinx.coroutines.CancellationException

@Composable
internal fun PopularSites(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var selected by remember { mutableStateOf<SitePreset?>(null) }
    var expanded by remember { mutableStateOf(false) }
    NousCard {
        Text(stringResource(R.string.popular_sites), style = MaterialTheme.typography.titleMedium)
        Text(stringResource(R.string.preset_help), style = MaterialTheme.typography.bodySmall)
        for (preset in if (expanded) SitePresets.all else SitePresets.all.take(6)) {
            val configured = SitePresets.hasExisting(state.preferences.rules, preset)
            val image = remember(preset) {
                preset.packages.firstNotNullOfOrNull { pkg -> runCatching { context.packageManager.getApplicationIcon(pkg).toBitmap(96, 96).asImageBitmap() }.getOrNull() }
            }
            NousListItem(preset.name, subtitle = if (configured) stringResource(R.string.preset_existing) else preset.hosts.joinToString(" · "),
                leading = if (image != null) { { Image(image, null, Modifier.size(NousSpacing.xxl)) } } else null,
                onClick = { selected = preset }, enabled = state.preferencesReady && !configured)
        }
        NousButton(onClick = { expanded = !expanded }, style = NousButtonStyle.Text) {
            Text(stringResource(if (expanded) R.string.preset_less else R.string.preset_more))
        }
    }
    selected?.let { preset ->
        NousSheet(onDismissRequest = { selected = null }) {
            PresetEditor(preset, viewModel) { selected = null }
        }
    }
}

@Composable
private fun PresetEditor(preset: SitePreset, viewModel: MainViewModel, close: () -> Unit) {
    val context = LocalContext.current.applicationContext
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val repo = remember(context) { BrowserRepository(context) }
    var apps by remember(preset) { mutableStateOf<List<BrowserRepository.BrowserInfo>>(emptyList()) }
    var mode by remember(preset) { mutableStateOf(TabPresentation.DEFAULT) }
    var provider by remember(preset) { mutableStateOf<String?>(null) }
    var loading by remember(preset) { mutableStateOf(true) }
    var saving by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    LaunchedEffect(preset) {
        try { apps = repo.appsForPreset(preset) } catch (e: CancellationException) { throw e }
        catch (_: Exception) { apps = emptyList() } finally { loading = false }
    }
    val existing = SitePresets.hasExisting(state.preferences.rules, preset)
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(NousSpacing.lg), verticalArrangement = Arrangement.spacedBy(NousSpacing.md)) {
        Text(preset.name, style = MaterialTheme.typography.headlineSmall)
        Text(preset.hosts.joinToString(" · "))
        Text(stringResource(R.string.preset_alias_help))
        PresentationOptions(mode, { next -> mode = next; provider = if (next == TabPresentation.NATIVE) apps.singleOrNull()?.packageName else null }, enabled = !saving, inherit = true, native = apps.isNotEmpty())
        if (loading) NousProgress(Modifier.fillMaxWidth())
        else if (apps.isEmpty()) Text(stringResource(R.string.preset_native_not_installed), style = MaterialTheme.typography.bodySmall)
        if (mode == TabPresentation.NATIVE) {
            NousSelectField(stringResource(R.string.target_app), apps.map { it.packageName to it.appName }, provider, { provider = it }, Modifier.fillMaxWidth(), !saving)
            Text(stringResource(R.string.preset_native_fallback))
        }
        if (existing) Text(stringResource(R.string.preset_existing), color = MaterialTheme.colorScheme.error)
        if (failed) Text(stringResource(R.string.settings_error), color = MaterialTheme.colorScheme.error)
        NousButton(onClick = {
            saving = true; failed = false
            viewModel.savePreset(preset, mode, provider) { ok -> saving = false; failed = !ok; if (ok) close() }
        }, enabled = state.preferencesReady && !existing && !saving && (mode != TabPresentation.NATIVE || apps.any { it.packageName == provider }),
            modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.save_rule)) }
        NousButton(onClick = close, enabled = !saving, style = NousButtonStyle.Secondary) { Text(stringResource(R.string.cancel_action)) }
    }
}
