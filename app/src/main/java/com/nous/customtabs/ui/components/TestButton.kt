package com.nous.customtabs.ui.components

import android.content.Intent
import android.net.Uri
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
import com.nous.customtabs.RedirectActivity
import com.nous.customtabs.R

@Composable
fun TestButton(viewModel: MainViewModel, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    OutlinedButton(onClick = {
        context.startActivity(Intent(context, RedirectActivity::class.java).setAction(Intent.ACTION_VIEW).setData(Uri.parse("https://example.com")))
    }, enabled = state.hasBrowserSelection, modifier = modifier.fillMaxWidth().heightIn(min = NousSpacing.touchTarget), shape = NousShapes.pill) {
        Text(stringResource(R.string.test_tab))
    }
}
