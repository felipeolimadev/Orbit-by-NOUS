package com.nous.customtabs

import androidx.core.net.toUri
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test

class PendingChoiceDeviceTest {
    @Test fun oneShotChoiceNeverReplays() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            val store = PendingChoice()
            val request = LinkChoice("https://example.com".toUri(), OrbitPreferences(), TabPresentation.ADAPTIVE, "browser.one")
            val first = store.offer(request)
            val second = store.offer(request)
            assertNull(store.take(first))
            assertEquals(request, store.take(second))
            assertNull(store.take(second))
            store.clear()
        }
    }
}
