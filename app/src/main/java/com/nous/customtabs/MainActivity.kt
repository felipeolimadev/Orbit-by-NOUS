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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.nous.customtabs.ui.components.BrowserSelector
import com.nous.customtabs.ui.components.PreferencesCard
import com.nous.customtabs.ui.components.StatusCard
import com.nous.customtabs.ui.components.TestButton
import com.nous.customtabs.ui.theme.UpdateSystemBarIcons
import com.nous.customtabs.ui.theme.enableEdgeToEdge
import com.felipeserver.nous.designsystem.foundation.NousColors
import com.felipeserver.nous.designsystem.foundation.NousSpacing
import com.felipeserver.nous.designsystem.foundation.NousTheme
import com.felipeserver.nous.designsystem.materials.NousGlassSurface
import com.felipeserver.nous.designsystem.materials.NousMaterial
import com.felipeserver.nous.designsystem.patterns.NousScaffold
import androidx.compose.foundation.layout.height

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
            NousTheme {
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
    // Update system bar icons when theme changes
    UpdateSystemBarIcons()

    NousScaffold(
        modifier = Modifier.fillMaxSize(),
        content = {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(scrollState)
                    .padding(horizontal = NousSpacing.lg).windowInsetsPadding(WindowInsets.statusBars),
                verticalArrangement = Arrangement.spacedBy(NousSpacing.lg)
            ) {
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(NousSpacing.xxxl))
            // R3: Default Browser Status Card
            StatusCard(viewModel = viewModel)

            // R4: Target Browser Selector
            BrowserSelector(viewModel = viewModel)

            // R5: Custom Tab Preferences
            PreferencesCard(viewModel = viewModel)

            // R6: Test Custom Tab button
            TestButton(viewModel = viewModel)

            // Bottom padding for navigation bar
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(NousSpacing.xl))
            }
        }, floatingControls = {
            Box(Modifier.align(Alignment.TopCenter)
                .padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + NousSpacing.md)
                .padding(horizontal = NousSpacing.lg)) {
                NousGlassSurface(material = NousMaterial.Regular) {
                    androidx.compose.material3.Text(stringResource(R.string.screen_title),
                        Modifier.padding(horizontal = NousSpacing.lg, vertical = NousSpacing.sm),
                        style = MaterialTheme.typography.titleLarge, color = NousColors.Ink)
                }
            }
        }
    )
}
