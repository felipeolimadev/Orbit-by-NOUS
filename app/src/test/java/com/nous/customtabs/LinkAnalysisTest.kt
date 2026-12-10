package com.nous.customtabs

import org.junit.Assert.*
import org.junit.Test

class LinkAnalysisTest {
    @Test fun originalAndCleanAreExplicitVariants() {
        val raw = "https://example.com/?utm_source=mail&keep=1"
        val a = requireNotNull(LinkAnalysis.inspect(raw))
        assertFalse(a.likelyDownload)
        assertEquals(raw, a.selected(false))
        assertEquals("https://example.com/?keep=1", a.selected(true))
    }
    @Test fun likelyDownloadsAndSignedLinksRemainExact() {
        for (raw in listOf("https://example.com/file.zip?utm_source=mail", "https://example.com/get?download=true&utm_source=mail",
            "https://example.com/?token=secret&utm_source=mail")) {
            val a = requireNotNull(LinkAnalysis.inspect(raw))
            assertEquals(raw, a.selected(true))
            assertEquals(raw, a.selected(false))
        }
        assertTrue(requireNotNull(LinkAnalysis.inspect("https://example.com/file.zip")).likelyDownload)
    }
    @Test fun rejectsUntrustedOrOversizedInputs() {
        assertNull(LinkAnalysis.inspect("javascript:alert(1)"))
        assertNull(LinkAnalysis.inspect("https://user@example.com"))
        assertNull(LinkAnalysis.inspect("https://example.com/" + "a".repeat(8192)))
        assertNull(LinkAnalysis.inspect("not a URL"))
    }
}
