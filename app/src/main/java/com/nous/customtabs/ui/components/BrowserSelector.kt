package com.nous.customtabs.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.felipeserver.nous.designsystem.foundation.NousSpacing
import com.nous.customtabs.MainViewModel
import com.nous.customtabs.R

@Composable
fun BrowserSelector(viewModel: MainViewModel, modifier: Modifier = Modifier) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Card(modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
        Column(Modifier.padding(NousSpacing.lg).selectableGroup(), verticalArrangement = Arrangement.spacedBy(NousSpacing.sm)) {
            Text(stringResource(R.string.section_browser), style = MaterialTheme.typography.titleMedium)
            when {
                state.isLoadingBrowsers -> LinearProgressIndicator(Modifier.fillMaxWidth())
                state.browsers.isEmpty() -> Text(stringResource(R.string.empty_browsers), style = MaterialTheme.typography.bodyMedium)
                else -> state.browsers.forEach { browser ->
                    val selected = state.preferences.selectedBrowserPackage == browser.packageName
                    val image = remember(browser.icon) { browser.icon?.let { runCatching { it.toBitmap(96, 96).asImageBitmap() }.getOrNull() } }
                    Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).selectable(selected, enabled = state.preferencesReady,
                        role = Role.RadioButton, onClick = { viewModel.selectBrowser(browser.packageName) }).padding(NousSpacing.xs),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(NousSpacing.md)) {
                        if (image != null) Image(image, null, Modifier.size(40.dp)) else Spacer(Modifier.size(40.dp))
                        Column(Modifier.weight(1f)) {
                            Text(browser.appName, style = MaterialTheme.typography.titleSmall)
                            Text(browser.packageName, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(stringResource(R.string.badge_custom_tabs), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                        RadioButton(selected, onClick = null, enabled = state.preferencesReady)
                    }
                }
            }
        }
    }
}
