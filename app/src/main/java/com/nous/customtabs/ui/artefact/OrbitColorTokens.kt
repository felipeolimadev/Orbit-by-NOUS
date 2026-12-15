package com.nous.customtabs.ui.artefact

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Orbit before migration: dependency 0.1.0-dev.48.1, source 7e2c3b9 (NousGeneratedTokens/NousColors).
 * Values are identity data, not a copy of the old renderer. Keep these roles independent of Artefact defaults. */
@Immutable
internal data class OrbitColorTokens(
    val canvas: Color, val surface: Color, val muted: Color, val ink: Color,
    val secondary: Color, val tertiary: Color, val accent: Color, val selected: Color,
    val clay: Color, val border: Color, val success: Color, val successSoft: Color,
    val error: Color, val errorSoft: Color, val warning: Color, val warningSoft: Color,
    val info: Color, val infoSoft: Color, val onAccent: Color,
    val glass: Color, val frost: Color, val rim: Color, val shadow: Color, val scrim: Color,
)
internal val OrbitLightTokens = OrbitColorTokens(
    Color(0xFFF4F1E9), Color(0xFFFBF9F4), Color(0xFFECE9E0), Color(0xFF252922),
    Color(0xFF64675F), Color(0xFF5C5E56), Color(0xFF58664C), Color(0xFFE4E8DB),
    Color(0xFF944E37), Color(0xFFDFDDD4), Color(0xFF536B53), Color(0xFFE5EBE1),
    Color(0xFF922D24), Color(0xFFFFE2DD), Color(0xFF704900), Color(0xFFFFE9BC),
    Color(0xFF28587C), Color(0xFFE1EFFB), Color(0xFFFBF9F4),
    Color(0xFFFBF9F4).copy(alpha = .68f), Color(0xFFFBF9F4).copy(alpha = .88f),
    Color.White.copy(alpha = .88f), Color.Black.copy(alpha = .08f), Color.Black.copy(alpha = .20f),
)
internal val OrbitDarkTokens = OrbitColorTokens(
    Color(0xFF20231E), Color(0xFF292D26), Color(0xFF32372F), Color(0xFFF0EBDD),
    Color(0xFFC1C2B7), Color(0xFFA4A69B), Color(0xFFB8C99F), Color(0xFF3B4634),
    Color(0xFFE2A087), Color(0xFF484D43), Color(0xFFB5CBAF), Color(0xFF354238),
    Color(0xFFFFB4A9), Color(0xFF5A211C), Color(0xFFFFD58A), Color(0xFF49371A),
    Color(0xFFB8D5F0), Color(0xFF263D53), Color(0xFF252922),
    Color(0xFF32372F).copy(alpha = .58f), Color(0xFF32372F).copy(alpha = .80f),
    Color.White.copy(alpha = .22f), Color.Black.copy(alpha = .30f), Color.Black.copy(alpha = .40f),
)
internal val LocalOrbitTokens = staticCompositionLocalOf { OrbitLightTokens }
internal object OrbitPalette {
    val accent: Color @Composable get() = LocalOrbitTokens.current.accent
    val error: Color @Composable get() = LocalOrbitTokens.current.error
}
