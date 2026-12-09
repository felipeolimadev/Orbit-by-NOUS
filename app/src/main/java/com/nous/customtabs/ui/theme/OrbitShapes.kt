package com.nous.customtabs.ui.theme

import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Shape tokens matching DESIGN.md §1.4 (M3 scale).
 * - Cards: medium — 12dp
 * - Filled / Outlined buttons: pill (full corner)
 * - Badge, status pill: pill
 * - Segmented button: SegmentedButtonDefaults.itemShape(index, count)
 * - Switch: M3 default (pill)
 * - Browser rows: no background — selection shown by RadioButton only
 */
object OrbitShapes {

    val shapes = Shapes(
        extraSmall = 4.dp,   // Badge, chips
        small = 8.dp,        // Not used directly
        medium = 12.dp,      // Cards
        large = 16.dp,       // Not used directly
        extraLarge = 28.dp,  // Not used directly
    )

    // Pill shape for buttons, badges (full corner radius)
    val PillShape = androidx.compose.foundation.shape.RoundedCornerShape(100.dp)
}
