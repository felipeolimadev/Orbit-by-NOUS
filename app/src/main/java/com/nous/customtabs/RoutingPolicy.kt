package com.nous.customtabs

import java.net.IDN
import java.net.URI
import java.util.Locale

enum class TabPresentation { DEFAULT, FULL, BOTTOM, SIDE, ASK }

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
