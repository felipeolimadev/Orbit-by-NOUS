package com.nous.customtabs.ui.components

import com.nous.customtabs.ui.artefact.*
import com.nous.designsystem.ui.theme.ClearType
import com.nous.designsystem.ui.LucideIcons

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nous.customtabs.MainViewModel
import com.nous.customtabs.R

@Composable
fun BrowserSelector(viewModel: MainViewModel, modifier: Modifier = Modifier) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    OrbitPanel(modifier.fillMaxWidth()) {
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(OrbitSpacing.sm)) {
            Text(stringResource(R.string.section_browser), style = ClearType.Title)
            when {
                state.isLoadingBrowsers -> OrbitProgress(Modifier.align(Alignment.CenterHorizontally))
                state.browsers.isEmpty() -> Text(stringResource(R.string.empty_browsers), style = ClearType.Body)
                else -> state.browsers.forEach { browser -> key(browser.packageName) {
                    val selected = state.preferences.selectedBrowserPackage == browser.packageName
                    val image = remember(browser.icon) { browser.icon?.let { runCatching { it.toBitmap(96, 96).asImageBitmap() }.getOrNull() } }
                    Row(Modifier.fillMaxWidth().heightIn(min = OrbitSpacing.touchTarget).selectable(selected, enabled = state.preferencesReady,
                        role = Role.RadioButton, onClick = { viewModel.selectBrowser(browser.packageName) }).padding(OrbitSpacing.xs),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(OrbitSpacing.md)) {
                        if (image != null) Image(image, null, Modifier.size(OrbitSpacing.xxl)) else Spacer(Modifier.size(40.dp))
                        Column(Modifier.weight(1f)) {
                            Text(browser.appName, style = ClearType.Tile)
                            Text(stringResource(R.string.badge_custom_tabs), style = ClearType.Label, color = MaterialTheme.colorScheme.primary)
                        }
                        RadioButton(selected, onClick = null, enabled = state.preferencesReady)
                    }
                } }
            }
        }
    }
}
