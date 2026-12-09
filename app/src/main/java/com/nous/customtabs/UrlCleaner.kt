package com.nous.customtabs

import android.net.Uri

/**
 * Utility for stripping tracking parameters from URLs.
 * Preserves the rest of the query string while removing common tracking parameters.
 */
object UrlCleaner {

    // Common tracking parameter names to strip
    private val TRACKING_PARAMS = setOf(
        "utm_source",
        "utm_medium",
        "utm_campaign",
        "utm_term",
        "utm_content",
        "utm_id",
        "utm_source_platform",
        "utm_creative_format",
        "utm_marketing_tactic",
        "fbclid",
        "gclid",
        "igshid",
        "si",
        "mc_cid",
        "mc_eid",
        "_ga",
        "_gl",
        "dclid",
        "msclkid",
        "twclid",
        "rdt_cid",
        "ref",
        "referrer",
        "source",
        "origin"
    )

    /**
     * Strips tracking parameters from the given URI.
     * Returns a new URI with tracking params removed, preserving all other query parameters.
     * If no tracking params are present, returns the original URI.
     */
    fun clean(uri: Uri): Uri {
        val queryParams = uri.queryParameterNames
        if (queryParams.isNullOrEmpty()) {
            return uri
        }

        val hasTrackingParams = queryParams.any { TRACKING_PARAMS.contains(it.lowercase()) }
        if (!hasTrackingParams) {
            return uri
        }

        val builder = uri.buildUpon()
        builder.clearQuery()

        queryParams
            .filter { !TRACKING_PARAMS.contains(it.lowercase()) }
            .forEach { name ->
                val values = uri.getQueryParameters(name)
                values.forEach { value ->
                    builder.appendQueryParameter(name, value)
                }
            }

        return builder.build()
    }

    /**
     * Checks if the URI contains any tracking parameters.
     */
    fun hasTrackingParams(uri: Uri): Boolean {
        val queryParams = uri.queryParameterNames
        if (queryParams.isNullOrEmpty()) {
            return false
        }
        return queryParams.any { TRACKING_PARAMS.contains(it.lowercase()) }
    }
}
