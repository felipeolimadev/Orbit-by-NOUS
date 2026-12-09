package com.nous.customtabs.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.graphics.Color
import androidx.activity.compose.LocalActivity
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat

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
    val activity = LocalActivity.current ?: return
    DisposableEffect(activity, view, darkTheme) {
        val insetsController = WindowInsetsControllerCompat(activity.window, view)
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
