package com.nous.customtabs

import com.nous.customtabs.ui.artefact.*
import com.nous.designsystem.ui.theme.ClearType
import com.nous.designsystem.ui.LucideIcons

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.foundation.background
import com.nous.designsystem.ui.NousTheme
import com.nous.designsystem.ui.glass.GlassStage
import com.nous.designsystem.ui.glass.GlassTab
import com.nous.designsystem.ui.glass.GlassTabs
import com.nous.designsystem.ui.theme.Candy
import com.nous.designsystem.ui.theme.clear
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nous.customtabs.ui.components.*
import com.nous.customtabs.ui.theme.UpdateSystemBarIcons
import com.nous.customtabs.ui.theme.enableEdgeToEdge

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
    var destination by rememberSaveable { mutableStateOf("home") }
    val destinations = listOf("home", "rules", "settings")
    val tabs = listOf(
        GlassTab(stringResource(R.string.nav_home), LucideIcons.Globe, Candy.Sky),
        GlassTab(stringResource(R.string.nav_rules), LucideIcons.Link, Candy.Sky),
        GlassTab(stringResource(R.string.nav_settings), LucideIcons.Settings, Candy.Sky)
    )
    val density = LocalDensity.current
    var navHeight by rememberSaveable { mutableStateOf(0) }
    val reserved = (if (navHeight > 0) with(density) { navHeight.toDp() } else OrbitSpacing.touchTarget + OrbitSpacing.xl) + OrbitSpacing.sm
    val selected = destinations.indexOf(destination).coerceAtLeast(0)
    GlassStage(wallpaper = { Box(Modifier.fillMaxSize().background(clear.canvas)) }, screens = {
        Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(horizontal = OrbitSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(OrbitSpacing.sm)) {
            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(OrbitSpacing.lg)) {
                OrbitHeader(if (destination == "home") stringResource(R.string.app_name) else tabs[selected].label)
                if (destination == "home") Text(stringResource(R.string.build_badge, com.nous.customtabs.BuildConfig.VERSION_NAME), style = ClearType.Label)
                if (state.hasError) {
                    Text(stringResource(R.string.settings_error), color = MaterialTheme.colorScheme.error)
                    OrbitButton(onClick = viewModel::retry, style = OrbitButtonStyle.Text) { Text(stringResource(R.string.retry)) }
                } else if (!state.preferencesReady) OrbitProgress(Modifier.align(Alignment.CenterHorizontally))
                when (destination) {
                    "home" -> { GettingStarted(viewModel); StatusCard(viewModel); BrowserSelector(viewModel); TestButton(viewModel) }
                    "rules" -> RulesScreen(viewModel) { destination = "settings" }
                    "settings" -> { BrowserSelector(viewModel); PreferencesCard(viewModel); IntelligentSettings(viewModel); BackupSettings(viewModel); AboutOrbitCard() }
                }
                Spacer(Modifier.height(reserved))
            }
        }
    }, chrome = {
        Box(Modifier.align(Alignment.BottomCenter).windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = OrbitSpacing.lg, vertical = OrbitSpacing.xs)) {
            GlassTabs(tabs, selected, { destination = destinations[it] },
                Modifier.fillMaxWidth().onSizeChanged { navHeight = it.height })
        }
    })
}
