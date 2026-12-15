package com.nous.customtabs.ui.components

import com.nous.customtabs.ui.artefact.*
import com.nous.designsystem.ui.theme.ClearType
import com.nous.designsystem.ui.LucideIcons

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import com.nous.designsystem.ui.glass.GlassTabs
import com.nous.designsystem.ui.glass.GlassTab
import com.nous.designsystem.ui.theme.Candy
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nous.customtabs.MainViewModel
import com.nous.customtabs.PreferencesRepository.ColorScheme
import com.nous.customtabs.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreferencesCard(viewModel: MainViewModel, modifier: Modifier = Modifier) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val p = state.preferences
    OrbitPanel(modifier.fillMaxWidth()) {
        Column(Modifier, verticalArrangement = Arrangement.spacedBy(OrbitSpacing.md)) {
            Text(stringResource(R.string.custom_tab_preferences), style = ClearType.Title)
            Text(stringResource(R.string.pref_color_scheme), style = ClearType.BodyStrong)
            val options = listOf(ColorScheme.SYSTEM to R.string.color_scheme_system, ColorScheme.LIGHT to R.string.color_scheme_light, ColorScheme.DARK to R.string.color_scheme_dark)
            if (state.preferencesReady) GlassTabs(options.map { GlassTab(stringResource(it.second), accent = Candy.Sky) },
                options.indexOfFirst { it.first == p.colorScheme }.coerceAtLeast(0),
                { viewModel.setColorScheme(options[it].first) }, Modifier.fillMaxWidth())
            else Text(stringResource(options.first { it.first == p.colorScheme }.second))
            OrbitToggle(stringResource(R.string.pref_show_title), null, p.showTitle, viewModel::setShowTitle, enabled = state.preferencesReady)
            OrbitToggle(stringResource(R.string.pref_auto_hide), null, p.urlBarHiding, viewModel::setUrlBarHiding, enabled = state.preferencesReady)
            OrbitToggle(stringResource(R.string.pref_share), null, p.shareState, viewModel::setShareState, enabled = state.preferencesReady)
            OrbitToggle(stringResource(R.string.pref_strip_tracking), null, p.stripTrackingParams, viewModel::setStripTrackingParams, enabled = state.preferencesReady)
        }
    }
}
