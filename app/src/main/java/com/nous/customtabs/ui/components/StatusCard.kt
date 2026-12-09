package com.nous.customtabs.ui.components

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgeDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledButton
import androidx.compose.material3.Icon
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
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nous.customtabs.MainViewModel
import com.nous.customtabs.R
import com.nous.customtabs.ui.theme.NousOrbitTheme
import com.nous.customtabs.ui.theme.PillShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Public
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.derivedStateOf
import androidx.compose.material3.Surface

/**
 * Status card for Default Browser status (R3 in DESIGN.md).
 * Shows badge with current state and 'Set as Default Browser' button.
 */
@Composable
fun StatusCard(
    viewModel: MainViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isRoleHeld by viewModel.isDefaultBrowser.collectAsStateWithLifecycle()
    val isChecking by viewModel.isCheckingDefaultBrowser.collectAsStateWithLifecycle()

    val (badgeText, badgeColors) = when {
        isChecking -> {
            stringResource(R.string.status_checking) to BadgeDefaults.badgeColors(
                containerColor = NousOrbitTheme.colorScheme.surfaceContainerHigh,
                contentColor = NousOrbitTheme.colorScheme.onSurfaceVariant
            )
        }
        isRoleHeld -> {
            stringResource(R.string.status_active) to BadgeDefaults.badgeColors(
                containerColor = NousOrbitTheme.colorScheme.primaryContainer,
                contentColor = NousOrbitTheme.colorScheme.onPrimaryContainer
            )
        }
        else -> {
            stringResource(R.string.status_inactive) to BadgeDefaults.badgeColors(
                containerColor = NousOrbitTheme.colorScheme.errorContainer,
                contentColor = NousOrbitTheme.colorScheme.onErrorContainer
            )
        }
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
        onResult = { result ->
            if (result.resultCode == android.app.Activity.RESULT_OK) {
                viewModel.recheckDefaultBrowser()
            }
            // Per DESIGN.md: no UI change on cancel/deny, user can retry
        }
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        colors = CardDefaults.cardColors(
            containerColor = NousOrbitTheme.colorScheme.surfaceContainer
        ),
        shape = NousOrbitTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header row: Icon + Title + Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Public,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    tint = NousOrbitTheme.colorScheme.primary
                )
                Text(
                    text = stringResource(R.string.default_browser_status),
                    style = NousOrbitTheme.typography.titleMedium,
                    color = NousOrbitTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.weight(1f))
                Badge(
                    badgeContent = {
                        Text(
                            text = badgeText,
                            style = NousOrbitTheme.typography.labelMedium,
                            fontWeight = FontWeight.Medium
                        )
                    },
                    colors = badgeColors,
                    shape = PillShape
                )
            }

            // Set as Default button
            FilledButton(
                onClick = {
                    val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        context.packageManager.getRoleManager()?.createRequestRoleIntent(
                            PackageManager.ROLE_BROWSER
                        )
                    } else {
                        null
                    }
                    val fallbackIntent = Intent(android.provider.Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS)
                    launcher.launch(intent ?: fallbackIntent)
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.filledButtonColors(
                    containerColor = NousOrbitTheme.colorScheme.primary,
                    contentColor = NousOrbitTheme.colorScheme.onPrimary
                ),
                shape = PillShape
            ) {
                Text(
                    text = stringResource(R.string.set_as_default_browser),
                    style = NousOrbitTheme.typography.labelLarge
                )
            }
        }
    }
}
