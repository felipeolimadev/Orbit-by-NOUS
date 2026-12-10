package com.nous.customtabs

import org.junit.Assert.*
import org.junit.Test

class RoutingPolicyTest {
    private val exact = DomainRule("1", "example.com", pathPrefix = "/docs", provider = "org.browser.one")
    private val sub = DomainRule("2", "example.com", includeSubdomains = true, presentation = TabPresentation.ADAPTIVE)
    @Test fun orderedRulesAndBoundaries() {
        assertEquals(exact, RoutingPolicy.match("https://example.com/docs/a", listOf(exact, sub)))
        assertEquals(sub, RoutingPolicy.match("https://example.com/docs2", listOf(exact, sub)))
        assertEquals(sub, RoutingPolicy.match("https://a.example.com/", listOf(exact, sub)))
        assertNull(RoutingPolicy.match("https://notexample.com/", listOf(exact, sub)))
        assertNull(RoutingPolicy.match("https://example.com.evil.test/", listOf(exact, sub)))
        assertNull(RoutingPolicy.match("https://user@example.com/docs", listOf(exact)))
        assertEquals(sub, RoutingPolicy.match("https://EXAMPLE.COM/docs", listOf(exact.copy(enabled = false), sub)))
    }
    @Test fun normalizedRulesAndFallback() {
        assertEquals("xn--bcher-kva.example", RoutingPolicy.normalizeHost("Bücher.example"))
        assertNull(RoutingPolicy.normalizeHost("https://example.com"))
        assertFalse(RoutingPolicy.validPath("/a?b"))
        assertTrue(RoutingPolicy.validPath("/docs/a"))
        assertFalse(RoutingPolicy.validPath("/docs/../secret"))
        assertFalse(RoutingPolicy.validPath("/docs/%2e%2e"))
        assertEquals(sub, RoutingPolicy.match("https://example.com/docs/../private", listOf(exact, sub)))
        assertEquals(sub, RoutingPolicy.match("https://example.com/docs/%2fprivate", listOf(exact, sub)))
        val candidates = listOf("self", "org.browser.two")
        assertNull(RoutingPolicy.chooseProvider("self", "org.browser.two", exact, candidates, false))
        assertEquals("org.browser.two", RoutingPolicy.chooseProvider("self", "org.browser.two", exact, candidates, true))
        assertNull(RoutingPolicy.chooseProvider("self", "org.browser.missing", exact, candidates, true))
        assertNull(RoutingPolicy.chooseProvider("self", "self", exact.copy(provider = "self"), candidates, false))
        assertEquals(TabPresentation.ADAPTIVE, RoutingPolicy.presentation(TabPresentation.FULL, sub))
        assertEquals(TabPresentation.FULL, RoutingPolicy.presentation(TabPresentation.FULL, exact))
    }

    @Test fun legacyModesAndPastedSite() {
        assertEquals(TabPresentation.ADAPTIVE, TabPresentation.fromStored("BOTTOM"))
        assertEquals(TabPresentation.ADAPTIVE, TabPresentation.fromStored("SIDE"))
        assertEquals(TabPresentation.ADAPTIVE, TabPresentation.fromStored("HOST"))
        assertFalse(TabPresentation.entries.any { it.name == "HOST" })
        assertEquals(TabPresentation.ADAPTIVE, TabPresentation.fromStored("ADAPTIVE"))
        assertNull(TabPresentation.fromStored("UNKNOWN"))
        assertEquals("example.com", RoutingPolicy.siteFromInput(" https://EXAMPLE.COM/docs?token=secret#fragment "))
        assertEquals("example.com", RoutingPolicy.siteFromInput("example.com/docs"))
        assertEquals("www.example.com", RoutingPolicy.siteFromInput("www.example.com"))
        assertNull(RoutingPolicy.siteFromInput("https://user@example.com"))
        assertNull(RoutingPolicy.siteFromInput("file:///example.com"))
        assertNull(RoutingPolicy.siteFromInput("not a site"))
    }

    @Test fun overlappingRulesRequireDecisionAndPreserveOrder() {
        val broad = DomainRule("broad", "example.com", true, presentation = TabPresentation.ADAPTIVE)
        val narrow = DomainRule("narrow", "example.com", pathPrefix = "/docs", presentation = TabPresentation.FULL)
        val unrelated = DomainRule("other", "other.example")
        val existing = listOf(unrelated, broad)
        assertTrue(RoutingPolicy.overlaps(broad, narrow))
        assertFalse(RoutingPolicy.overlaps(broad.copy(enabled = false), narrow))
        assertFalse(RoutingPolicy.overlaps(narrow, narrow.copy(id = "n", pathPrefix = "/docs2")))
        assertTrue(runCatching { RoutingPolicy.upsert(existing, narrow, false, false) }.isFailure)
        assertEquals(listOf(unrelated, broad, narrow), RoutingPolicy.upsert(existing, narrow, true, false))
        assertEquals(listOf(unrelated, narrow, broad), RoutingPolicy.upsert(existing, narrow, true, true))
        assertTrue(runCatching { RoutingPolicy.upsert(existing, broad.copy(id = "duplicate"), true, true) }.isFailure)
        assertEquals(listOf(unrelated, broad.copy(provider = "org.browser.one")), RoutingPolicy.upsert(existing, broad.copy(provider = "org.browser.one"), false, false))
    }

    @Test fun externalModesAreExplicitAndNativeNeedsTarget() {
        assertTrue(TabPresentation.NATIVE.external)
        assertEquals(TabPresentation.FULL, TabPresentation.fromStored("BROWSER"))
        assertFalse(TabPresentation.ADAPTIVE.external)
        val rule = DomainRule("native", "example.com", presentation = TabPresentation.NATIVE)
        assertNull(RoutingPolicy.normalize(rule))
        assertNotNull(RoutingPolicy.normalize(rule.copy(provider = "org.example.app")))
        assertEquals(TabPresentation.NATIVE, RoutingPolicy.presentation(TabPresentation.FULL, rule.copy(provider = "org.example.app")))
        assertNull(RoutingPolicy.nativeFallback("org.browser.one", listOf("org.browser.one"), false))
        assertNull(RoutingPolicy.nativeFallback("org.browser.one", listOf("org.browser.two"), true))
        assertEquals("org.browser.one", RoutingPolicy.nativeFallback("org.browser.one", listOf("org.browser.one"), true))
    }
}
