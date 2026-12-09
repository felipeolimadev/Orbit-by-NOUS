package com.nous.customtabs.ui.components

import android.content.Intent
import androidx.core.net.toUri
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import com.felipeserver.nous.designsystem.components.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nous.customtabs.MainViewModel
import com.nous.customtabs.RedirectActivity
import com.nous.customtabs.R

@Composable
fun TestButton(viewModel: MainViewModel, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    NousButton(onClick = {
        context.startActivity(Intent(context, RedirectActivity::class.java).setAction(Intent.ACTION_VIEW).setData("https://example.com".toUri()))
    }, enabled = state.hasBrowserSelection, modifier = modifier.fillMaxWidth(), style = NousButtonStyle.Secondary) {
        Text(stringResource(R.string.test_tab))
    }
}
