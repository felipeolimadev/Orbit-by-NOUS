package com.nous.customtabs.ui.components

import android.content.Intent
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nous.customtabs.MainViewModel
import com.nous.customtabs.R
import com.nous.customtabs.ui.theme.NousOrbitTheme
import com.nous.customtabs.ui.theme.PillShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

/**
 * Test Custom Tab button (R6 in DESIGN.md).
 * Launches RedirectActivity with https://example.com to test the configuration.
 * Enabled only when a browser is selected.
 */
@Composable
fun TestButton(
    viewModel: MainViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val hasSelection by viewModel.hasBrowserSelection.collectAsStateWithLifecycle()

    OutlinedButton(
        onClick = {
            if (hasSelection) {
                val intent = Intent(context, com.nous.customtabs.RedirectActivity::class.java).apply {
                    data = android.net.Uri.parse(stringResource(R.string.test_url))
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            }
        },
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 16.dp, horizontal = 16.dp),
        enabled = hasSelection,
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = NousOrbitTheme.colorScheme.primary,
            borderColor = NousOrbitTheme.colorScheme.outline,
            disabledContentColor = NousOrbitTheme.colorScheme.onSurface.copy(alpha = 0.38f),
            disabledBorderColor = NousOrbitTheme.colorScheme.outline.copy(alpha = 0.12f)
        ),
        shape = PillShape,
        borderWidth = 1.dp
    ) {
        Row(
            modifier = Modifier.height(48.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.OpenInNew,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = NousOrbitTheme.colorScheme.primary
            )
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.test_custom_tab),
                style = NousOrbitTheme.typography.labelLarge
            )
        }
    }
}
