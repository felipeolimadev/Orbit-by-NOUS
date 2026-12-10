package com.nous.customtabs

import org.junit.Assert.*
import org.junit.Test

/** Runs against Android's actual org.json implementation, not mocked android.jar. */
class RuleStorageDeviceTest {
    @Test fun legacyDefaultAndRoundTrip() {
        assertEquals(emptyList<DomainRule>(), RuleStorage.decode(null))
        val rules = listOf(
            DomainRule("a", "EXAMPLE.COM.", true, "/docs/", "org.browser.one", TabPresentation.BOTTOM, false),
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
}
