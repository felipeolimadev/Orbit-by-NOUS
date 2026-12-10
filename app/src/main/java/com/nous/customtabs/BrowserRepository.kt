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

    // Android package visibility/verified links may limit results; never enumerate all apps.
    suspend fun nativeAppsFor(uri: Uri): List<BrowserInfo> = withContext(Dispatchers.IO) {
        if (!WebUrlPolicy.isValid(uri.toString())) return@withContext emptyList()
        val browsers = providers().toSet()
        pm.queryIntentActivities(view(uri), PackageManager.MATCH_ALL).mapNotNull { r ->
            val a = r.activityInfo ?: return@mapNotNull null
            if (excluded(a.packageName) || a.packageName in browsers || !a.exported || !a.enabled ||
                !a.applicationInfo.enabled || handlesWeb(a.packageName, probe)) return@mapNotNull null
            runCatching { BrowserInfo(a.packageName, pm.getApplicationLabel(a.applicationInfo).toString(), pm.getApplicationIcon(a.applicationInfo), false) }.getOrNull()
        }.distinctBy { it.packageName }.sortedBy { it.appName.lowercase(Locale.ROOT) }
    }

    suspend fun canOpenExternal(pkg: String, uri: Uri, mode: TabPresentation): Boolean = withContext(Dispatchers.IO) {
        if (pkg.isBlank() || excluded(pkg) || !WebUrlPolicy.isValid(uri.toString()) || !handlesWeb(pkg, uri)) return@withContext false
        when (mode) {
            TabPresentation.NATIVE -> pkg !in providers() && !handlesWeb(pkg, probe)
            else -> false
        }
    }

    internal suspend fun appsForPreset(preset: SitePreset): List<BrowserInfo> = withContext(Dispatchers.IO) {
        // Only known package names are queried, then an actual URI is revalidated at dispatch.
        preset.packages.filterNot(::excluded).mapNotNull { pkg ->
            if (pkg in providers() || handlesWeb(pkg, probe)) return@mapNotNull null
            if (preset.hosts.none { handlesWeb(pkg, ("https://" + it).toUri()) }) return@mapNotNull null
            runCatching {
                val info = pm.getApplicationInfo(pkg, 0)
                if (!info.enabled) null else BrowserInfo(pkg, pm.getApplicationLabel(info).toString(), pm.getApplicationIcon(info), false)
            }.getOrNull()
        }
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
