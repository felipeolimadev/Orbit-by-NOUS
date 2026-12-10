package com.nous.customtabs

import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Handler
import android.os.Looper
import androidx.browser.customtabs.CustomTabsCallback
import androidx.browser.customtabs.CustomTabsClient
import androidx.browser.customtabs.CustomTabsServiceConnection
import androidx.browser.customtabs.CustomTabsSession
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull

enum class SessionStatus { IDLE, CONNECTING, READY, UNAVAILABLE }

/** Main-thread confined; one bounded provider/session, no speculative URL transmission. */
class TabSessions(context: Context) {
    private val app = context.applicationContext
    private val handler = Handler(Looper.getMainLooper())
    private var connection: CustomTabsServiceConnection? = null
    private var provider: String? = null
    private var session: CustomTabsSession? = null
    private val mutableStatus = MutableStateFlow(SessionStatus.IDLE)
    val status = mutableStatus.asStateFlow()
    private val expiry = Runnable {
        val wasConnecting = status.value == SessionStatus.CONNECTING
        clear()
        if (wasConnecting) mutableStatus.value = SessionStatus.UNAVAILABLE
    }
    init {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addDataScheme("package")
        }
        ContextCompat.registerReceiver(app, object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                if (intent.data?.schemeSpecificPart == provider) clear()
            }
        }, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
    }

    fun clear() {
        handler.removeCallbacks(expiry)
        val previous = connection
        connection = null
        provider = null
        session = null
        previous?.let { runCatching { app.unbindService(it) } }
        mutableStatus.value = SessionStatus.IDLE
    }

    fun warm(packageName: String) = connect(packageName, true)

    private fun connect(packageName: String, warmup: Boolean) {
        if (packageName.isBlank() || packageName == app.packageName) return
        if (provider == packageName && connection != null) {
            if (session != null) renew()
            return
        }
        clear()
        provider = packageName
        mutableStatus.value = SessionStatus.CONNECTING
        val service = object : CustomTabsServiceConnection() {
            override fun onCustomTabsServiceConnected(name: ComponentName, client: CustomTabsClient) {
                if (connection !== this || name.packageName != provider) return
                if (warmup) runCatching { client.warmup(0L) }
                val created = runCatching { client.newSession(object : CustomTabsCallback() {}) }.getOrNull()
                if (created == null) { unavailable(this); return }
                session = created
                mutableStatus.value = SessionStatus.READY
                renew()
            }
            override fun onServiceDisconnected(name: ComponentName) { unavailable(this) }
            override fun onBindingDied(name: ComponentName) { unavailable(this) }
            override fun onNullBinding(name: ComponentName) { unavailable(this) }
        }
        connection = service
        if (!runCatching { CustomTabsClient.bindCustomTabsService(app, packageName, service) }.getOrDefault(false)) {
            unavailable(service)
        } else if (session == null) {
            handler.postDelayed(expiry, 3_000L)
        }
    }

    private fun unavailable(service: CustomTabsServiceConnection) {
        if (connection !== service) return
        clear()
        mutableStatus.value = SessionStatus.UNAVAILABLE
    }

    private fun renew() {
        handler.removeCallbacks(expiry)
        handler.postDelayed(expiry, 300_000L)
    }

    /** Plain full tabs need not wait for a cold connection. Enhanced requests may wait asynchronously
     * for a short bounded interval because several browsers require a session for this feature. */
    suspend fun prepare(packageName: String, warmup: Boolean, partial: Boolean, actions: Boolean = false): CustomTabsSession? {
        if (!warmup && !partial && !actions) return null
        connect(packageName, warmup)
        if ((partial || actions) && provider == packageName && status.value == SessionStatus.CONNECTING) {
            withTimeoutOrNull(if (actions) 800L else 400L) { status.first { it != SessionStatus.CONNECTING } }
        }
        return session?.takeIf { provider == packageName }?.also { renew() }
    }
}
