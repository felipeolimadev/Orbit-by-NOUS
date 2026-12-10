package com.nous.customtabs

/** All link decisions are made before handing a URL to a browser. Pure policy;
 * Android package discovery is injected, and the engine never opens a network connection. */
internal interface LinkTargets {
    suspend fun browsers(raw: String): List<String>
    suspend fun nativeAvailable(raw: String, pkg: String): Boolean
    suspend fun hasNative(raw: String): Boolean
}

internal sealed interface LinkDecision {
    data class Open(val target: String, val raw: String, val mode: TabPresentation, val browser: Boolean = false) : LinkDecision
    data class Ask(val raw: String, val mode: TabPresentation, val preferred: String? = null, val download: Boolean = false) : LinkDecision
    data object Invalid : LinkDecision
    data object NoProvider : LinkDecision
}

/** Local, immutable analysis for both routing and contextual actions. */
internal data class LinkAnalysis(val original: String, val cleaned: String, val likelyDownload: Boolean) {
    fun selected(clean: Boolean): String = if (clean) cleaned else original

    companion object {
        fun inspect(raw: String): LinkAnalysis? {
            if (raw.length > 8192 || !WebUrlPolicy.isValid(raw)) return null
            val download = DownloadPolicy.likely(raw)
            return LinkAnalysis(raw, if (download) raw else WebUrlPolicy.clean(raw), download)
        }
    }
}

internal class OrbitLinkEngine(private val self: String, private val targets: LinkTargets) {
    suspend fun resolve(raw: String, prefs: OrbitPreferences): LinkDecision {
        val analysis = LinkAnalysis.inspect(raw) ?: return LinkDecision.Invalid
        val download = analysis.likelyDownload && prefs.downloadMode != DownloadMode.OFF
        val link = analysis.selected(prefs.stripTrackingParams)
        val rule = RoutingPolicy.match(link, prefs.rules)
        val mode = RoutingPolicy.presentation(prefs.presentation, rule)
        val candidates = targets.browsers(link).filter { it.isNotBlank() && it != self }.distinct()
        if (mode == TabPresentation.NATIVE) {
            val target = rule?.provider
            if (target != null && target != self && targets.nativeAvailable(link, target))
                return LinkDecision.Open(target, link, mode)
            val fallback = RoutingPolicy.nativeFallback(prefs.selectedBrowserPackage, candidates, prefs.allowRuleFallback)
            if (fallback != null) {
                if (download && prefs.downloadMode == DownloadMode.ASK)
                    return LinkDecision.Ask(link, TabPresentation.FULL, fallback, download = true)
                return LinkDecision.Open(fallback, link, TabPresentation.FULL, browser = download)
            }
            return LinkDecision.Ask(link, mode)
        }
        if (candidates.isEmpty() && !targets.hasNative(link)) return LinkDecision.NoProvider
        val target = RoutingPolicy.chooseProvider(self, prefs.selectedBrowserPackage, rule, candidates, prefs.allowRuleFallback)
        if (download && candidates.isNotEmpty()) {
            if (prefs.downloadMode == DownloadMode.ASK || mode == TabPresentation.ASK || target == null)
                return LinkDecision.Ask(link, mode, target, download = true)
            return LinkDecision.Open(target, link, mode, browser = true)
        }
        if (mode == TabPresentation.ASK || target == null) return LinkDecision.Ask(link, mode, target)
        return LinkDecision.Open(target, link, mode)
    }
}
