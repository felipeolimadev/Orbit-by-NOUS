package com.nous.customtabs

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.nous.customtabs.ui.artefact.OrbitLightTokens
import com.nous.customtabs.ui.artefact.OrbitDarkTokens
import org.junit.Assert.assertTrue
import org.junit.Test

class OrbitIdentityTest {
    private fun contrast(a: Color, b: Color): Float {
        val x = a.luminance()
        val y = b.luminance()
        return (maxOf(x,y) + .05f) / (minOf(x,y) + .05f)
    }
    @Test fun textAndSelectionMeetNormalTextContrast() {
        for (p in listOf(OrbitLightTokens, OrbitDarkTokens)) {
            for (bg in listOf(p.canvas, p.surface, p.muted, p.selected)) {
                assertTrue("Primary ink", contrast(p.ink, bg) >= 4.5f)
                assertTrue("Secondary ink", contrast(p.secondary, bg) >= 4.5f)
            }
            assertTrue("Primary action ink", contrast(p.onAccent, p.accent) >= 4.5f)
            assertTrue("Selected glyph", contrast(p.accent, p.selected) >= 4.5f)
        }
    }
}
