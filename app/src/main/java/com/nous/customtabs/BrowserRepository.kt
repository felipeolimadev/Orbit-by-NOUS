package com.nous.customtabs

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.net.Uri
import androidx.core.net.toUri
import androidx.browser.customtabs.CustomTabsService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

class BrowserRepository(context: Context) {
    data class BrowserInfo(val packageName: String, val appName: String, val icon: Drawable?, val supportsCustomTabs: Boolean = true)
    private val app = context.applicationContext
    private val pm = app.packageManager
    private fun view(uri: Uri) = Intent(Intent.ACTION_VIEW, uri).addCategory(Intent.CATEGORY_BROWSABLE)
    // LinkSheet is a link router, not a browsing engine. Avoid delegation loops.
    private fun excluded(pkg: String) = pkg == app.packageName || pkg == "com.nous.customtabs" || pkg.startsWith("com.nous.customtabs.") || pkg == "fe.linksheet" || pkg.startsWith("fe.linksheet.")
    private val probe = "https://example.com".toUri()

    // Unscoped web queries can be filtered by Android's default-browser/domain
    // resolution. Discover Custom Tabs services first, then check each package.
    private fun handlesWeb(pkg: String, uri: Uri): Boolean =
        pm.queryIntentActivities(view(uri).setPackage(pkg), PackageManager.MATCH_DEFAULT_ONLY).any {
            it.activityInfo?.let { a -> a.packageName == pkg && a.exported && a.enabled && a.applicationInfo.enabled } == true
        }

    private fun providers(): List<String> {
        val serviceIntent = Intent(CustomTabsService.ACTION_CUSTOM_TABS_CONNECTION)
        return pm.queryIntentServices(serviceIntent, 0)
            .mapNotNull { it.serviceInfo?.takeIf { s -> s.exported && s.enabled && s.applicationInfo.enabled }?.packageName }
            .filterNot(::excluded).distinct()
            .filter { handlesWeb(it, probe) }.sorted()
    }

    suspend fun getBrowsers(): List<BrowserInfo> = withContext(Dispatchers.IO) {
        providers().mapNotNull { pkg ->
            try {
                val info = pm.getApplicationInfo(pkg, 0)
                BrowserInfo(pkg, pm.getApplicationLabel(info).toString(), pm.getApplicationIcon(info))
            } catch (_: PackageManager.NameNotFoundException) { null }
        }.sortedWith(compareBy<BrowserInfo> { it.appName.lowercase(Locale.ROOT) }.thenBy { it.packageName })
    }

    private fun nativeInfo(pkg: String, browsers: Set<String>): BrowserInfo? {
        if (excluded(pkg) || pkg in browsers || handlesWeb(pkg, probe)) return null
        return runCatching {
            val info = pm.getApplicationInfo(pkg, 0)
            if (!info.enabled) null else BrowserInfo(pkg, pm.getApplicationLabel(info).toString(), pm.getApplicationIcon(info), false)
        }.getOrNull()
    }

    private fun nativeHandlers(uri: Uri, browsers: Set<String>): List<BrowserInfo> {
        // Android 12+ domain approval can filter an unscoped query. Recheck known
        // site packages with package-scoped intents, matching the actual URL.
        val discovered = pm.queryIntentActivities(view(uri), PackageManager.MATCH_DEFAULT_ONLY)
            .mapNotNull { it.activityInfo?.packageName }
        val known = SitePresets.packagesForHost(uri.host.orEmpty())
        return (discovered + known).distinct()
            .filter { !excluded(it) && it !in browsers && handlesWeb(it, uri) }
            .mapNotNull { nativeInfo(it, browsers) }
    }

    suspend fun nativeAppsFor(uri: Uri): List<BrowserInfo> = withContext(Dispatchers.IO) {
        if (!WebUrlPolicy.isValid(uri.toString())) return@withContext emptyList()
        nativeHandlers(uri, providers().toSet()).sortedBy { it.appName.lowercase(Locale.ROOT) }
    }

    suspend fun canOpenExternal(pkg: String, uri: Uri, mode: TabPresentation): Boolean = withContext(Dispatchers.IO) {
        if (mode != TabPresentation.NATIVE || pkg.isBlank() || excluded(pkg) ||
            !WebUrlPolicy.isValid(uri.toString()) || !handlesWeb(pkg, uri)) return@withContext false
        nativeInfo(pkg, providers().toSet()) != null
    }

    internal suspend fun appsForPreset(preset: SitePreset): List<BrowserInfo> = withContext(Dispatchers.IO) {
        // Installation is not proof of support for every link. A preset covers many
        // paths and subdomains; do not require a handler for the domain root.
        val browsers = providers().toSet()
        preset.packages.distinct().mapNotNull { nativeInfo(it, browsers) }
    }

    internal suspend fun nativeAppsForRule(host: String, path: String): List<BrowserInfo> = withContext(Dispatchers.IO) {
        val normalized = RoutingPolicy.normalizeHost(host) ?: return@withContext emptyList()
        if (!RoutingPolicy.validPath(path)) return@withContext emptyList()
        val uri = ("https://" + normalized + path).toUri()
        if (!WebUrlPolicy.isValid(uri.toString())) return@withContext emptyList()
        val browsers = providers().toSet()
        // A rule is a preference, not a guarantee that a particular URL resolves.
        // Include installed catalog matches even when the root/prefix itself has no handler.
        (nativeHandlers(uri, browsers) + SitePresets.packagesForHost(normalized).mapNotNull { nativeInfo(it, browsers) })
            .distinctBy { it.packageName }.sortedBy { it.appName.lowercase(Locale.ROOT) }
    }

    suspend fun isBrowserAvailable(packageName: String): Boolean = withContext(Dispatchers.IO) {
        packageName in providers()
    }

    suspend fun candidatesFor(uri: Uri): List<String> = withContext(Dispatchers.IO) { providers().filter { handlesWeb(it, uri) } }

    suspend fun targetFor(selected: String?, uri: Uri): String? = withContext(Dispatchers.IO) {
        val candidates = providers().filter { handlesWeb(it, uri) }
        DispatchPolicy.choose(app.packageName, selected, candidates)
    }
}
