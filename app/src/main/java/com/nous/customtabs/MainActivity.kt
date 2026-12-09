package com.nous.customtabs

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nous.customtabs.ui.components.BrowserSelector
import com.nous.customtabs.ui.components.PreferencesCard
import com.nous.customtabs.ui.components.StatusCard
import com.nous.customtabs.ui.components.TestButton
import com.nous.customtabs.ui.theme.NousOrbitTheme
import com.nous.customtabs.ui.theme.UpdateSystemBarIcons
import com.nous.customtabs.ui.theme.enableEdgeToEdge
import dev.chrisbanes.haze.HazeBlurStyle
import dev.chrisbanes.haze.HazeColorEffect
import dev.chrisbanes.haze.rememberHazeState
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color

/**
 * Main settings screen for NOUS-Orbit.
 * Single scrollable column with 4 sections per DESIGN.md:
 * 1. Default Browser Status Card
 * 2. Target Browser Selector
 * 3. Custom Tab Preferences
 * 4. Test Custom Tab button
 */
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NousOrbitTheme {
                MainScreen(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun MainScreen(
    viewModel: MainViewModel
) {
    val scrollState = rememberScrollState()
    val hazeState = rememberHazeState()
    val hazeStyle = remember(NousOrbitTheme.colorScheme.surface) {
        HazeBlurStyle {
            // Subtle blur - content readable, not milky
            dev.chrisbanes.haze.blurRadius(20.dp)
            // Tint matching surface at 70% opacity
            dev.chrisbanes.haze.colorEffects(
                listOf(HazeColorEffect.tint(NousOrbitTheme.colorScheme.surface.copy(alpha = 0.70f)))
            )
            // Fallback for API 26-30: translucent scrim at 85% opacity
            dev.chrisbanes.haze.fallbackColorEffect(
                HazeColorEffect.tint(NousOrbitTheme.colorScheme.surface.copy(alpha = 0.85f))
            )
        }
    }

    // Update system bar icons when theme changes
    UpdateSystemBarIcons()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = NousOrbitTheme.colorScheme.surface,
        topBar = {
            TopAppBar(
                modifier = Modifier
                    .fillMaxWidth()
                    .hazeEffect(hazeState, style = hazeStyle),
                title = {
                    androidx.compose.material3.Text(
                        text = stringResource(R.string.screen_title),
                        style = NousOrbitTheme.typography.titleLarge,
                        color = NousOrbitTheme.colorScheme.onSurface
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = NousOrbitTheme.colorScheme.onSurface
                ),
                windowInsets = TopAppBarDefaults.windowInsets
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .hazeSource(hazeState)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // R3: Default Browser Status Card
            StatusCard(viewModel = viewModel)

            // R4: Target Browser Selector
            BrowserSelector(viewModel = viewModel)

            // R5: Custom Tab Preferences
            PreferencesCard(viewModel = viewModel)

            // R6: Test Custom Tab button
            TestButton(viewModel = viewModel)

            // Bottom padding for navigation bar
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
