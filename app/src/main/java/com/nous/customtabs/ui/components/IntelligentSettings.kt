package com.nous.customtabs.ui.components

import com.nous.customtabs.ui.artefact.*
import com.nous.designsystem.ui.theme.ClearType
import com.nous.designsystem.ui.LucideIcons

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nous.customtabs.MainViewModel
import com.nous.customtabs.R
import com.nous.customtabs.DownloadMode
import com.nous.customtabs.TabPresentation

@Composable
internal fun modeLabel(mode: TabPresentation): String = stringResource(when (mode) {
    TabPresentation.DEFAULT -> R.string.mode_default
    TabPresentation.FULL -> R.string.mode_full
    TabPresentation.ADAPTIVE -> R.string.mode_adaptive
    TabPresentation.ASK -> R.string.mode_ask
    TabPresentation.NATIVE -> R.string.mode_native
})

@Composable
fun IntelligentSettings(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val p = state.preferences
    val enabled = state.preferencesReady
    OrbitSettingsGroup(stringResource(R.string.presentation_title)) {
        PresentationOptions(p.presentation, viewModel::setPresentation, enabled = enabled)
        Text(stringResource(R.string.optional_features_note))
        OrbitToggle(stringResource(R.string.expand_on_scroll), stringResource(R.string.expand_on_scroll_help),
            p.expandOnScroll, viewModel::setExpandOnScroll, enabled = enabled)
        OrbitToggle(stringResource(R.string.animations_title), null, p.animations, viewModel::setAnimations, enabled = enabled)
    }
    OrbitSettingsGroup(stringResource(R.string.performance_title)) {
        OrbitToggle(stringResource(R.string.warmup_title), stringResource(R.string.warmup_note), p.warmup, viewModel::setWarmup, enabled = enabled)
    }
    OrbitSettingsGroup(stringResource(R.string.download_settings)) {
        Text(stringResource(R.string.download_help))
        for (mode in DownloadMode.entries) {
            OrbitButton(onClick = { viewModel.setDownloadMode(mode) }, enabled = enabled, modifier = Modifier.fillMaxWidth(),
                style = if (p.downloadMode == mode) OrbitButtonStyle.Primary else OrbitButtonStyle.Secondary) {
                Text(stringResource(when (mode) {
                    DownloadMode.AUTO -> R.string.download_auto
                    DownloadMode.ASK -> R.string.download_ask
                    DownloadMode.OFF -> R.string.download_off
                }))
            }
        }
    }
    OrbitSettingsGroup(stringResource(R.string.orbit_actions_title)) {
        OrbitToggle(stringResource(R.string.dock_toggle), stringResource(R.string.dock_help), p.actions, viewModel::setActions, enabled = enabled)
        OrbitToggle(stringResource(R.string.rule_fallback_title), null, p.allowRuleFallback, viewModel::setRuleFallback, enabled = enabled)
    }
}


@Composable
internal fun PresentationOptions(selected: TabPresentation, onSelect: (TabPresentation) -> Unit,
                                 enabled: Boolean = true, inherit: Boolean = false, ask: Boolean = true, native: Boolean = false) {
    val options = TabPresentation.entries.filter { (inherit || it != TabPresentation.DEFAULT) && (ask || it != TabPresentation.ASK) && (native || it != TabPresentation.NATIVE) }
    options.forEach { mode ->
        OrbitButton(onClick = { onSelect(mode) }, enabled = enabled,
            modifier = Modifier.fillMaxWidth(),
            style = if (selected == mode) OrbitButtonStyle.Primary else OrbitButtonStyle.Secondary) { Text(modeLabel(mode)) }
    }
}
