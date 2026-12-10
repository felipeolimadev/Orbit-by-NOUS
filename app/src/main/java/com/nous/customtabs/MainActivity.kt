package com.nous.customtabs

import android.os.Bundle
import android.content.Intent
import androidx.compose.ui.platform.LocalContext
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.layout.onSizeChanged
import com.felipeserver.nous.designsystem.iconography.NousIcons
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
    val context = LocalContext.current
    var destination by rememberSaveable { mutableStateOf("home") }
    val destinations = listOf(NousDestination("home", stringResource(R.string.nav_home), NousIcons.Home),
        NousDestination("rules", stringResource(R.string.nav_rules), NousIcons.Link),
        NousDestination("settings", stringResource(R.string.nav_settings), NousIcons.Settings))
    val density = LocalDensity.current
    val compact = density.fontScale >= 1.5f
    var navHeight by rememberSaveable { mutableStateOf(0) }
    val reserved = if (compact) NousSpacing.xs else
        (if (navHeight > 0) with(density) { navHeight.toDp() } else NousSpacing.touchTarget + NousSpacing.xl) + NousSpacing.sm
    NousScaffold(modifier = Modifier.fillMaxSize(), content = {
        Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(horizontal = NousSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(NousSpacing.sm)) {
            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(NousSpacing.lg)) {
                com.felipeserver.nous.designsystem.patterns.NousScreenHeader(
                    if (destination == "home") stringResource(R.string.app_name) else destinations.first { it.id == destination }.label)
                if (destination == "home") Text(stringResource(R.string.build_badge, com.nous.customtabs.BuildConfig.VERSION_NAME), style = MaterialTheme.typography.labelMedium)
                if (state.hasError) {
                    Text(stringResource(R.string.settings_error), color = MaterialTheme.colorScheme.error)
                    NousButton(onClick = viewModel::retry, style = NousButtonStyle.Text) { Text(stringResource(R.string.retry)) }
                } else if (!state.preferencesReady) NousProgress(Modifier.align(Alignment.CenterHorizontally))
                when (destination) {
                    "home" -> { GettingStarted(viewModel); StatusCard(viewModel); BrowserSelector(viewModel); CapabilityCard(viewModel); TestButton(viewModel); NousButton(onClick = { context.startActivity(Intent(context, LinkToolsActivity::class.java)) }, modifier = Modifier.fillMaxWidth(), style = NousButtonStyle.Secondary) { Text(stringResource(R.string.tools_title)) } }
                    "rules" -> RulesScreen(viewModel) { destination = "settings" }
                    "settings" -> { BrowserSelector(viewModel); PreferencesCard(viewModel); IntelligentSettings(viewModel); BrowserDiagnostics(viewModel); BackupSettings(viewModel); AboutOrbitCard() }
                }
                Spacer(Modifier.height(reserved))
            }
            if (compact) NousTabBar(destinations.map { it.label }, destinations.indexOfFirst { it.id == destination }, { destination = destinations[it].id })
        }
    }, floatingControls = {
        if (!compact) Box(Modifier.align(Alignment.BottomCenter).windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = NousSpacing.lg, vertical = NousSpacing.xs)) {
            NousNavigationBar(destinations, destination, { destination = it },
                Modifier.fillMaxWidth().onSizeChanged { navHeight = it.height })
        }
    })
}
