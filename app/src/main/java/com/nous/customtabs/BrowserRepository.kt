package com.nous.customtabs

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.graphics.drawable.Drawable
import android.net.Uri
import androidx.browser.customtabs.CustomTabsService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Data model representing a browser app capable of handling HTTPS links.
 * @param packageName The browser's package name.
 * @param appName The browser's human-readable application name.
 * @param icon The browser's launcher icon (nullable).
 * @param supportsCustomTabs Whether the browser supports Custom Tabs service.
 */
data class BrowserInfo(
    val packageName: String,
    val appName: String,
    val icon: Drawable?,
    val supportsCustomTabs: Boolean
)

/**
 * Repository for discovering browsers that can handle HTTPS links via Chrome Custom Tabs.
 * Queries PackageManager for apps handling ACTION_VIEW with https scheme and CATEGORY_BROWSABLE.
 * Filters out the app's own package to prevent redirect loops.
 * Sorts browsers with Custom Tabs support first, then alphabetically by app name.
 */
class BrowserRepository(private val context: Context) {

    private val packageManager: PackageManager = context.packageManager
    private val selfPackageName: String = context.packageName

    /**
     * Returns a sorted list of [BrowserInfo] for all browsers supporting HTTPS links.
     * Custom Tabs-capable browsers appear first, then alphabetically by name.
     */
    suspend fun getBrowsers(): List<BrowserInfo> = withContext(Dispatchers.IO) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com")).apply {
            addCategory(Intent.CATEGORY_BROWSABLE)
        }

        // Query activities that can handle https links with BROWSABLE category
        val activities = packageManager.queryIntentActivities(
            intent,
            PackageManager.MATCH_ALL
        )

        // Query services that support Custom Tabs
        val customTabsIntent = Intent(CustomTabsService.ACTION_CUSTOM_TABS_CONNECTION)
        val customTabsServices = packageManager.queryIntentServices(
            customTabsIntent,
            PackageManager.MATCH_ALL
        )
        val customTabsPackages = customTabsServices.map { it.serviceInfo.packageName }.toSet()

        activities
            .filter { resolveInfo ->
                val pkg = resolveInfo.activityInfo.packageName
                // Anti-loop: exclude our own package
                pkg != selfPackageName
            }
            .map { resolveInfo ->
                val pkg = resolveInfo.activityInfo.packageName
                val appName = resolveInfo.loadLabel(packageManager).toString()
                val icon = resolveInfo.loadIcon(packageManager)
                val supportsCustomTabs = customTabsPackages.contains(pkg)
                BrowserInfo(pkg, appName, icon, supportsCustomTabs)
            }
            .sortedWith(
                compareByDescending<BrowserInfo> { it.supportsCustomTabs }
                    .thenBy { it.appName.lowercase() }
            )
    }

    /**
     * Returns the first browser that supports Custom Tabs, or null if none found.
     * Useful for fallback when no user preference is set.
     */
    suspend fun getFirstCustomTabsBrowser(): BrowserInfo? = getBrowsers().firstOrNull { it.supportsCustomTabs }

    /**
     * Checks if a specific package is still installed and can handle HTTPS links.
     */
    suspend fun isBrowserAvailable(packageName: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val info = packageManager.getPackageInfo(packageName, 0)
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com")).apply {
                addCategory(Intent.CATEGORY_BROWSABLE)
                setPackage(packageName)
            }
            val resolveInfo = packageManager.resolveActivity(intent, PackageManager.MATCH_ALL)
            resolveInfo != null
        } catch (e: PackageManager.NameNotFoundException) {
            false
        }
    }
}
