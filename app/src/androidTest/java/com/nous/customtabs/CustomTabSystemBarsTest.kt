package com.nous.customtabs

import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.ui.graphics.toArgb
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.nous.customtabs.ui.artefact.OrbitDarkTokens
import com.nous.customtabs.ui.artefact.OrbitLightTokens
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

/** Checks the intent contract, not whether a third-party partial tab honors it. */
@RunWith(AndroidJUnit4::class)
class CustomTabSystemBarsTest {
    @Test fun scrollResizeRequestOnlyAppliesToAdaptiveTabs() {
        val key = "androidx.browser.customtabs.extra.ACTIVITY_SCROLL_CONTENT_RESIZE"
        for (mode in TabPresentation.entries) {
            for (enabled in listOf(true, false)) {
                val intent = CustomTabsIntent.Builder().build().intent
                TabLauncher.applyScrollResize(intent, mode, enabled)
                assertEquals(mode == TabPresentation.ADAPTIVE, intent.hasExtra(key))
                assertEquals(mode == TabPresentation.ADAPTIVE && enabled, intent.getBooleanExtra(key, false))
            }
        }
    }

    @Test fun bothSchemesRequestAnOpaqueContinuousBottomSurface() {
        val intent = CustomTabsIntent.Builder()
            .setDefaultColorSchemeParams(TabLauncher.chromeColors(OrbitLightTokens))
            .setColorSchemeParams(CustomTabsIntent.COLOR_SCHEME_LIGHT, TabLauncher.chromeColors(OrbitLightTokens))
            .setColorSchemeParams(CustomTabsIntent.COLOR_SCHEME_DARK, TabLauncher.chromeColors(OrbitDarkTokens))
            .build().intent
        for ((scheme, palette) in listOf(
            CustomTabsIntent.COLOR_SCHEME_LIGHT to OrbitLightTokens,
            CustomTabsIntent.COLOR_SCHEME_DARK to OrbitDarkTokens,
        )) {
            val expected = palette.surface.toArgb()
            val params = CustomTabsIntent.getColorSchemeParams(intent, scheme)
            assertEquals(255, expected ushr 24)
            assertEquals(expected, params.toolbarColor)
            assertEquals(expected, params.secondaryToolbarColor)
            assertEquals(expected, params.navigationBarColor)
            assertEquals(expected, params.navigationBarDividerColor)
        }
    }
    @Test fun chromeRequestsSupportedRadiusAndHidesDuplicateButtonsOnlyWithDock() {
        for (actions in listOf(false, true)) {
            for (share in listOf(false, true)) {
                val intent = CustomTabsIntent.Builder()
                    .setToolbarCornerRadiusDp(TabLauncher.TOOLBAR_RADIUS_DP)
                    .setCloseButtonPosition(CustomTabsIntent.CLOSE_BUTTON_POSITION_START)
                    .setShareState(TabLauncher.shareState(actions, share))
                    .setOpenInBrowserButtonState(TabLauncher.openInBrowserState(actions))
                    .build().intent
                assertEquals(16, CustomTabsIntent.getToolbarCornerRadiusDp(intent))
                assertEquals(CustomTabsIntent.CLOSE_BUTTON_POSITION_START, CustomTabsIntent.getCloseButtonPosition(intent))
                assertEquals(if (actions) CustomTabsIntent.OPEN_IN_BROWSER_STATE_OFF else CustomTabsIntent.OPEN_IN_BROWSER_STATE_DEFAULT,
                    CustomTabsIntent.getOpenInBrowserButtonState(intent))
                assertEquals(if (!actions && share) CustomTabsIntent.SHARE_STATE_ON else CustomTabsIntent.SHARE_STATE_OFF,
                    intent.getIntExtra(CustomTabsIntent.EXTRA_SHARE_STATE, -1))
            }
        }
    }
}
