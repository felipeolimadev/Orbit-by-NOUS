package com.nous.customtabs.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.*
import com.felipeserver.nous.designsystem.components.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.key
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.felipeserver.nous.designsystem.foundation.NousSpacing
import com.nous.customtabs.MainViewModel
import com.nous.customtabs.R

@Composable
fun BrowserSelector(viewModel: MainViewModel, modifier: Modifier = Modifier) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var expanded by rememberSaveable { mutableStateOf<String?>(null) }
    NousCard(modifier.fillMaxWidth()) {
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(NousSpacing.sm)) {
            Text(stringResource(R.string.section_browser), style = MaterialTheme.typography.titleMedium)
            when {
                state.isLoadingBrowsers -> NousProgress(Modifier.align(Alignment.CenterHorizontally))
                state.browsers.isEmpty() -> Text(stringResource(R.string.empty_browsers), style = MaterialTheme.typography.bodyMedium)
                else -> state.browsers.forEach { browser -> key(browser.packageName) {
                    val selected = state.preferences.selectedBrowserPackage == browser.packageName
                    val image = remember(browser.icon) { browser.icon?.let { runCatching { it.toBitmap(96, 96).asImageBitmap() }.getOrNull() } }
                    Row(Modifier.fillMaxWidth().heightIn(min = NousSpacing.touchTarget).selectable(selected, enabled = state.preferencesReady,
                        role = Role.RadioButton, onClick = { viewModel.selectBrowser(browser.packageName) }).padding(NousSpacing.xs),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(NousSpacing.md)) {
                        if (image != null) Image(image, null, Modifier.size(NousSpacing.xxl)) else Spacer(Modifier.size(40.dp))
                        Column(Modifier.weight(1f)) {
                            Text(browser.appName, style = MaterialTheme.typography.titleSmall)
                            Text(stringResource(R.string.badge_custom_tabs), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                        RadioButton(selected, onClick = null, enabled = state.preferencesReady)
                    }
                    NousButton(onClick = { expanded = if (expanded == browser.packageName) null else browser.packageName }, modifier = Modifier.fillMaxWidth(), style = NousButtonStyle.Text) { Text(stringResource(if (expanded == browser.packageName) R.string.hide_compatibility else R.string.diagnostics_title)) }
                    if (expanded == browser.packageName) BrowserDiagnostics(viewModel, browser)
                } }
            }
        }
    }
}
