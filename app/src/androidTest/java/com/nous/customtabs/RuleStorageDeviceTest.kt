package com.nous.customtabs

import org.junit.Assert.*
import org.junit.Test

/** Runs against Android's actual org.json implementation, not mocked android.jar. */
class RuleStorageDeviceTest {
    @Test fun legacyDefaultAndRoundTrip() {
        assertEquals(emptyList<DomainRule>(), RuleStorage.decode(null))
        val rules = listOf(
            DomainRule("a", "EXAMPLE.COM.", true, "/docs/", "org.browser.one", TabPresentation.ADAPTIVE, false),
            DomainRule("b", "example.com", false, "", null, TabPresentation.ASK)
        )
        val decoded = RuleStorage.decode(RuleStorage.encode(rules))
        assertEquals(listOf(rules[0].copy(host = "example.com", pathPrefix = "/docs"), rules[1]), decoded)
    }

    @Test fun invalidRulesAndFutureSchemaFailClosed() {
        val rule = DomainRule("a", "example.com")
        assertTrue(runCatching { RuleStorage.encode(listOf(rule, rule.copy(id = "b"))) }.isFailure)
        assertTrue(runCatching { RuleStorage.encode(listOf(rule, rule.copy(host = "other.example"))) }.isFailure)
        assertTrue(runCatching { RuleStorage.encode(listOf(rule.copy(host = "https://example.com"))) }.isFailure)
        assertTrue(runCatching { RuleStorage.decode("""{"version":2,"rules":[]}""") }.isFailure)
        assertTrue(runCatching { RuleStorage.decode("not-json") }.isFailure)
    }

    @Test fun legacyModesMigrateWithoutLosingRuleMetadata() {
        val encoded = """{"version":1,"rules":[{"id":"a","host":"example.com","subdomains":true,"path":"/docs","provider":"org.browser.one","mode":"BOTTOM","enabled":false},{"id":"b","host":"other.example","subdomains":false,"path":"","provider":null,"mode":"SIDE","enabled":true}]}"""
        val rules = RuleStorage.decode(encoded)
        assertEquals(DomainRule("a", "example.com", true, "/docs", "org.browser.one", TabPresentation.ADAPTIVE, false), rules[0])
        assertEquals(DomainRule("b", "other.example", false, "", null, TabPresentation.ADAPTIVE, true), rules[1])
        val rewritten = RuleStorage.encode(rules)
        assertFalse(rewritten.contains("BOTTOM"))
        assertFalse(rewritten.contains("SIDE"))
        assertEquals(rules, RuleStorage.decode(rewritten))
    }
}
