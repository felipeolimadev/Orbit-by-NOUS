package com.nous.customtabs

import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import java.util.UUID

internal data class LinkChoice(val uri: Uri, val preferences: OrbitPreferences, val presentation: TabPresentation, val preferredProvider: String? = null, val download: Boolean = false, val browserOnly: Boolean = false)

/** Single in-memory request; never persisted or put in extras. Expired/newer requests cannot dispatch. */
class PendingChoice {
    private val handler = Handler(Looper.getMainLooper())
    private var pending: Pair<String, LinkChoice>? = null
    private var expiresAt = 0L
    private val expiry = Runnable { clear() }
    internal fun offer(choice: LinkChoice): String {
        clear()
        val token = UUID.randomUUID().toString()
        pending = token to choice
        expiresAt = SystemClock.elapsedRealtime() + 60_000L
        handler.postDelayed(expiry, 60_000L)
        return token
    }
    internal fun peek(token: String?): LinkChoice? =
        pending?.takeIf { it.first == token && SystemClock.elapsedRealtime() <= expiresAt }?.second
    internal fun remainingMillis(token: String?): Long = if (pending?.first == token) (expiresAt - SystemClock.elapsedRealtime()).coerceAtLeast(0L) else 0L
    internal fun take(token: String?): LinkChoice? = peek(token)?.also { clear() }
    internal fun cancel(token: String?) { if (pending?.first == token) clear() }
    internal fun clear() { handler.removeCallbacks(expiry); pending = null }
}
