package com.nous.customtabs

import java.net.URI
import java.util.Locale

/** Conservative parser shared by incoming intent validation and URL cleaning. */
internal object WebUrlPolicy {
    private val tracking = setOf("utm_source", "utm_medium", "utm_campaign", "utm_term",
        "utm_content", "utm_id", "utm_source_platform", "utm_creative_format",
        "utm_marketing_tactic", "fbclid", "gclid", "igshid", "mc_cid", "mc_eid",
        "_ga", "_gl", "dclid", "msclkid", "twclid", "rdt_cid")
    private val sensitive = Regex("(^|[_-])(sig(nature)?|token|auth|authorization|credential|key|secret|code|state|nonce|expires|policy|hmac|hash|session|saml|ticket)([_-]|$)")
    private val sensitivePath = Regex("(^|/)(oauth2?|sso|login|signin|auth|callback|checkout|payment|reset|verify|download|signed)(/|$)", RegexOption.IGNORE_CASE)

    fun isValid(raw: String): Boolean = parse(raw) != null

    private fun parse(raw: String): URI? {
        val uri = try { URI(raw) } catch (_: java.net.URISyntaxException) { return null }
        if (uri.isOpaque || uri.scheme?.lowercase(Locale.ROOT) !in setOf("http", "https") ||
            uri.host.isNullOrBlank() || uri.rawUserInfo != null || uri.port !in -1..65535 ||
            uri.rawAuthority?.endsWith(':') == true || '\\' in raw) return null
        return uri
    }

    fun clean(raw: String): String {
        val uri = parse(raw) ?: return raw
        val query = uri.rawQuery ?: return raw
        if (query.isEmpty() || sensitivePath.containsMatchIn(uri.path.orEmpty())) return raw
        val segments = query.split('&')
        // Unknown syntax may hide a signature or a nonstandard query grammar.
        if (';' in query) return raw
        val names = segments.map { it.substringBefore('=') }
        if (names.any { name ->
                val lower = name.lowercase(Locale.ROOT)
                '%' in name || '+' in name || lower.startsWith("x-amz-") || lower.startsWith("x-goog-") ||
                    lower in setOf("s", "sp", "sv", "se", "sr", "sas", "jwt", "access_token", "id_token", "oauth_verifier", "redirect_uri", "redirect", "returnurl", "return_url") || sensitive.containsMatchIn(lower)
            }) return raw
        val retained = segments.filterIndexed { i, _ -> names[i].lowercase(Locale.ROOT) !in tracking }
        if (retained.size == segments.size) return raw
        val queryStart = raw.indexOf('?')
        val fragmentStart = raw.indexOf('#', queryStart + 1).let { if (it < 0) raw.length else it }
        return raw.substring(0, queryStart) +
            (if (retained.isEmpty()) "" else "?" + retained.joinToString("&")) + raw.substring(fragmentStart)
    }
}
