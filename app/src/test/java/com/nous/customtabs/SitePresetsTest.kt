package com.nous.customtabs

import org.junit.Assert.*
import org.junit.Test

class SitePresetsTest {
    private val youtube = SitePresets.all.first { it.name == "YouTube" }
    @Test fun aliasesAndSubdomainsAreAtomic() {
        val rules = SitePresets.append(emptyList(), youtube, TabPresentation.ADAPTIVE, null, listOf("a", "b"))
        assertEquals(2, rules.size)
        assertEquals("a", RoutingPolicy.match("https://m.youtube.com/watch?v=1", rules)?.id)
        assertEquals("b", RoutingPolicy.match("https://youtu.be/abc", rules)?.id)
        assertNull(RoutingPolicy.match("https://notyoutube.com", rules))
    }
    @Test fun existingRulesNeverOverwritten() {
        val original = listOf(DomainRule("custom", "youtube.com", pathPrefix = "/watch"))
        assertTrue(SitePresets.hasExisting(original, youtube))
        assertTrue(runCatching { SitePresets.append(original, youtube, TabPresentation.FULL, null, listOf("a", "b")) }.isFailure)
        assertTrue(runCatching { SitePresets.append(emptyList(), youtube, TabPresentation.NATIVE, "wrong.app", listOf("a", "b")) }.isFailure)
        assertTrue(runCatching { SitePresets.append(emptyList(), youtube, TabPresentation.FULL, null, listOf("a", "a")) }.isFailure)
    }
    @Test fun knownNativePackagesAreHostBound() {
        assertTrue("com.instagram.android" in SitePresets.packagesForHost("instagram.com"))
        assertTrue("com.instagram.android" in SitePresets.packagesForHost("WWW.INSTAGRAM.COM"))
        assertTrue("com.twitter.android" in SitePresets.packagesForHost("x.com"))
        assertTrue("com.twitter.android" in SitePresets.packagesForHost("mobile.twitter.com"))
        assertTrue("com.zhiliaoapp.musically" in SitePresets.packagesForHost("vm.tiktok.com"))
        assertTrue(SitePresets.packagesForHost("instagram.com.evil.test").isEmpty())
        assertTrue(SitePresets.packagesForHost("notinstagram.com").isEmpty())
        assertTrue(SitePresets.packagesForHost("example.com").isEmpty())
    }
    @Test fun oldBrowserModeMigrates() {
        assertEquals(TabPresentation.FULL, TabPresentation.fromStored("BROWSER"))
        assertFalse(TabPresentation.entries.any { it.name == "BROWSER" })
    }
}
