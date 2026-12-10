package com.nous.customtabs

import androidx.core.net.toUri
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test

class HostTokenDeviceTest {
    @Test fun oneShotHostRequestNeverReplays() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            val store = PendingChoice()
            val request = LinkChoice("https://example.com".toUri(), OrbitPreferences(), TabPresentation.HOST, "browser.one")
            val first = store.offer(request)
            val second = store.offer(request)
            assertNull(store.take(first))
            assertEquals(request, store.take(second))
            assertNull(store.take(second))
            store.clear()
        }
    }
    @Test fun hostModeSurvivesBackup() {
        val p = OrbitPreferences(presentation = TabPresentation.HOST)
        assertEquals(p, SettingsBackup.decode(SettingsBackup.encode(p), "com.nous.customtabs.lab"))
    }
}
