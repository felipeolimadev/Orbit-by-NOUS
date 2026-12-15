package com.nous.customtabs.ui.artefact

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** Restores the actual pre-migration NousTheme roles (system sans and serif headlines).
 * The old Orbit did not opt in to the separate Editorial font pack. */
internal object OrbitType {
    val Display = TextStyle(fontFamily = FontFamily.Serif, fontSize = 36.sp, lineHeight = 42.sp, letterSpacing = (-.7).sp)
    val Headline = TextStyle(fontFamily = FontFamily.Serif, fontSize = 24.sp, lineHeight = 30.sp)
    val Title = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 22.sp)
    val Tile = Title.copy(fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp)
    val Body = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 14.sp, lineHeight = 20.sp)
    val BodyStrong = Body.copy(fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 18.sp)
    val Caption = Body.copy(fontSize = 12.sp, lineHeight = 17.sp)
    val Label = Caption.copy(fontWeight = FontWeight.Medium, lineHeight = 16.sp, letterSpacing = .2.sp)
    val Material = Typography(
        displaySmall = Display, headlineLarge = Display.copy(fontSize = 34.sp, lineHeight = 40.sp),
        headlineMedium = Headline, headlineSmall = Headline.copy(fontSize = 20.sp, lineHeight = 26.sp),
        titleLarge = Title.copy(fontSize = 20.sp, lineHeight = 27.sp), titleMedium = Title, titleSmall = Tile,
        bodyLarge = Body.copy(fontSize = 16.sp, lineHeight = 24.sp), bodyMedium = Body, bodySmall = Caption,
        labelLarge = BodyStrong, labelMedium = Label, labelSmall = Label.copy(letterSpacing = .25.sp),
    )
}
