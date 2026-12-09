package com.nous.customtabs

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import com.felipeserver.nous.designsystem.components.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nous.customtabs.ui.components.*
import com.nous.customtabs.ui.theme.UpdateSystemBarIcons
import com.nous.customtabs.ui.theme.enableEdgeToEdge
import com.felipeserver.nous.designsystem.foundation.NousSpacing
import com.felipeserver.nous.designsystem.foundation.NousTheme
import com.felipeserver.nous.designsystem.patterns.NousScaffold

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels { MainViewModel.Factory((application as NousApplication).container) }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { NousTheme { MainScreen(viewModel) } }
    }
    override fun onResume() {
        super.onResume()
        viewModel.loadBrowsers()
        viewModel.recheckDefaultBrowser()
    }
}

@Composable
fun MainScreen(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    UpdateSystemBarIcons()
    NousScaffold(modifier = Modifier.fillMaxSize(), content = {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = NousSpacing.lg)
            .windowInsetsPadding(WindowInsets.safeDrawing), verticalArrangement = Arrangement.spacedBy(NousSpacing.lg)) {
            com.felipeserver.nous.designsystem.patterns.NousScreenHeader(stringResource(R.string.screen_title))
            if (state.hasError) {
                Text(stringResource(R.string.settings_error), color = MaterialTheme.colorScheme.error)
                NousButton(onClick = viewModel::retry, style = NousButtonStyle.Text) { Text(stringResource(R.string.retry)) }
            } else if (!state.preferencesReady) NousProgress(Modifier.align(Alignment.CenterHorizontally))
            StatusCard(viewModel)
            BrowserSelector(viewModel)
            PreferencesCard(viewModel)
            TestButton(viewModel)
            Spacer(Modifier.height(NousSpacing.xl))
        }
    })
}
