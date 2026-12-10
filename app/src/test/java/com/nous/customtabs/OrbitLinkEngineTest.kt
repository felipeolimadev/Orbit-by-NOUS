package com.nous.customtabs

import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class OrbitLinkEngineTest {
    private class Targets(var available: List<String> = listOf("browser.one"), var native: Boolean = false) : LinkTargets {
        var queries = 0
        override suspend fun browsers(raw: String): List<String> { queries++; return available }
        override suspend fun nativeAvailable(raw: String, pkg: String) = native && pkg == "native.app"
        override suspend fun hasNative(raw: String) = native
    }
    private val prefs = OrbitPreferences(selectedBrowserPackage = "browser.one", stripTrackingParams = true)
    @Test fun allPresentationModesShareOnePolicy() = runBlocking {
        val e = OrbitLinkEngine("orbit.self", Targets())
        for (mode in listOf(TabPresentation.FULL, TabPresentation.ADAPTIVE)) {
            val result = e.resolve("https://example.com/?utm_source=test&keep=1", prefs.copy(presentation = mode))
            assertEquals(LinkDecision.Open("browser.one", "https://example.com/?keep=1", mode), result)
        }
        assertTrue(e.resolve("https://example.com", prefs.copy(presentation = TabPresentation.ASK)) is LinkDecision.Ask)
    }
    @Test fun downloadPolicyOverridesPresentationButPreservesRawUrl() = runBlocking {
        val e = OrbitLinkEngine("orbit.self", Targets())
        val raw = "https://example.com/file.apk?utm_source=x&token=secret"
        for (mode in listOf(TabPresentation.FULL, TabPresentation.ADAPTIVE)) {
            assertEquals(LinkDecision.Open("browser.one", raw, mode, browser = true), e.resolve(raw, prefs.copy(presentation = mode)))
            assertEquals(LinkDecision.Ask(raw, mode, "browser.one", download = true), e.resolve(raw, prefs.copy(presentation = mode, downloadMode = DownloadMode.ASK)))
            assertEquals(LinkDecision.Open("browser.one", raw, mode), e.resolve(raw, prefs.copy(presentation = mode, downloadMode = DownloadMode.OFF)))
        }
    }
    @Test fun nativeRuleAndFallbackAreExplicit() = runBlocking {
        val targets = Targets(native = true)
        val e = OrbitLinkEngine("orbit.self", targets)
        val p = prefs.copy(presentation = TabPresentation.ADAPTIVE,
            rules = listOf(DomainRule("r", "example.com", provider = "native.app", presentation = TabPresentation.NATIVE)))
        val raw = "https://example.com/file.apk"
        assertEquals(LinkDecision.Open("native.app", raw, TabPresentation.NATIVE), e.resolve(raw, p))
        targets.native = false
        assertTrue(e.resolve(raw, p) is LinkDecision.Ask)
        assertEquals(LinkDecision.Open("browser.one", raw, TabPresentation.FULL, browser = true), e.resolve(raw, p.copy(allowRuleFallback = true)))
    }
    @Test fun invalidAndSelfNeverDispatch() = runBlocking {
        val targets = Targets(listOf("orbit.self"))
        val e = OrbitLinkEngine("orbit.self", targets)
        assertEquals(LinkDecision.Invalid, e.resolve("javascript:alert(1)", prefs))
        assertEquals(0, targets.queries)
        assertEquals(LinkDecision.NoProvider, e.resolve("https://example.com", prefs))
    }
    @Test fun ruleCanSelectAdaptive() = runBlocking {
        val e = OrbitLinkEngine("orbit.self", Targets())
        val p = prefs.copy(rules = listOf(DomainRule("r", "example.com", presentation = TabPresentation.ADAPTIVE)))
        assertEquals(LinkDecision.Open("browser.one", "https://example.com", TabPresentation.ADAPTIVE), e.resolve("https://example.com", p))
    }
}
