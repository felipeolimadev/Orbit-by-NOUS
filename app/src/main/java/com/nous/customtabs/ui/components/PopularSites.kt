package com.nous.customtabs.ui.components

import com.nous.customtabs.ui.artefact.*
import com.nous.designsystem.ui.theme.ClearType
import com.nous.designsystem.ui.LucideIcons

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
    OrbitPanel {
        Text(stringResource(R.string.popular_sites), style = ClearType.Title)
        Text(stringResource(R.string.preset_help), style = ClearType.Caption)
        for (preset in if (expanded) SitePresets.all else SitePresets.all.take(6)) {
            val configured = SitePresets.hasExisting(state.preferences.rules, preset)
            val image = remember(preset) {
                preset.packages.firstNotNullOfOrNull { pkg -> runCatching { context.packageManager.getApplicationIcon(pkg).toBitmap(96, 96).asImageBitmap() }.getOrNull() }
            }
            OrbitActionRow(preset.name, subtitle = if (configured) stringResource(R.string.preset_existing) else preset.hosts.joinToString(" · "),
                leading = if (image != null) { { Image(image, null, Modifier.size(OrbitSpacing.xxl)) } } else null,
                onClick = { selected = preset }, enabled = state.preferencesReady && !configured)
        }
        OrbitButton(onClick = { expanded = !expanded }, style = OrbitButtonStyle.Text) {
            Text(stringResource(if (expanded) R.string.preset_less else R.string.preset_more))
        }
    }
    selected?.let { preset ->
        OrbitSheet(onDismissRequest = { selected = null }) {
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
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(OrbitSpacing.lg), verticalArrangement = Arrangement.spacedBy(OrbitSpacing.md)) {
        Text(preset.name, style = ClearType.Headline)
        Text(preset.hosts.joinToString(" · "))
        Text(stringResource(R.string.preset_alias_help))
        PresentationOptions(mode, { next -> mode = next; provider = if (next == TabPresentation.NATIVE) apps.singleOrNull()?.packageName else null }, enabled = !saving, inherit = true, native = apps.isNotEmpty())
        if (loading) OrbitProgress(Modifier.fillMaxWidth())
        else if (apps.isEmpty()) Text(stringResource(R.string.preset_native_not_installed), style = ClearType.Caption)
        if (mode == TabPresentation.NATIVE) {
            OrbitDestinationPicker(stringResource(R.string.target_app), apps.map { it.packageName to it.appName }, provider, { provider = it }, Modifier.fillMaxWidth(), !saving)
            Text(stringResource(R.string.preset_native_fallback))
        }
        if (existing) Text(stringResource(R.string.preset_existing), color = MaterialTheme.colorScheme.error)
        if (failed) Text(stringResource(R.string.settings_error), color = MaterialTheme.colorScheme.error)
        OrbitButton(onClick = {
            saving = true; failed = false
            viewModel.savePreset(preset, mode, provider) { ok -> saving = false; failed = !ok; if (ok) close() }
        }, enabled = state.preferencesReady && !existing && !saving && (mode != TabPresentation.NATIVE || apps.any { it.packageName == provider }),
            modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.save_rule)) }
        OrbitButton(onClick = close, enabled = !saving, style = OrbitButtonStyle.Secondary) { Text(stringResource(R.string.cancel_action)) }
    }
}
