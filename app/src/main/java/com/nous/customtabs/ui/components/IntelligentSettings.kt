package com.nous.customtabs.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.felipeserver.nous.designsystem.components.NousButton
import com.felipeserver.nous.designsystem.components.NousButtonStyle
import com.felipeserver.nous.designsystem.components.NousCard
import com.felipeserver.nous.designsystem.patterns.NousSettingsGroup
import com.felipeserver.nous.designsystem.patterns.NousSettingsSwitch
import com.nous.customtabs.MainViewModel
import com.nous.customtabs.R
import com.nous.customtabs.SessionStatus
import com.nous.customtabs.TabPresentation

@Composable
internal fun modeLabel(mode: TabPresentation): String = stringResource(when (mode) {
    TabPresentation.DEFAULT -> R.string.mode_default
    TabPresentation.FULL -> R.string.mode_full
    TabPresentation.ADAPTIVE -> R.string.mode_adaptive
    TabPresentation.ASK -> R.string.mode_ask
    TabPresentation.BROWSER -> R.string.mode_browser
    TabPresentation.NATIVE -> R.string.mode_native
})

@Composable
fun CapabilityCard(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val session by viewModel.sessionStatus.collectAsStateWithLifecycle()
    NousCard(Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.capability_title))
        Text(stringResource(if (state.browsers.isEmpty()) R.string.empty_browsers else R.string.capability_available))
        Text(stringResource(when (session) {
            SessionStatus.IDLE -> R.string.session_idle
            SessionStatus.CONNECTING -> R.string.session_connecting
            SessionStatus.READY -> R.string.session_ready
            SessionStatus.UNAVAILABLE -> R.string.session_unavailable
        }))
        Text(stringResource(R.string.optional_features_note))
    }
}

@Composable
fun IntelligentSettings(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val p = state.preferences
    val enabled = state.preferencesReady
    NousSettingsGroup(stringResource(R.string.presentation_title)) {
        PresentationOptions(p.presentation, viewModel::setPresentation, enabled = enabled)
        Text(stringResource(R.string.optional_features_note))
        NousSettingsSwitch(stringResource(R.string.animations_title), null, p.animations, viewModel::setAnimations, enabled = enabled)
    }
    NousSettingsGroup(stringResource(R.string.performance_title)) {
        NousSettingsSwitch(stringResource(R.string.warmup_title), stringResource(R.string.warmup_note), p.warmup, viewModel::setWarmup, enabled = enabled)
    }
    NousSettingsGroup(stringResource(R.string.orbit_actions_title)) {
        NousSettingsSwitch(stringResource(R.string.actions_title), null, p.actions, viewModel::setActions, enabled = enabled)
        NousSettingsSwitch(stringResource(R.string.toolbar_title), stringResource(R.string.optional_features_note), p.secondaryToolbar, viewModel::setToolbar, enabled = enabled && p.actions)
        NousSettingsSwitch(stringResource(R.string.rule_fallback_title), null, p.allowRuleFallback, viewModel::setRuleFallback, enabled = enabled)
    }
}


@Composable
internal fun PresentationOptions(selected: TabPresentation, onSelect: (TabPresentation) -> Unit,
                                 enabled: Boolean = true, inherit: Boolean = false, ask: Boolean = true, native: Boolean = false) {
    val options = TabPresentation.entries.filter { (inherit || it != TabPresentation.DEFAULT) && (ask || it != TabPresentation.ASK) && (native || it != TabPresentation.NATIVE) }
    options.forEach { mode ->
        NousButton(onClick = { onSelect(mode) }, enabled = enabled,
            modifier = Modifier.fillMaxWidth(),
            style = if (selected == mode) NousButtonStyle.Primary else NousButtonStyle.Secondary) { Text(modeLabel(mode)) }
    }
}
