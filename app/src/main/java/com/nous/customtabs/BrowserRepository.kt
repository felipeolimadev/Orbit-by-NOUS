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
            .filter { it != app.packageName }.distinct()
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

    suspend fun isBrowserAvailable(packageName: String): Boolean = withContext(Dispatchers.IO) {
        packageName in providers()
    }

    suspend fun candidatesFor(uri: Uri): List<String> = withContext(Dispatchers.IO) { providers().filter { handlesWeb(it, uri) } }

    suspend fun targetFor(selected: String?, uri: Uri): String? = withContext(Dispatchers.IO) {
        val candidates = providers().filter { handlesWeb(it, uri) }
        DispatchPolicy.choose(app.packageName, selected, candidates)
    }
}
