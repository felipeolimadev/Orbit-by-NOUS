package com.nous.customtabs

import java.net.IDN
import java.net.URI
import java.util.Locale

enum class TabPresentation {
    DEFAULT, FULL, ADAPTIVE, ASK, NATIVE;
    val external get() = this == NATIVE
    companion object {
        fun fromStored(value: String?): TabPresentation? = when (value) {
            "BOTTOM", "SIDE", "HOST" -> ADAPTIVE
            "BROWSER" -> FULL
            else -> entries.firstOrNull { it.name == value }
        }
    }
}

data class DomainRule(
    val id: String,
    val host: String,
    val includeSubdomains: Boolean = false,
    val pathPrefix: String = "",
    val provider: String? = null,
    val presentation: TabPresentation = TabPresentation.DEFAULT,
    val enabled: Boolean = true
)

internal object RoutingPolicy {
    const val MAX_RULES = 100

    fun normalizeHost(value: String): String? = try {
        IDN.toASCII(value.trim().removeSuffix("."), IDN.USE_STD3_ASCII_RULES)
            .lowercase(Locale.ROOT).takeIf { it.isNotEmpty() && it.length <= 253 &&
                it.split('.').all { part -> part.isNotEmpty() && part.length <= 63 } }
    } catch (_: IllegalArgumentException) { null }

    // Extract only the normalized host. Never persist pasted query, fragment or user info.
    fun siteFromInput(value: String): String? {
        val input = value.trim()
        if (input.isEmpty() || input.length > 8192 || '\\' in input) return null
        val raw = if (input.contains("://")) input else "https://$input"
        val uri = runCatching { URI(raw) }.getOrNull() ?: return null
        if (uri.scheme?.lowercase(Locale.ROOT) !in setOf("http", "https") || uri.rawUserInfo != null || uri.isOpaque || uri.port !in -1..65535 || uri.rawAuthority?.endsWith(':') == true) return null
        return normalizeHost(uri.host ?: return null)
    }

    fun sameScope(a: DomainRule, b: DomainRule): Boolean =
        a.host == b.host && a.includeSubdomains == b.includeSubdomains && a.pathPrefix == b.pathPrefix

    fun overlaps(a: DomainRule, b: DomainRule): Boolean {
        if (!a.enabled || !b.enabled) return false
        val hosts = a.host == b.host || a.includeSubdomains && b.host.endsWith("." + a.host) ||
            b.includeSubdomains && a.host.endsWith("." + b.host)
        val paths = a.pathPrefix.isEmpty() || b.pathPrefix.isEmpty() || a.pathPrefix == b.pathPrefix ||
            a.pathPrefix.startsWith(b.pathPrefix + "/") || b.pathPrefix.startsWith(a.pathPrefix + "/")
        return hosts && paths
    }

    fun upsert(existing: List<DomainRule>, draft: DomainRule, acceptOverlap: Boolean, preferFirst: Boolean): List<DomainRule> {
        val normalized = requireNotNull(normalize(draft))
        require(existing.none { it.id != normalized.id && sameScope(it, normalized) })
        require(acceptOverlap || existing.none { it.id != normalized.id && overlaps(it, normalized) })
        val updated = if (existing.any { it.id == normalized.id }) existing.map { if (it.id == normalized.id) normalized else it } else existing + normalized
        require(updated.size <= MAX_RULES)
        if (!preferFirst) return updated
        // Move only before first overlapping rule, preserving all unrelated priorities.
        val currentIndex = updated.indexOfFirst { it.id == normalized.id }
        val firstOverlap = updated.indexOfFirst { it.id != normalized.id && overlaps(it, normalized) }
        if (firstOverlap < 0 || currentIndex < firstOverlap) return updated
        val rest = updated.filterNot { it.id == normalized.id }.toMutableList()
        val index = rest.indexOfFirst { overlaps(it, normalized) }
        rest.add(index, normalized)
        return rest
    }

    private fun safePath(value: String): Boolean =
        !value.split('/').any { it == "." || it == ".." } &&
            !Regex("%(?:2e|2f|5c)", RegexOption.IGNORE_CASE).containsMatchIn(value) && '\\' !in value

    fun validPath(value: String): Boolean = value.isEmpty() ||
        (value.startsWith("/") && value.length <= 512 && safePath(value) && value.none { it.isWhitespace() || it == '?' || it == '#' } &&
            runCatching { URI("https://example.com$value").rawPath == value }.getOrDefault(false))

    fun normalize(rule: DomainRule): DomainRule? {
        val host = normalizeHost(rule.host) ?: return null
        if (rule.id.isBlank() || rule.id.length > 100 || !validPath(rule.pathPrefix)) return null
        if (rule.provider != null && (rule.provider.length > 255 || !rule.provider.matches(Regex("[A-Za-z0-9_]+(\\.[A-Za-z0-9_]+)+")))) return null
        if (rule.presentation == TabPresentation.NATIVE && rule.provider == null) return null
        return rule.copy(host = host, pathPrefix = rule.pathPrefix.trimEnd('/'))
    }

    fun match(raw: String, rules: List<DomainRule>): DomainRule? {
        val uri = runCatching { URI(raw) }.getOrNull() ?: return null
        if (uri.scheme?.lowercase(Locale.ROOT) !in setOf("http", "https") || uri.rawUserInfo != null) return null
        val host = normalizeHost(uri.host ?: return null) ?: return null
        val path = uri.rawPath.orEmpty().ifEmpty { "/" }
        return rules.firstOrNull { rule ->
            rule.enabled && (host == rule.host || rule.includeSubdomains && host.endsWith("." + rule.host)) &&
                (rule.pathPrefix.isEmpty() || safePath(path) && (path == rule.pathPrefix || path.startsWith(rule.pathPrefix + "/")))
        }
    }

    // Native routing requires an explicit per-site package. Missing targets cannot
    // silently hand the URL to another native application.
    fun nativeFallback(global: String?, allowed: List<String>, enabled: Boolean): String? =
        global?.takeIf { enabled && it in allowed }

    fun chooseProvider(self: String, global: String?, rule: DomainRule?, allowed: List<String>, allowFallback: Boolean): String? {
        val candidates = allowed.filter { it.isNotBlank() && it != self }
        val target = rule?.provider
        if (target != null) {
            if (target in candidates) return target
            return global?.takeIf { allowFallback && it in candidates }
        }
        return DispatchPolicy.choose(self, global, candidates)
    }

    fun presentation(global: TabPresentation, rule: DomainRule?): TabPresentation =
        rule?.presentation?.takeUnless { it == TabPresentation.DEFAULT } ?: global
}
