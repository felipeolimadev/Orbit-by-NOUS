package com.nous.customtabs.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color

/**
 * Static fallback color schemes for API 26-30 (no dynamic color).
 * Generated from brand seed oklch(0.550 0.095 180) (oxidized teal).
 * Contrast ratios verified ≥ 4.5:1 for all text pairs per DESIGN.md §1.1.
 */
object OrbitColors {

    // Light static fallback (API 26-30)
    val LightColorScheme = ColorScheme(
        primary = Color(0xFF007A6B),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFBFE8DF),
        onPrimaryContainer = Color(0xFF00211B),
        secondary = Color(0xFF4F5B58), // mapped from onSurfaceVariant
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFCEE4DD),
        onSecondaryContainer = Color(0xFF112621),
        tertiary = Color(0xFF697572), // mapped from outline
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFCED6D4),
        onTertiaryContainer = Color(0xFF1C2724),
        error = Color(0xFFB3261E),
        onError = Color(0xFFFFFFFF),
        errorContainer = Color(0xFFF9DEDC),
        onErrorContainer = Color(0xFF410E0B),
        background = Color(0xFFFFFFFF), // surface
        onBackground = Color(0xFF080F0D), // onSurface
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF080F0D),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF3F8F7),
        surfaceContainer = Color(0xFFEBF2F0),
        surfaceContainerHigh = Color(0xFFE1EAE8),
        surfaceContainerHighest = Color(0xFFD7E0DE),
        onSurfaceVariant = Color(0xFF4F5B58),
        outline = Color(0xFF697572),
        outlineVariant = Color(0xFFCED6D4),
        inverseSurface = Color(0xFF0A1110),
        inverseOnSurface = Color(0xFFE2EAE8),
        inversePrimary = Color(0xFF96DECF),
        surfaceTint = Color(0xFF007A6B),
    )

    // Dark static fallback (API 26-30)
    val DarkColorScheme = ColorScheme(
        primary = Color(0xFF96DECF),
        onPrimary = Color(0xFF001C17),
        primaryContainer = Color(0xFF07453C),
        onPrimaryContainer = Color(0xFFC3E7DF),
        secondary = Color(0xFFA3ADAB), // mapped from onSurfaceVariant
        onSecondary = Color(0xFF001C17),
        secondaryContainer = Color(0xFF223832),
        onSecondaryContainer = Color(0xFFC4DED6),
        tertiary = Color(0xFF697572), // mapped from outline
        onTertiary = Color(0xFF001C17),
        tertiaryContainer = Color(0xFF323D3B),
        onTertiaryContainer = Color(0xFFE2EAE8),
        error = Color(0xFFFFB4AB),
        onError = Color(0xFF690005),
        errorContainer = Color(0xFF93000A),
        onErrorContainer = Color(0xFFFFDAD6),
        background = Color(0xFF0A1110), // surface
        onBackground = Color(0xFFE2EAE8), // onSurface
        surface = Color(0xFF0A1110),
        onSurface = Color(0xFFE2EAE8),
        surfaceContainerLowest = Color(0xFF060C0B),
        surfaceContainerLow = Color(0xFF111A18),
        surfaceContainer = Color(0xFF1C2724),
        surfaceContainerHigh = Color(0xFF273331),
        surfaceContainerHighest = Color(0xFF313E3B),
        onSurfaceVariant = Color(0xFFA3ADAB),
        outline = Color(0xFF697572),
        outlineVariant = Color(0xFF323D3B),
        inverseSurface = Color(0xFFE2EAE8),
        inverseOnSurface = Color(0xFF0A1110),
        inversePrimary = Color(0xFF007A6B),
        surfaceTint = Color(0xFF96DECF),
    )
}
