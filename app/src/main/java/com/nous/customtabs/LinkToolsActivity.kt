package com.nous.customtabs

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Bundle
import android.os.PersistableBundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.stringResource
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.felipeserver.nous.designsystem.components.NousButton
import com.felipeserver.nous.designsystem.components.NousButtonStyle
import com.felipeserver.nous.designsystem.components.NousCard
import com.felipeserver.nous.designsystem.components.NousTextField
import com.felipeserver.nous.designsystem.foundation.NousSpacing
import com.felipeserver.nous.designsystem.foundation.NousTheme
import com.felipeserver.nous.designsystem.patterns.NousScreenHeader
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LinkToolsActivity : ComponentActivity() {
    private val container get() = (application as NousApplication).container
    private val viewModel: MainViewModel by viewModels { MainViewModel.Factory(container) }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val initial = when {
            intent.action == Intent.ACTION_SEND && intent.type == "text/plain" -> runCatching { intent.getStringExtra(Intent.EXTRA_TEXT) }.getOrNull().orEmpty().trim()
            else -> ""
        }.let { if (it.length <= 8192) it else "" }
        viewModel.loadBrowsers()
        setContent {
            NousTheme {
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                var input by remember { mutableStateOf(initial) }
                var editing by remember { mutableStateOf(false) }
                var details by remember { mutableStateOf(false) }
                var qr by remember { mutableStateOf<Bitmap?>(null) }
                var generating by remember { mutableStateOf(false) }
                val scope = rememberCoroutineScope()
                val valid = WebUrlPolicy.isValid(input.trim())
                val uri = if (valid) input.trim().toUri() else null
                val cleaned = uri?.let { UrlCleaner.clean(it) }
                val host = uri?.host?.let { RoutingPolicy.normalizeHost(it) }
                Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).imePadding().verticalScroll(rememberScrollState()).padding(NousSpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(NousSpacing.md)) {
                    NousScreenHeader(stringResource(R.string.tools_title))
                    if (editing && host != null) {
                        val existing = state.preferences.rules.firstOrNull { it.host == host && it.pathPrefix.isEmpty() }
                        SiteEditorBridge(existing, host, state, viewModel) { editing = false }
                    }
                    run {
                        NousTextField(input, { if (it.length <= 8192) { input = it; qr = null } }, stringResource(R.string.tools_url),
                            Modifier.fillMaxWidth(), isError = input.isNotBlank() && !valid, supportingText = stringResource(R.string.tools_hint))
                        if (uri != null && cleaned != null) {
                            NousButton(onClick = { details = !details }, style = NousButtonStyle.Text) { Text(stringResource(R.string.tools_inspect)) }
                            if (details) NousCard {
                                Text(stringResource(R.string.tools_inspect), style = MaterialTheme.typography.titleMedium)
                                Text(stringResource(R.string.tools_host, uri.host.orEmpty()))
                                Text(stringResource(R.string.tools_scheme, uri.scheme.orEmpty()))
                                Text(stringResource(R.string.tools_query_count, uri.encodedQuery?.split('&')?.size ?: 0))
                                Text(stringResource(if (uri == cleaned) R.string.tools_unchanged else R.string.tools_cleaned))
                                SelectionContainer { Text(cleaned.toString()) }
                            }
                            NousButton(onClick = {
                                val token = container.pendingChoice.offer(LinkChoice(uri, state.preferences, TabPresentation.FULL, state.preferences.selectedBrowserPackage, browserOnly = true))
                                startActivity(Intent(this@LinkToolsActivity, LinkChooserActivity::class.java).putExtra(LinkChooserActivity.TOKEN, token))
                            }, enabled = state.preferencesReady, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.open_in_browser)) }
                            NousButton(onClick = { copy(cleaned.toString()) }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.action_copy)) }
                            NousButton(onClick = { startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, cleaned.toString()), getString(R.string.action_share))) }, modifier = Modifier.fillMaxWidth(), style = NousButtonStyle.Secondary) { Text(stringResource(R.string.action_share)) }
                            NousButton(onClick = {
                                val token = container.pendingChoice.offer(LinkChoice(cleaned, state.preferences, state.preferences.presentation, state.preferences.selectedBrowserPackage))
                                startActivity(Intent(this@LinkToolsActivity, LinkChooserActivity::class.java).putExtra(LinkChooserActivity.TOKEN, token))
                            }, enabled = state.preferencesReady, modifier = Modifier.fillMaxWidth(), style = NousButtonStyle.Secondary) { Text(stringResource(R.string.action_open_with)) }
                            NousButton(onClick = { editing = true }, enabled = state.preferencesReady && host != null, modifier = Modifier.fillMaxWidth(), style = NousButtonStyle.Secondary) { Text(stringResource(R.string.action_rule)) }
                            if (FolioBridge.available(this@LinkToolsActivity)) NousButton(onClick = { if (!FolioBridge.open(this@LinkToolsActivity, cleaned)) notify(R.string.folio_unavailable) }, modifier = Modifier.fillMaxWidth(), style = NousButtonStyle.Secondary) { Text(stringResource(R.string.action_folio)) }
                            NousButton(onClick = {
                                generating = true
                                val source = cleaned.toString()
                                scope.launch {
                                    try {
                                        val bitmap = withContext(Dispatchers.Default) {
                                            require(source.toByteArray(Charsets.UTF_8).size <= 2000)
                                            val matrix = QRCodeWriter().encode(source, BarcodeFormat.QR_CODE, 512, 512, mapOf(EncodeHintType.CHARACTER_SET to "UTF-8", EncodeHintType.MARGIN to 4))
                                            val pixels = IntArray(matrix.width * matrix.height) { i -> if (matrix[i % matrix.width, i / matrix.width]) Color.BLACK else Color.WHITE }
                                            Bitmap.createBitmap(pixels, matrix.width, matrix.height, Bitmap.Config.ARGB_8888)
                                        }
                                        if (input.trim().toUri().let { UrlCleaner.clean(it).toString() } == source) qr = bitmap
                                    } catch (e: CancellationException) { throw e } catch (_: Exception) { notify(R.string.qr_failed) }
                                    finally { generating = false }
                                }
                            }, enabled = !generating, modifier = Modifier.fillMaxWidth(), style = NousButtonStyle.Secondary) { Text(stringResource(R.string.tools_qr)) }
                            qr?.let { Image(it.asImageBitmap(), stringResource(R.string.tools_qr), Modifier.fillMaxWidth().aspectRatio(1f)) }
                        }
                        NousButton(onClick = { finish() }, style = NousButtonStyle.Text) { Text(stringResource(R.string.cancel_action)) }
                    }
                }
            }
        }
    }
    private fun notify(message: Int) = Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    private fun copy(value: String) {
        val manager = getSystemService(ClipboardManager::class.java) ?: return
        val clip = ClipData.newPlainText(getString(R.string.action_copy), value)
        if (android.os.Build.VERSION.SDK_INT >= 33) clip.description.extras = PersistableBundle().apply { putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true) }
        manager.setPrimaryClip(clip)
        if (android.os.Build.VERSION.SDK_INT < 33) notify(R.string.link_copied)
    }
}

@Composable
private fun SiteEditorBridge(rule: DomainRule?, host: String, state: OrbitUiState, viewModel: MainViewModel, close: () -> Unit) {
    // Editor owns its scrolling surface, so use a bounded shared modal rather than nesting two scrolls.
    com.felipeserver.nous.designsystem.components.NousSheet(onDismissRequest = close) {
        com.nous.customtabs.ui.components.SiteEditor(rule, host, state,
            onSave = { draft, accept, first, complete -> viewModel.saveRule(draft, accept, first) { ok -> complete(ok); if (ok) close() } },
            onCancel = close)
    }
}
