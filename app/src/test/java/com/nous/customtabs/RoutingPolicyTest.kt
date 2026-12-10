package com.nous.customtabs

import org.junit.Assert.*
import org.junit.Test

class RoutingPolicyTest {
    private val exact = DomainRule("1", "example.com", pathPrefix = "/docs", provider = "org.browser.one")
    private val sub = DomainRule("2", "example.com", includeSubdomains = true, presentation = TabPresentation.BOTTOM)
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
        assertEquals(TabPresentation.BOTTOM, RoutingPolicy.presentation(TabPresentation.FULL, sub))
        assertEquals(TabPresentation.FULL, RoutingPolicy.presentation(TabPresentation.FULL, exact))
    }
}
