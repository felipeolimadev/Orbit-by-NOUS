package com.nous.customtabs.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.felipeserver.nous.designsystem.foundation.NousSpacing
import com.felipeserver.nous.designsystem.patterns.NousSettingsSwitch
import com.nous.customtabs.MainViewModel
import com.nous.customtabs.PreferencesRepository.ColorScheme
import com.nous.customtabs.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreferencesCard(viewModel: MainViewModel, modifier: Modifier = Modifier) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val p = state.preferences
    Card(modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
        Column(Modifier.padding(NousSpacing.lg), verticalArrangement = Arrangement.spacedBy(NousSpacing.md)) {
            Text(stringResource(R.string.custom_tab_preferences), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.pref_color_scheme), style = MaterialTheme.typography.labelLarge)
            val options = listOf(ColorScheme.SYSTEM to R.string.color_scheme_system, ColorScheme.LIGHT to R.string.color_scheme_light, ColorScheme.DARK to R.string.color_scheme_dark)
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                options.forEachIndexed { index, (scheme, label) ->
                    SegmentedButton(selected = p.colorScheme == scheme, onClick = { viewModel.setColorScheme(scheme) },
                        enabled = state.preferencesReady, shape = SegmentedButtonDefaults.itemShape(index, options.size)) { Text(stringResource(label)) }
                }
            }
            NousSettingsSwitch(stringResource(R.string.pref_show_title), null, p.showTitle, viewModel::setShowTitle, enabled = state.preferencesReady)
            NousSettingsSwitch(stringResource(R.string.pref_auto_hide), null, p.urlBarHiding, viewModel::setUrlBarHiding, enabled = state.preferencesReady)
            NousSettingsSwitch(stringResource(R.string.pref_share), null, p.shareState, viewModel::setShareState, enabled = state.preferencesReady)
            NousSettingsSwitch(stringResource(R.string.pref_strip_tracking), null, p.stripTrackingParams, viewModel::setStripTrackingParams, enabled = state.preferencesReady)
        }
    }
}
