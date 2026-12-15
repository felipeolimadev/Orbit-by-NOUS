package com.nous.customtabs

import org.junit.Assert.*
import org.junit.Test
import java.io.ByteArrayInputStream

class SettingsBackupDeviceTest {
    @Test fun roundTripPreservesAllPreferences() {
        val p = OrbitPreferences("org.browser.example", PreferencesRepository.ColorScheme.DARK,
            false, false, false, true, true, TabPresentation.FULL, true, true, true, true,
            listOf(DomainRule("one", "example.com", true, "/docs", "org.example.app", TabPresentation.NATIVE)), true)
        assertEquals(p, SettingsBackup.decode(SettingsBackup.encode(p), "com.nous.customtabs"))
    }
    @Test fun scrollExpansionRoundTripsAndLegacyBackupDefaultsOn() {
        for (enabled in listOf(true, false)) {
            val prefs = OrbitPreferences(expandOnScroll = enabled)
            assertEquals(prefs, SettingsBackup.decode(SettingsBackup.encode(prefs), "com.nous.customtabs"))
        }
        val legacy = org.json.JSONObject(SettingsBackup.encode(OrbitPreferences(expandOnScroll = false)))
        legacy.remove("expandOnScroll")
        assertTrue(SettingsBackup.decode(legacy.toString(), "com.nous.customtabs").expandOnScroll)
    }
    @Test fun rejectsInvalidSchemaAndSelfRouting() {
        val p = OrbitPreferences(selectedBrowserPackage = "com.nous.customtabs")
        assertTrue(runCatching { SettingsBackup.decode(SettingsBackup.encode(p), "com.nous.customtabs") }.isFailure)
        assertTrue(runCatching { SettingsBackup.decode("{}", "com.nous.customtabs") }.isFailure)
        val oversized = ByteArray(SettingsBackup.MAX_BYTES + 1)
        assertTrue(runCatching { SettingsBackup.readBounded(ByteArrayInputStream(oversized)) }.isFailure)
    }
    @Test fun acceptsLegacyModeAndBoundsStream() {
        for (legacy in listOf("SIDE", "HOST")) {
            val raw = SettingsBackup.encode(OrbitPreferences()).replace("\"FULL\"", "\"$legacy\"")
            assertEquals(TabPresentation.ADAPTIVE, SettingsBackup.decode(raw, "com.nous.customtabs").presentation)
        }
        assertEquals("hello", SettingsBackup.readBounded(ByteArrayInputStream("hello".toByteArray())))
    }
}
