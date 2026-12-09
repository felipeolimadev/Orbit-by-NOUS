package com.nous.customtabs.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Typography tokens matching DESIGN.md §1.2.
 * System sans (Roboto) only — no custom fonts, no display type.
 * M3 baseline scale, fixed sp (no fluid sizing).
 */
object OrbitTypography {

    val typography = Typography(
        // titleLarge: 22sp / 28sp, 400 / 0 — TopAppBar screen title "NOUS - Orbit"
        titleLarge = TextStyle(
            fontSize = 22.sp,
            lineHeight = 28.sp,
            fontWeight = FontWeight.Normal,
            letterSpacing = 0.sp,
        ),
        // titleMedium: 16sp / 24sp, 500 / 0.15sp — Card section titles
        titleMedium = TextStyle(
            fontSize = 16.sp,
            lineHeight = 24.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.15.sp,
        ),
        // titleSmall: 14sp / 20sp, 500 / 0.1sp — Browser app name, preference row labels
        titleSmall = TextStyle(
            fontSize = 14.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.1.sp,
        ),
        // bodyMedium: 14sp / 20sp, 400 / 0.25sp — Status text, empty-state messages
        bodyMedium = TextStyle(
            fontSize = 14.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Normal,
            letterSpacing = 0.25.sp,
        ),
        // bodySmall: 12sp / 16sp, 400 / 0.4sp — Package name (onSurfaceVariant)
        bodySmall = TextStyle(
            fontSize = 12.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.Normal,
            letterSpacing = 0.4.sp,
        ),
        // labelLarge: 14sp / 20sp, 500 / 0.1sp — Button labels, segmented-button labels
        labelLarge = TextStyle(
            fontSize = 14.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.1.sp,
        ),
        // labelMedium: 12sp / 16sp, 500 / 0.5sp — Badges ("Custom Tabs", status badge)
        labelMedium = TextStyle(
            fontSize = 12.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.5.sp,
        ),
    )
}
