package com.nous.customtabs

import android.animation.ValueAnimator
import android.app.Activity
import android.app.PendingIntent
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Color
import android.net.Uri
import android.widget.RemoteViews
import androidx.compose.ui.graphics.toArgb
import com.nous.customtabs.ui.artefact.OrbitDarkTokens
import com.nous.customtabs.ui.artefact.OrbitLightTokens
import androidx.browser.customtabs.CustomTabsIntent
import androidx.browser.customtabs.CustomTabColorSchemeParams
import com.nous.customtabs.ui.artefact.OrbitColorTokens
import java.util.UUID
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

internal object TabLauncher {
    suspend fun openBrowser(activity: Activity, container: AppContainer, target: String, uri: Uri, canLaunch: () -> Boolean = { true }): Boolean {
        if (!WebUrlPolicy.isValid(uri.toString()) || target == activity.packageName || target !in container.browsers.candidatesFor(uri)) return false
        currentCoroutineContext().ensureActive()
        return runCatching {
            check(canLaunch())
            activity.startActivity(Intent(Intent.ACTION_VIEW, uri).addCategory(Intent.CATEGORY_BROWSABLE).setPackage(target))
        }.isSuccess
    }

    suspend fun open(activity: Activity, container: AppContainer, target: String, uri: Uri,
             prefs: OrbitPreferences, mode: TabPresentation, canLaunch: () -> Boolean = { true }): Boolean {
        if (target.isBlank() || target == activity.packageName || !WebUrlPolicy.isValid(uri.toString())) return false
        if (mode.external) {
            if (!container.browsers.canOpenExternal(target, uri, mode)) return false
            currentCoroutineContext().ensureActive()
            return runCatching {
                check(canLaunch())
                activity.startActivity(Intent(Intent.ACTION_VIEW, uri).addCategory(Intent.CATEGORY_BROWSABLE).setPackage(target))
            }.isSuccess
        }
        if (mode !in setOf(TabPresentation.FULL, TabPresentation.ADAPTIVE)) return false
        if (target !in container.browsers.candidatesFor(uri)) return false
        val partial = mode == TabPresentation.ADAPTIVE
        val session = container.sessions.prepare(target, prefs.warmup, partial, prefs.actions)
        currentCoroutineContext().ensureActive()
        return runCatching {
            val builder = (if (session == null) CustomTabsIntent.Builder() else CustomTabsIntent.Builder(session))
                .setShowTitle(prefs.showTitle)
                .setUrlBarHidingEnabled(prefs.urlBarHiding)
                .setColorScheme(when (prefs.colorScheme) {
                    PreferencesRepository.ColorScheme.LIGHT -> CustomTabsIntent.COLOR_SCHEME_LIGHT
                    PreferencesRepository.ColorScheme.DARK -> CustomTabsIntent.COLOR_SCHEME_DARK
                    PreferencesRepository.ColorScheme.SYSTEM -> CustomTabsIntent.COLOR_SCHEME_SYSTEM
                })
                .setShareState(shareState(prefs.actions, prefs.shareState))
                .setOpenInBrowserButtonState(openInBrowserState(prefs.actions))
                .setCloseButtonPosition(CustomTabsIntent.CLOSE_BUTTON_POSITION_START)
                .setToolbarCornerRadiusDp(TOOLBAR_RADIUS_DP)
                .setCloseButtonIcon(closeIcon(activity))
            val dark = prefs.colorScheme == PreferencesRepository.ColorScheme.DARK ||
                prefs.colorScheme == PreferencesRepository.ColorScheme.SYSTEM &&
                (activity.resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK) == android.content.res.Configuration.UI_MODE_NIGHT_YES
            val palette = if (dark) OrbitDarkTokens else OrbitLightTokens
            // Browser owns the system navigation region. Request the same opaque surface as
            // RemoteViews, including the divider. Partial tabs may ignore these parameters.
            // Do not alter the caller's task, window flags or gesture navigation.
            builder.setDefaultColorSchemeParams(chromeColors(palette))
                .setColorSchemeParams(CustomTabsIntent.COLOR_SCHEME_LIGHT, chromeColors(OrbitLightTokens))
                .setColorSchemeParams(CustomTabsIntent.COLOR_SCHEME_DARK, chromeColors(OrbitDarkTokens))
            val metrics = activity.windowManager.currentWindowMetrics
            val bounds = metrics.bounds
            val insets = metrics.windowInsets.getInsetsIgnoringVisibility(android.view.WindowInsets.Type.systemBars())
            val height = (bounds.height() - insets.top - insets.bottom).coerceAtLeast(1)
            val width = (bounds.width() - insets.left - insets.right).coerceAtLeast(1)
            when (mode) {
                TabPresentation.ADAPTIVE -> {
                    builder.setActivitySideSheetBreakpointDp(600)
                    builder.setInitialActivityWidthPx((width * 0.65f).toInt().coerceAtLeast(1))
                    builder.setInitialActivityHeightPx((height * 0.7f).toInt().coerceAtLeast(1))
                }
                else -> Unit
            }
            if (prefs.animations && ValueAnimator.areAnimatorsEnabled()) {
                builder.setStartAnimations(activity, R.anim.orbit_enter, R.anim.orbit_exit)
                    .setExitAnimations(activity, R.anim.orbit_enter, R.anim.orbit_exit)
            }
            if (prefs.actions) {
                val folio = FolioBridge.available(activity)
                // Keep the browser menu useful even when the secondary toolbar is ignored.
                builder.addMenuItem(activity.getString(R.string.action_copy), pending(activity, OrbitActionActivity.COPY))
                builder.addMenuItem(activity.getString(R.string.action_rule), pending(activity, OrbitActionActivity.RULE))
                builder.addMenuItem(activity.getString(R.string.action_open_with), pending(activity, OrbitActionActivity.OPEN_WITH))
                builder.addMenuItem(activity.getString(R.string.open_in_browser), pending(activity, OrbitActionActivity.BROWSER_HANDOFF))
                val remote = RemoteViews(activity.packageName, R.layout.orbit_secondary_toolbar)
                val bg = palette.surface.toArgb()
                val fg = palette.ink.toArgb()
                remote.setInt(R.id.orbit_dock, "setBackgroundColor", bg)
                remote.setInt(R.id.orbit_dock_divider, "setBackgroundColor", palette.border.toArgb())
                val ids = intArrayOf(R.id.orbit_toolbar_copy, R.id.orbit_toolbar_share, R.id.orbit_toolbar_folio, R.id.orbit_toolbar_more)
                val icons = intArrayOf(R.id.orbit_icon_copy, R.id.orbit_icon_share, R.id.orbit_icon_folio, R.id.orbit_icon_more)
                val labels = intArrayOf(R.id.orbit_label_copy, R.id.orbit_label_share, R.id.orbit_label_folio, R.id.orbit_label_more)
                labels.forEach { remote.setTextColor(it, fg) }
                icons.forEach { remote.setInt(it, "setColorFilter", palette.accent.toArgb()) }
                if (!folio) {
                    remote.setTextViewText(R.id.orbit_label_folio, activity.getString(R.string.dock_browser))
                    remote.setImageViewResource(R.id.orbit_icon_folio, R.drawable.orbit_dock_browser)
                    remote.setContentDescription(R.id.orbit_toolbar_folio, activity.getString(R.string.open_in_browser))
                }
                builder.setSecondaryToolbarViews(remote, ids, pending(activity, if (folio) OrbitActionActivity.DOCK else OrbitActionActivity.DOCK_NO_FOLIO))
            }
            val tab = builder.build()
            applyScrollResize(tab.intent, mode, prefs.expandOnScroll)
            tab.intent.setPackage(target)
            tab.intent.addCategory(Intent.CATEGORY_BROWSABLE)
            check(canLaunch())
            tab.launchUrl(activity, uri)
        }.isSuccess
    }

