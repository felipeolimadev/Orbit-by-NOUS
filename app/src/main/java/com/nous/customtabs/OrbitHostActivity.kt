package com.nous.customtabs

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Intent
import android.os.Bundle
import android.os.PersistableBundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import com.felipeserver.nous.designsystem.components.*
import com.felipeserver.nous.designsystem.foundation.NousSpacing
import com.felipeserver.nous.designsystem.foundation.NousTheme
import com.felipeserver.nous.designsystem.patterns.NousScreenHeader
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/** The browser owns its Activity and URL. Host owns only the initial in-memory request.
 * A configuration change keeps the request through ViewModel, but a process death does not. */
class OrbitHostState : ViewModel() {
    internal var request: LinkChoice? = null
    internal var initialLaunchAttempted = false
}

class OrbitHostActivity : ComponentActivity() {
    companion object { const val TOKEN = "host_token" }
    private val container get() = (application as NousApplication).container
    private val hostState: OrbitHostState by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val request = hostState.request ?: container.pendingHost.take(intent.getStringExtra(TOKEN))
        if (request == null || request.presentation != TabPresentation.HOST ||
            !WebUrlPolicy.isValid(request.uri.toString()) || request.preferredProvider.isNullOrBlank()) {
            finish(); return
        }
        hostState.request = request
        val provider = requireNotNull(request.preferredProvider)
        setContent {
            NousTheme {
                val scope = rememberCoroutineScope()
                var opening by remember { mutableStateOf(false) }
                var failed by remember { mutableStateOf(false) }
                suspend fun open(mode: TabPresentation, hosted: Boolean = false) {
                    if (opening || isFinishing || isDestroyed) return
                    opening = true; failed = false
                    try {
                        failed = !TabLauncher.open(this@OrbitHostActivity, container, provider, request.uri,
                            request.preferences, mode, hosted = hosted) { !isFinishing && !isDestroyed }
                    } catch (e: CancellationException) { throw e }
                    catch (_: Exception) { failed = true }
                    finally { opening = false }
                }
                LaunchedEffect(Unit) {
                    if (!hostState.initialLaunchAttempted) {
                        withFrameNanos { }
                        hostState.initialLaunchAttempted = true
                        open(TabPresentation.ADAPTIVE, hosted = true)
                    }
                }
                // Portrait: controls in top ~40%; wide windows: start-side rail.
                // The browser may resize/cover this region. No overlay or embedded web engine.
                BoxWithConstraints(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
                    val wide = maxWidth >= 600.dp
                    val controls = if (wide) Modifier.fillMaxHeight().width(maxWidth * 0.39f)
                        else Modifier.fillMaxWidth().height(maxHeight * 0.41f)
                    Column(controls.align(Alignment.TopStart).verticalScroll(rememberScrollState()).padding(NousSpacing.md),
                        verticalArrangement = Arrangement.spacedBy(NousSpacing.sm)) {
                        NousScreenHeader(stringResource(R.string.mode_host))
                        Text(request.uri.host.orEmpty(), style = MaterialTheme.typography.titleMedium)
                        Text(stringResource(R.string.host_initial_notice), style = MaterialTheme.typography.bodySmall)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(NousSpacing.sm)) {
                            NousButton(onClick = { copy(request.uri.toString()) }, modifier = Modifier.weight(1f), style = NousButtonStyle.Secondary) { Text(stringResource(R.string.dock_copy)) }
                            NousButton(onClick = {
                                startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain")
                                    .putExtra(Intent.EXTRA_TEXT, request.uri.toString()), getString(R.string.action_share)))
                            }, modifier = Modifier.weight(1f), style = NousButtonStyle.Secondary) { Text(stringResource(R.string.dock_share)) }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(NousSpacing.sm)) {
                            NousButton(onClick = {
                                startActivity(Intent(this@OrbitHostActivity, LinkToolsActivity::class.java)
                                    .setAction(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, request.uri.toString()))
                            }, modifier = Modifier.weight(1f), style = NousButtonStyle.Secondary) { Text(stringResource(R.string.dock_more)) }
                            NousButton(onClick = {
                                scope.launch {
                                    opening = true
                                    try { failed = !TabLauncher.openBrowser(this@OrbitHostActivity, container, provider, request.uri) { !isFinishing && !isDestroyed } }
                                    catch (e: CancellationException) { throw e }
                                    catch (_: Exception) { failed = true }
                                    finally { opening = false }
                                }
                            }, enabled = !opening, modifier = Modifier.weight(1f), style = NousButtonStyle.Secondary) { Text(stringResource(R.string.dock_browser)) }
                        }
                        if (FolioBridge.available(this@OrbitHostActivity)) NousButton(onClick = {
                            if (!FolioBridge.open(this@OrbitHostActivity, request.uri)) Toast.makeText(this@OrbitHostActivity, R.string.folio_unavailable, Toast.LENGTH_SHORT).show()
                        }, modifier = Modifier.fillMaxWidth(), style = NousButtonStyle.Secondary) { Text(stringResource(R.string.action_folio)) }
                        if (failed) Text(stringResource(R.string.redirect_failed), color = MaterialTheme.colorScheme.error)
                        NousButton(onClick = { scope.launch { open(TabPresentation.ADAPTIVE, hosted = true) } }, enabled = !opening, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.host_reopen)) }
                        NousButton(onClick = { scope.launch { open(TabPresentation.FULL) } }, enabled = !opening, modifier = Modifier.fillMaxWidth(), style = NousButtonStyle.Secondary) { Text(stringResource(R.string.host_direct_fallback)) }
                        NousButton(onClick = { finish() }, style = NousButtonStyle.Text) { Text(stringResource(R.string.cancel_action)) }
                    }
                }
            }
        }
    }

    private fun copy(raw: String) {
        val manager = getSystemService(ClipboardManager::class.java) ?: return
        val clip = ClipData.newPlainText(getString(R.string.action_copy), raw)
        if (android.os.Build.VERSION.SDK_INT >= 33) clip.description.extras = PersistableBundle().apply { putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true) }
        manager.setPrimaryClip(clip)
        if (android.os.Build.VERSION.SDK_INT < 33) Toast.makeText(this, R.string.link_copied, Toast.LENGTH_SHORT).show()
    }
}
