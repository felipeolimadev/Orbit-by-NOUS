package com.nous.customtabs.ui.components

import android.app.role.RoleManager
import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.felipeserver.nous.designsystem.foundation.NousSpacing
import com.felipeserver.nous.designsystem.foundation.NousShapes
import com.nous.customtabs.MainViewModel
import com.nous.customtabs.R

@Composable
fun StatusCard(viewModel: MainViewModel, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { viewModel.recheckDefaultBrowser() }
    Card(modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
        Column(Modifier.padding(NousSpacing.lg), verticalArrangement = Arrangement.spacedBy(NousSpacing.md)) {
            Text(stringResource(R.string.default_browser_status), style = MaterialTheme.typography.titleMedium)
            val label = when {
                state.isCheckingDefaultBrowser -> R.string.status_checking
                state.roleError -> R.string.role_check_failed
                state.isDefaultBrowser -> R.string.status_active
                else -> R.string.status_inactive
            }
            Text(stringResource(label), color = if (state.isDefaultBrowser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
            Button(onClick = {
                try {
                    val roles = context.getSystemService(RoleManager::class.java)
                    val intent = if (roles?.isRoleAvailable(RoleManager.ROLE_BROWSER) == true) roles.createRequestRoleIntent(RoleManager.ROLE_BROWSER)
                        else Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS)
                    launcher.launch(intent)
                } catch (_: Exception) { Toast.makeText(context, R.string.role_check_failed, Toast.LENGTH_SHORT).show() }
            }, modifier = Modifier.fillMaxWidth().heightIn(min = NousSpacing.touchTarget), shape = NousShapes.pill, enabled = !state.isCheckingDefaultBrowser && !state.isDefaultBrowser) {
                Text(stringResource(R.string.set_default))
            }
        }
    }
}