    // Chromium extension, not a stable AndroidX Browser API. Unsupported providers
    // ignore it. The browser owns the gesture and retains the current page/session.
    internal const val EXTRA_SCROLL_CONTENT_RESIZE = "androidx.browser.customtabs.extra.ACTIVITY_SCROLL_CONTENT_RESIZE"

    internal fun applyScrollResize(intent: Intent, mode: TabPresentation, enabled: Boolean) {
        if (mode == TabPresentation.ADAPTIVE) {
            intent.putExtra(EXTRA_SCROLL_CONTENT_RESIZE, enabled)
        } else {
            intent.removeExtra(EXTRA_SCROLL_CONTENT_RESIZE)
        }
    }

    // AndroidX Browser caps partial-tab toolbar corner radius at 16dp.
    internal const val TOOLBAR_RADIUS_DP = 16

    internal fun shareState(actions: Boolean, requested: Boolean): Int =
        if (!actions && requested) CustomTabsIntent.SHARE_STATE_ON else CustomTabsIntent.SHARE_STATE_OFF

    // This API requests the toolbar button state only; browser-owned menu entries may remain.
    internal fun openInBrowserState(actions: Boolean): Int =
        if (actions) CustomTabsIntent.OPEN_IN_BROWSER_STATE_OFF else CustomTabsIntent.OPEN_IN_BROWSER_STATE_DEFAULT

    // Native 24dp close glyph, matching Lucide X geometry.
    private fun closeIcon(activity: Activity): Bitmap {
        val px = (24f * activity.resources.displayMetrics.density).toInt().coerceAtLeast(1)
        val bitmap = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.scale(px / 24f, px / 24f)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            strokeWidth = 1.75f
            strokeCap = Paint.Cap.ROUND
        }
        canvas.drawLine(6f, 6f, 18f, 18f, paint)
        canvas.drawLine(18f, 6f, 6f, 18f, paint)
        return bitmap
    }

    internal fun chromeColors(palette: OrbitColorTokens): CustomTabColorSchemeParams {
        val surface = palette.surface.toArgb()
        return CustomTabColorSchemeParams.Builder()
            .setToolbarColor(surface)
            .setSecondaryToolbarColor(surface)
            .setNavigationBarColor(surface)
            .setNavigationBarDividerColor(surface)
            .build()
    }

    // Browser supplies current URL as fill-in data. Explicit private component and fixed action;
    // no URL or credentials in the token. Unique identifier avoids collisions between tabs.
    internal fun pending(activity: Activity, action: String): PendingIntent {
        val intent = Intent(activity, OrbitActionActivity::class.java)
            .setAction(action).setIdentifier(UUID.randomUUID().toString())
            // PendingIntent is delivered outside our Activity context. Never reuse the main Orbit task.
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS)
        return PendingIntent.getActivity(activity, 0, intent, PendingIntent.FLAG_MUTABLE)
    }
}
