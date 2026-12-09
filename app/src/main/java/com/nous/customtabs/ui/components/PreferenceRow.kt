package com.nous.customtabs.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgeDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nous.customtabs.MainViewModel
import com.nous.customtabs.PreferencesRepository
import com.nous.customtabs.R
import com.nous.customtabs.ui.theme.NousOrbitTheme
import com.nous.customtabs.ui.theme.PillShape
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Title
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.toggleable

/**
 * Custom Tab Preferences card (R5 in DESIGN.md).
 * Contains segmented button for Color Scheme and 4 switch rows.
 */
@Composable
fun PreferencesCard(
    viewModel: MainViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val colorScheme by viewModel.colorScheme.collectAsStateWithLifecycle()
    val showTitle by viewModel.showTitle.collectAsStateWithLifecycle()
    val urlBarHiding by viewModel.urlBarHiding.collectAsStateWithLifecycle()
    val shareState by viewModel.shareState.collectAsStateWithLifecycle()
    val stripTrackingParams by viewModel.stripTrackingParams.collectAsStateWithLifecycle()

    androidx.compose.material3.Card(
        modifier = modifier.fillMaxWidth(),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = NousOrbitTheme.colorScheme.surfaceContainer
        ),
        shape = NousOrbitTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Section title
            Text(
                text = stringResource(R.string.custom_tab_preferences),
                style = NousOrbitTheme.typography.titleMedium,
                color = NousOrbitTheme.colorScheme.onSurface
            )

            // Color Scheme segmented button
            ColorSchemeSelector(
                currentScheme = colorScheme,
                onSchemeChange = { viewModel.setColorScheme(it) }
            )

            // Preference switch rows
            PreferenceSwitchRow(
                label = stringResource(R.string.show_title),
                checked = showTitle,
                onCheckedChange = { viewModel.setShowTitle(it) },
                icon = { Icon(Icons.Default.Title, contentDescription = null) }
            )
            PreferenceSwitchRow(
                label = stringResource(R.string.url_bar_hiding),
                checked = urlBarHiding,
                onCheckedChange = { viewModel.setUrlBarHiding(it) },
                icon = { Icon(Icons.Default.Visibility, contentDescription = null) }
            )
            PreferenceSwitchRow(
                label = stringResource(R.string.share_button),
                checked = shareState,
                onCheckedChange = { viewModel.setShareState(it) },
                icon = { Icon(Icons.Default.Share, contentDescription = null) }
            )
            PreferenceSwitchRow(
                label = stringResource(R.string.strip_tracking_params),
                checked = stripTrackingParams,
                onCheckedChange = { viewModel.setStripTrackingParams(it) },
                icon = { Icon(Icons.Default.FilterAlt, contentDescription = null) }
            )
        }
    }
}

@Composable
private fun ColorSchemeSelector(
    currentScheme: PreferencesRepository.ColorScheme,
    onSchemeChange: (PreferencesRepository.ColorScheme) -> Unit
) {
    val options = listOf(
        PreferencesRepository.ColorScheme.SYSTEM to stringResource(R.string.color_scheme_system),
        PreferencesRepository.ColorScheme.LIGHT to stringResource(R.string.color_scheme_light),
        PreferencesRepository.ColorScheme.DARK to stringResource(R.string.color_scheme_dark)
    )

    SingleChoiceSegmentedButtonRow(
        modifier = Modifier.fillMaxWidth(),
        selectedIndex = options.indexOfFirst { it.first == currentScheme },
        onButtonClick = { index ->
            onSchemeChange(options[index].first)
        }
    ) { index ->
        val (scheme, label) = options[index]
        SegmentedButton(
            selected = options.indexOfFirst { it.first == currentScheme } == index,
            onClick = { onSchemeChange(scheme) },
            shape = SegmentedButtonDefaults.itemShape(index, options.size),
            colors = SegmentedButtonDefaults.segmentedButtonColors(
                selectedContainerColor = NousOrbitTheme.colorScheme.primaryContainer,
                selectedContentColor = NousOrbitTheme.colorScheme.onPrimaryContainer,
                containerColor = NousOrbitTheme.colorScheme.surfaceContainerHigh,
                contentColor = NousOrbitTheme.colorScheme.onSurfaceVariant
            )
        ) {
            Text(text = label, style = NousOrbitTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun PreferenceSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    icon: @Composable () -> androidx.compose.ui.graphics.ImageVector
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = onCheckedChange
            )
            .padding(horizontal = 4.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Leading icon
        Icon(
            imageVector = icon(),
            contentDescription = null,
            modifier = Modifier.size(24.dp),
            tint = NousOrbitTheme.colorScheme.onSurfaceVariant
        )

        // Label
        Text(
            text = label,
            style = NousOrbitTheme.typography.titleSmall,
            color = NousOrbitTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f).fillMaxWidth()
        )

        // Switch (no onCheckedChange - handled by row)
        Switch(
            checked = checked,
            onCheckedChange = null,
            colors = androidx.compose.material3.SwitchDefaults.colors(
                checkedThumbColor = NousOrbitTheme.colorScheme.primary,
                checkedTrackColor = NousOrbitTheme.colorScheme.primaryContainer,
                uncheckedThumbColor = NousOrbitTheme.colorScheme.outline,
                uncheckedTrackColor = NousOrbitTheme.colorScheme.surfaceContainerHigh
            )
        )
    }
}
