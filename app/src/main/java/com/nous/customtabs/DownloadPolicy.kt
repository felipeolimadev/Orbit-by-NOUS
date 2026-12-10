package com.nous.customtabs

import java.net.URI
import java.util.Locale

enum class DownloadMode { AUTO, ASK, OFF;
    companion object {
        fun fromStored(value: String?) = entries.firstOrNull { it.name == value } ?: AUTO
    }
}

internal object DownloadPolicy {
    // Conservative local classification. No network, redirects, or content inspection.
    private val extensions = setOf("apk", "apks", "xapk", "zip", "rar", "7z", "tar", "gz", "bz2", "xz", "iso", "exe", "msi", "dmg", "deb", "rpm", "tgz", "aab")
    fun likely(raw: String): Boolean {
        if (!WebUrlPolicy.isValid(raw)) return false
        val u = URI(raw)
        val host = u.host.lowercase(Locale.ROOT)
        val path = u.path.orEmpty()
        val lower = path.lowercase(Locale.ROOT)
        if (host == "github.com" && Regex("^/[^/]+/[^/]+/releases/download/[^/]+/[^/]+$").matches(path)) return true
        if (host in setOf("objects.githubusercontent.com", "release-assets.githubusercontent.com") && path.length > 1) return true
        if (lower.substringAfterLast('/').substringAfterLast('.', "") in extensions) return true
        return u.rawQuery.orEmpty().split('&').any {
            it.lowercase(Locale.ROOT) in setOf("download=1", "download=true", "dl=1", "export=download")
        }
    }
}
