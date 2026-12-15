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
    @Test fun bothSchemesRequestAnOpaqueContinuousBottomSurface() {
        val intent = CustomTabsIntent.Builder()
            .setDefaultColorSchemeParams(TabLauncher.bottomBarColors(OrbitLightTokens))
            .setColorSchemeParams(CustomTabsIntent.COLOR_SCHEME_LIGHT, TabLauncher.bottomBarColors(OrbitLightTokens))
            .setColorSchemeParams(CustomTabsIntent.COLOR_SCHEME_DARK, TabLauncher.bottomBarColors(OrbitDarkTokens))
            .build().intent
        for ((scheme, palette) in listOf(
            CustomTabsIntent.COLOR_SCHEME_LIGHT to OrbitLightTokens,
            CustomTabsIntent.COLOR_SCHEME_DARK to OrbitDarkTokens,
        )) {
            val expected = palette.surface.toArgb()
            val params = CustomTabsIntent.getColorSchemeParams(intent, scheme)
            assertEquals(255, expected ushr 24)
            assertEquals(expected, params.secondaryToolbarColor)
            assertEquals(expected, params.navigationBarColor)
            assertEquals(expected, params.navigationBarDividerColor)
        }
    }
}
