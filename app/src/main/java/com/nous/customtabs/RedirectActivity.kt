package com.nous.customtabs

import android.content.Intent
import androidx.core.net.toUri
import android.os.Bundle
import android.os.Build
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class RedirectActivity : ComponentActivity() {
    private val container get() = (application as NousApplication).container
    private var request: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleIntent(intent)
    }
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(incoming: Intent?) {
        container.pendingChoice.clear()
        container.pendingHost.clear()
        request?.cancel() // Newest link wins; no durable pending queue or URL logging.
        request = lifecycleScope.launch {
            try {
                val raw = incoming?.data?.toString()
                val prefs = if (incoming?.action == Intent.ACTION_VIEW && raw != null && WebUrlPolicy.isValid(raw)) container.preferences.snapshot() else null
                val result = if (prefs == null || raw == null) LinkDecision.Invalid else container.linkEngine.resolve(raw, prefs)
                when (result) {
                    LinkDecision.Invalid -> notifyFailure(R.string.invalid_web_link)
                    LinkDecision.NoProvider -> {
                        notifyFailure(R.string.select_browser_prompt)
                        startActivity(Intent(this@RedirectActivity, MainActivity::class.java))
                    }
                    is LinkDecision.Open -> launchTab(result, requireNotNull(prefs))
                    is LinkDecision.Ask -> {
                        val token = container.pendingChoice.offer(LinkChoice(result.raw.toUri(), requireNotNull(prefs), result.mode, result.preferred, result.download))
                        startActivity(Intent(this@RedirectActivity, LinkChooserActivity::class.java).putExtra(LinkChooserActivity.TOKEN, token))
                    }
                }
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (_: Exception) { notifyFailure(R.string.redirect_failed) }
            finishWithAnimation()
        }
    }

    private suspend fun launchTab(result: LinkDecision.Open, prefs: OrbitPreferences) {
        val opened = if (result.browser) TabLauncher.openBrowser(this, container, result.target, result.raw.toUri())
            else TabLauncher.open(this, container, result.target, result.raw.toUri(), prefs, result.mode)
        if (!opened)
            notifyFailure(R.string.redirect_failed)
    }
    private fun notifyFailure(message: Int) = Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    private fun finishWithAnimation() {
        finish()
        if (Build.VERSION.SDK_INT >= 34) overrideActivityTransition(OVERRIDE_TRANSITION_CLOSE, 0, 0)
        else @Suppress("DEPRECATION") overridePendingTransition(0, 0)
    }
}
