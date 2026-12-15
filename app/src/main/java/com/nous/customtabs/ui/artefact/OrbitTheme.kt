package com.nous.customtabs.ui.artefact

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.nous.designsystem.ui.NousTheme
import com.nous.designsystem.ui.ThemeChoice
import com.nous.designsystem.ui.LocalPdfColors
import com.nous.designsystem.ui.pdfColors
import com.nous.designsystem.ui.glass.*
import com.nous.designsystem.ui.theme.*

internal object OrbitShapes {
    val compact = RoundedCornerShape(10.dp)
    val control = RoundedCornerShape(12.dp)
    val card = RoundedCornerShape(18.dp)
    val panel = RoundedCornerShape(28.dp)
    val menuRadius = 16.dp
    val sheetRadius = 28.dp
    val dialogRadius = 18.dp
}
internal object OrbitMaterials {
    // Retain original geometry and clear legibility; the remote engine owns shaders and motion.
    fun overlay(p: OrbitColorTokens, external: Boolean) = OverlayMaterial(
        wash = if (external) p.surface else p.frost, ink = p.ink, accent = p.accent,
        selected = p.selected, edge = p.border.copy(alpha = .65f), radius = OrbitShapes.menuRadius,
        blur = 24.dp, highlight = .25f, destructive = p.error,
        sheetRadius = OrbitShapes.sheetRadius, dialogRadius = OrbitShapes.dialogRadius,
    )
}

@Composable
internal fun OrbitTheme(choice: ThemeChoice = ThemeChoice.System,
                        cleanAppearance: Boolean = savedCleanAppearance(LocalContext.current),
                        content: @Composable () -> Unit) {
    NousTheme(choice = choice, cleanAppearance = cleanAppearance, systemFontOverride = true) {
        val original = clear
        val dark = original.dark
        val p = if (dark) OrbitDarkTokens else OrbitLightTokens
        val opposite = if (dark) OrbitLightTokens else OrbitDarkTokens
        // The three color systems are intentionally overridden together: shared glass, shared
        // viewer/dialog primitives, and the Compose semantic fallback. No upstream blue survives here.
        val palette = original.copy(
            wall = listOf(p.canvas, p.canvas, p.canvas), blooms = original.blooms.map { p.canvas to 0f },
            hero = p.ink, heroGlow = Color.Transparent, ink = p.ink, inkSoft = p.secondary,
            inkFaint = p.tertiary, line = p.border, glass = p.glass, rim = p.rim,
            frost = if (cleanAppearance) p.surface else p.frost, desk = p.canvas, capsule = p.glass,
            tones = original.tones.mapValues { CardTone(p.surface, p.muted, p.ink, p.accent) },
        )
        val pdf = pdfColors.copy(
            surface = p.surface, surfaceRaised = p.muted, pressed = p.selected, desk = p.canvas,
            pageEdge = p.border, text = p.ink, textSecondary = p.secondary, textTertiary = p.tertiary,
            icon = p.ink, divider = p.border, handle = p.tertiary, accent = p.accent,
            onAccent = p.onAccent, button = p.accent, red = p.error, scrim = p.scrim,
            toast = p.surface, onToast = p.ink, label = p.ink, cornerMark = p.tertiary,
            toolAccent = p.accent, navigatorText = p.ink, replyBorder = p.border,
            home = p.canvas, pageCard = p.surface, menu = p.surface, navBand = p.surface,
            switchOff = p.muted, switchOn = p.accent,
        )
        val scheme = MaterialTheme.colorScheme.copy(
            primary = p.accent, onPrimary = p.onAccent, primaryContainer = p.selected, onPrimaryContainer = p.ink,
            secondary = p.clay, onSecondary = p.onAccent, secondaryContainer = p.muted, onSecondaryContainer = p.ink,
            tertiary = p.success, onTertiary = p.onAccent, tertiaryContainer = p.successSoft, onTertiaryContainer = p.ink,
            background = p.canvas, onBackground = p.ink, surface = p.surface, onSurface = p.ink,
            surfaceVariant = p.muted, onSurfaceVariant = p.secondary, outline = p.border, outlineVariant = p.border,
            surfaceTint = p.accent, surfaceContainerLowest = p.canvas, surfaceContainerLow = p.surface,
            surfaceContainer = p.surface, surfaceContainerHigh = p.muted, surfaceContainerHighest = p.muted,
            surfaceBright = p.surface, surfaceDim = p.canvas,
            inverseSurface = opposite.surface, inverseOnSurface = opposite.ink, inversePrimary = opposite.accent,
            error = p.error, onError = p.onAccent, errorContainer = p.errorSoft, onErrorContainer = p.error,
            scrim = Color.Black,
        )
        CompositionLocalProvider(
            LocalOrbitTokens provides p, LocalClearColors provides palette, LocalPdfColors provides pdf,
            LocalOverlayMaterial provides OrbitMaterials.overlay(p, cleanAppearance),
            LocalGlassComponentAppearance provides GlassComponentAppearance(
                body = OrbitType.Body, bodyStrong = OrbitType.BodyStrong,
                headline = OrbitType.Headline, title = OrbitType.Title,
                label = OrbitType.Label, eyebrow = OrbitType.Label,
                fieldShape = OrbitShapes.control, actionShape = OrbitShapes.control,
                scrim = p.scrim, rowLabelMaxLines = 2,
            ),
        ) {
            MaterialTheme(colorScheme = scheme, typography = OrbitType.Material,
                shapes = Shapes(extraSmall = OrbitShapes.compact, small = OrbitShapes.control,
                    medium = OrbitShapes.card, large = OrbitShapes.panel, extraLarge = OrbitShapes.panel)) {
                CompositionLocalProvider(LocalContentColor provides p.ink) {
                    ProvideTextStyle(OrbitType.Body, content)
                }
            }
        }
    }
}
