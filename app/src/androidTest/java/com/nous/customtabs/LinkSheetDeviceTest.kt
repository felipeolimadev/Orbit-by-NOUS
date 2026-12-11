package com.nous.customtabs

import android.content.Intent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test

class LinkSheetDeviceTest {
    @get:Rule val compose = createEmptyComposeRule()

    @Test fun sharedLinkShowsActualContextualSheet() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val intent = Intent(context, LinkToolsActivity::class.java)
            .setAction(Intent.ACTION_SEND).setType("text/plain")
            .putExtra(Intent.EXTRA_TEXT, "https://example.com/?utm_source=test")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ActivityScenario.launch<LinkToolsActivity>(intent).use {
            compose.waitUntil(10_000) {
                compose.onAllNodes(androidx.compose.ui.test.hasTestTag("orbit_link_sheet_header")).fetchSemanticsNodes().isNotEmpty()
            }
            compose.onNodeWithTag("orbit_link_sheet_header").assertIsDisplayed()
        }
    }
}
