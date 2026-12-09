package com.nous.customtabs

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nous.customtabs.ui.components.*
import com.nous.customtabs.ui.theme.UpdateSystemBarIcons
import com.nous.customtabs.ui.theme.enableEdgeToEdge
import com.felipeserver.nous.designsystem.foundation.NousColors
import com.felipeserver.nous.designsystem.foundation.NousSpacing
import com.felipeserver.nous.designsystem.foundation.NousTheme
import com.felipeserver.nous.designsystem.materials.NousGlassSurface
import com.felipeserver.nous.designsystem.materials.NousMaterial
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
            Spacer(Modifier.height(NousSpacing.xxxl))
            if (state.hasError) {
                Text(stringResource(R.string.settings_error), color = MaterialTheme.colorScheme.error)
                TextButton(onClick = viewModel::retry) { Text(stringResource(R.string.retry)) }
            } else if (!state.preferencesReady) LinearProgressIndicator(Modifier.fillMaxWidth())
            StatusCard(viewModel)
            BrowserSelector(viewModel)
            PreferencesCard(viewModel)
            TestButton(viewModel)
            Spacer(Modifier.height(NousSpacing.xl))
        }
    }, floatingControls = {
        Box(Modifier.align(Alignment.TopCenter).padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + NousSpacing.md)
            .padding(horizontal = NousSpacing.lg)) {
            NousGlassSurface(material = NousMaterial.Regular) {
                Text(stringResource(R.string.screen_title), Modifier.padding(horizontal = NousSpacing.lg, vertical = NousSpacing.sm),
                    style = MaterialTheme.typography.titleLarge, color = NousColors.Ink)
            }
        }
    })
}
