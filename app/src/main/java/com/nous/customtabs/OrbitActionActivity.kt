package com.nous.customtabs

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.os.Bundle
import android.os.PersistableBundle
import android.content.ClipDescription
import androidx.compose.runtime.*
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.lifecycleScope
import com.felipeserver.nous.designsystem.components.*
import com.felipeserver.nous.designsystem.foundation.NousSpacing
import com.felipeserver.nous.designsystem.foundation.NousTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.util.UUID

class OrbitActionActivity : ComponentActivity() {
    companion object {
        const val COPY = "com.nous.customtabs.COPY"
        const val SHARE = "com.nous.customtabs.SHARE"
        const val OPEN_WITH = "com.nous.customtabs.OPEN_WITH"
        const val RULE = "com.nous.customtabs.RULE"
    }
    private val container get() = (application as NousApplication).container
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val uri = intent.data
        val action = intent.action
        if (savedInstanceState != null || uri == null || !WebUrlPolicy.isValid(uri.toString()) ||
            action !in setOf(COPY, SHARE, OPEN_WITH, RULE)) { fail(); return }
        val clean = UrlCleaner.clean(uri)
        lifecycleScope.launch {
            try {
                val prefs = container.preferences.snapshot()
                if (!prefs.actions) { fail(); return@launch }
                when (action) {
                    COPY -> {
                        val clipboard = getSystemService(ClipboardManager::class.java) ?: run { fail(); return@launch }
                        val clip = ClipData.newPlainText(getString(R.string.action_copy), clean.toString())
                        if (android.os.Build.VERSION.SDK_INT >= 33) {
                            clip.description.extras = PersistableBundle().apply { putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true) }
                        }
                        clipboard.setPrimaryClip(clip)
                        if (android.os.Build.VERSION.SDK_INT < 33) Toast.makeText(this@OrbitActionActivity, R.string.link_copied, Toast.LENGTH_SHORT).show()
                        finish()
                    }
                    SHARE -> {
                        startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, clean.toString()), getString(R.string.action_share)))
                        finish()
                    }
                    OPEN_WITH -> {
                        val token = container.pendingChoice.offer(LinkChoice(uri, prefs, TabPresentation.FULL))
                        startActivity(Intent(this@OrbitActionActivity, LinkChooserActivity::class.java).putExtra(LinkChooserActivity.TOKEN, token))
                        finish()
                    }
                    RULE -> {
                        val host = RoutingPolicy.normalizeHost(uri.host.orEmpty()) ?: run { fail(); return@launch }
                        setContent {
                            NousTheme {
                                var saving by remember { mutableStateOf(false) }
                                Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(NousSpacing.lg),
                                    verticalArrangement = Arrangement.spacedBy(NousSpacing.md)) {
                                    Text(stringResource(R.string.rule_confirm, host))
                                    NousButton(onClick = {
                                        if (saving) return@NousButton
                                        saving = true
                                        lifecycleScope.launch {
                                            try {
                                                container.preferences.editRules { rules ->
                                                    if (rules.any { it.host == host && !it.includeSubdomains && it.pathPrefix.isEmpty() }) rules else rules + DomainRule(UUID.randomUUID().toString(), host)
                                                }
                                                Toast.makeText(this@OrbitActionActivity, R.string.rule_saved, Toast.LENGTH_SHORT).show()
                                                finish()
                                            } catch (e: CancellationException) { throw e }
                                            catch (_: Exception) { fail() }
                                        }
                                    }, enabled = !saving) { Text(stringResource(R.string.save_rule)) }
                                    NousButton(onClick = { finish() }, style = NousButtonStyle.Secondary) { Text(stringResource(R.string.cancel_action)) }
                                }
                            }
                        }
                    }
                }
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { fail() }
        }
    }
    private fun fail() { Toast.makeText(this, R.string.action_unavailable, Toast.LENGTH_SHORT).show(); finish() }
}
