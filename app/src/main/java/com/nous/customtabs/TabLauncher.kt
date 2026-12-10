package com.nous.customtabs

import android.animation.ValueAnimator
import android.app.Activity
import android.app.PendingIntent
import android.content.Intent
import android.net.Uri
import android.widget.RemoteViews
import androidx.compose.ui.graphics.toArgb
import com.felipeserver.nous.designsystem.foundation.NousDarkPalette
import com.felipeserver.nous.designsystem.foundation.NousLightPalette
import androidx.browser.customtabs.CustomTabsIntent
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
             prefs: OrbitPreferences, mode: TabPresentation, hosted: Boolean = false, canLaunch: () -> Boolean = { true }): Boolean {
        if (target.isBlank() || target == activity.packageName || !WebUrlPolicy.isValid(uri.toString())) return false
        if (mode == TabPresentation.HOST) {
            if (target !in container.browsers.candidatesFor(uri)) return false
            currentCoroutineContext().ensureActive()
            return runCatching {
                check(canLaunch())
                val token = container.pendingHost.offer(LinkChoice(uri, prefs, mode, target))
                try {
                    activity.startActivity(Intent(activity, OrbitHostActivity::class.java).putExtra(OrbitHostActivity.TOKEN, token))
                } catch (e: Exception) {
                    container.pendingHost.cancel(token)
                    throw e
                }
            }.isSuccess
        }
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
        val session = container.sessions.prepare(target, prefs.warmup, partial, prefs.actions || hosted)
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
                .setShareState(if (prefs.shareState) CustomTabsIntent.SHARE_STATE_ON else CustomTabsIntent.SHARE_STATE_OFF)
            val metrics = activity.windowManager.currentWindowMetrics
            val bounds = metrics.bounds
            val insets = metrics.windowInsets.getInsetsIgnoringVisibility(android.view.WindowInsets.Type.systemBars())
            val height = (bounds.height() - insets.top - insets.bottom).coerceAtLeast(1)
            val width = (bounds.width() - insets.left - insets.right).coerceAtLeast(1)
            when (mode) {
                TabPresentation.ADAPTIVE -> {
                    builder.setActivitySideSheetBreakpointDp(600)
                    if (hosted) builder.setBackgroundInteractionEnabled(true)
                    builder.setInitialActivityWidthPx((width * (if (hosted) 0.60f else 0.65f)).toInt().coerceAtLeast(1))
                    builder.setInitialActivityHeightPx((height * (if (hosted) 0.58f else 0.7f)).toInt().coerceAtLeast(1))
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
                builder.addMenuItem(activity.getString(R.string.orbit_actions_title), pending(activity, OrbitActionActivity.MORE))
                builder.addMenuItem(activity.getString(R.string.action_copy), pending(activity, OrbitActionActivity.COPY))
                builder.addMenuItem(activity.getString(R.string.action_rule), pending(activity, OrbitActionActivity.RULE))
                builder.addMenuItem(activity.getString(R.string.action_open_with), pending(activity, OrbitActionActivity.OPEN_WITH))
                builder.addMenuItem(activity.getString(R.string.open_in_browser), pending(activity, OrbitActionActivity.BROWSER_HANDOFF))
                if (!hosted) {
                val remote = RemoteViews(activity.packageName, R.layout.orbit_secondary_toolbar)
                val dark = prefs.colorScheme == PreferencesRepository.ColorScheme.DARK ||
                    prefs.colorScheme == PreferencesRepository.ColorScheme.SYSTEM &&
                    (activity.resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK) == android.content.res.Configuration.UI_MODE_NIGHT_YES
                val palette = if (dark) NousDarkPalette else NousLightPalette
                val bg = palette.surface.toArgb()
                val fg = palette.ink.toArgb()
                remote.setInt(R.id.orbit_dock, "setBackgroundColor", bg)
                remote.setInt(R.id.orbit_dock_divider, "setBackgroundColor", palette.border.toArgb())
                val ids = intArrayOf(R.id.orbit_toolbar_copy, R.id.orbit_toolbar_share, R.id.orbit_toolbar_folio, R.id.orbit_toolbar_more)
                val icons = intArrayOf(R.id.orbit_icon_copy, R.id.orbit_icon_share, R.id.orbit_icon_folio, R.id.orbit_icon_more)
                val labels = intArrayOf(R.id.orbit_label_copy, R.id.orbit_label_share, R.id.orbit_label_folio, R.id.orbit_label_more)
                labels.forEach { remote.setTextColor(it, fg) }
                icons.forEach { remote.setInt(it, "setColorFilter", palette.olive.toArgb()) }
                if (!folio) {
                    remote.setTextViewText(R.id.orbit_label_folio, activity.getString(R.string.dock_browser))
                    remote.setImageViewResource(R.id.orbit_icon_folio, R.drawable.orbit_dock_browser)
                    remote.setContentDescription(R.id.orbit_toolbar_folio, activity.getString(R.string.open_in_browser))
                }
                builder.setSecondaryToolbarViews(remote, ids, pending(activity, if (folio) OrbitActionActivity.DOCK else OrbitActionActivity.DOCK_NO_FOLIO))
                }
            }
            val tab = builder.build()
            tab.intent.setPackage(target)
            tab.intent.addCategory(Intent.CATEGORY_BROWSABLE)
            check(canLaunch())
            tab.launchUrl(activity, uri)
        }.isSuccess
    }

    // Browser supplies current URL as fill-in data. Explicit private component and fixed action;
    // no URL or credentials in the token. Unique identifier avoids collisions between tabs.
    private fun pending(activity: Activity, action: String): PendingIntent {
        val intent = Intent(activity, OrbitActionActivity::class.java)
            .setAction(action).setIdentifier(UUID.randomUUID().toString())
        return PendingIntent.getActivity(activity, 0, intent, PendingIntent.FLAG_MUTABLE)
    }
}
