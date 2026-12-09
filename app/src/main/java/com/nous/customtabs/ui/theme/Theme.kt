package com.nous.customtabs.ui.theme

import android.app.Activity
import android.content.Context
import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.sideeffect.DisposableEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.nous.customtabs.ui.theme.OrbitColors.DarkColorScheme
import com.nous.customtabs.ui.theme.OrbitColors.LightColorScheme
import com.nous.customtabs.ui.theme.OrbitShapes.PillShape
import com.nous.customtabs.ui.theme.OrbitShapes.shapes
import com.nous.customtabs.ui.theme.OrbitTypography.typography

/**
 * Main theme for NOUS-Orbit app.
 *
 * - API 31+: Uses dynamic color schemes from wallpaper (Material 3 Dynamic Color)
 * - API 26-30: Uses static fallback color schemes from [OrbitColors] (oxidized teal seed)
 * - Shapes and typography from [OrbitShapes] and [OrbitTypography] per DESIGN.md §1
 * - Haze integration for frosted glass TopAppBar (handled in MainActivity)
 * - Edge-to-edge enabled via [enableEdgeToEdge] in MainActivity
 */
@Composable
fun NousOrbitTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        else -> {
            if (darkTheme) DarkColorScheme else LightColorScheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        shapes = shapes,
        content = content
    )
}

/**
 * Enables edge-to-edge display with transparent system bars.
 * Call once in [MainActivity.onCreate] before [setContent].
 */
fun Activity.enableEdgeToEdge() {
    WindowCompat.setDecorFitsSystemWindows(window, false)
    val insetsController = WindowInsetsControllerCompat(window, window.decorView)
    insetsController.isAppearanceLightStatusBars = false
    insetsController.isAppearanceLightNavigationBars = false
    window.statusBarColor = Color.Transparent.toArgb()
    window.navigationBarColor = Color.Transparent.toArgb()
}

/**
 * Updates system bar icon tint based on current theme (light/dark).
 * Call from a Composable that observes theme changes (e.g., in MainActivity's Scaffold).
 */
@Composable
fun UpdateSystemBarIcons(darkTheme: Boolean = isSystemInDarkTheme()) {
    val view = LocalView.current
    DisposableEffect(darkTheme) {
        val insetsController = WindowInsetsControllerCompat(view.window, view)
        insetsController.isAppearanceLightStatusBars = !darkTheme
        insetsController.isAppearanceLightNavigationBars = !darkTheme
        onDispose { }
    }
}

/**
 * Converts a Compose [Color] to ARGB int for system APIs.
 */
private fun Color.toArgb(): Int = (alpha * 255).toInt() shl 24 or
    (red * 255).toInt() shl 16 or
    (green * 255).toInt() shl 8 or
    (blue * 255).toInt()
