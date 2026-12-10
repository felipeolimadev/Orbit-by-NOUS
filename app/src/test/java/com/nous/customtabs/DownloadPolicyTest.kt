package com.nous.customtabs

import org.junit.Assert.*
import org.junit.Test

class DownloadPolicyTest {
    @Test fun directDownloads() {
        listOf("https://example.org/file.APK?token=abc", "https://github.com/org/repo/releases/download/v1/app.apk",
            "https://github.com/org/repo/releases/download/v1/file", "https://release-assets.githubusercontent.com/a/b",
            "https://example.org/file?download=true", "https://example.org/get?dl=1", "https://example.org/file%2Ezip").forEach {
            assertTrue(it, DownloadPolicy.likely(it))
        }
    }
    @Test fun ordinaryPagesAndAmbiguousLinksStayInTabs() {
        listOf("https://github.com/org/repo/releases", "https://github.com.evil.example/org/repo/releases/download/v1/page",
            "https://example.org/docs.pdf", "https://example.org/watch.mp4", "https://example.org/download",
            "https://example.org/?q=download=true", "https://example.org/?download=false",
            "https://example.org/archive.zip/preview", "https://example.org/#file.zip", "file:///tmp/file.zip",
            "https://user@example.org/file.zip").forEach { assertFalse(it, DownloadPolicy.likely(it)) }
    }
    @Test fun settingsMigration() {
        assertEquals(DownloadMode.AUTO, DownloadMode.fromStored(null))
        assertEquals(DownloadMode.ASK, DownloadMode.fromStored("ASK"))
        assertEquals(DownloadMode.OFF, DownloadMode.fromStored("OFF"))
    }
}
