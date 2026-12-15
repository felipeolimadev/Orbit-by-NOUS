package com.nous.customtabs

import com.nous.customtabs.ui.artefact.*
import com.nous.designsystem.ui.theme.ClearType
import com.nous.designsystem.ui.LucideIcons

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
import androidx.compose.foundation.isSystemInDarkTheme
import com.nous.designsystem.ui.NousTheme
import com.nous.designsystem.ui.ThemeChoice
import com.nous.designsystem.ui.glass.GlassStage
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.QrCode
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nous.customtabs.ui.components.SiteEditor
import com.nous.customtabs.ui.components.modeLabel
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Explicit user-invoked contextual sheet. Never launches just because it receives a shared link. */
class LinkToolsActivity : ComponentActivity() {
    companion object { internal const val EDIT_RULE = "com.nous.customtabs.EDIT_RULE" }
    private val container get() = (application as NousApplication).container
    private val viewModel: MainViewModel by viewModels { MainViewModel.Factory(container) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val initial = if ((intent.action == Intent.ACTION_SEND || intent.action == EDIT_RULE) && intent.type == "text/plain")
            runCatching { intent.getStringExtra(Intent.EXTRA_TEXT) }.getOrNull().orEmpty().trim().takeIf { it.length <= 8192 }.orEmpty()
        else ""
        viewModel.loadBrowsers()
        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val dark = when (state.preferences.colorScheme) {
                PreferencesRepository.ColorScheme.SYSTEM -> isSystemInDarkTheme()
                PreferencesRepository.ColorScheme.DARK -> true
                PreferencesRepository.ColorScheme.LIGHT -> false
            }
            NousTheme(choice = if (dark) ThemeChoice.Dark else ThemeChoice.Light, cleanAppearance = true) {
                var input by remember { mutableStateOf(initial) }
                var editLink by remember { mutableStateOf(LinkAnalysis.inspect(initial) == null) }
                var editingRule by remember { mutableStateOf(intent.action == EDIT_RULE && LinkAnalysis.inspect(initial) != null) }
                var details by remember { mutableStateOf(false) }
                var reveal by remember { mutableStateOf(false) }
                var cleanOverride by remember(input) { mutableStateOf<Boolean?>(null) }
                var qr by remember { mutableStateOf<Bitmap?>(null) }
                var generating by remember { mutableStateOf(false) }
                var opening by remember { mutableStateOf(false) }
                val scope = rememberCoroutineScope()
                val analysis = remember(input) { LinkAnalysis.inspect(input.trim()) }
                val host = analysis?.original?.toUri()?.host
                val clean = cleanOverride ?: state.preferences.stripTrackingParams
                val selected = analysis?.selected(clean)
                val currentSelected by rememberUpdatedState(selected)
                LaunchedEffect(selected) { qr = null; reveal = false }
                val prefs = state.preferences.copy(stripTrackingParams = false)
                // Key by both inputs: never show a decision computed for a previous URL or settings.
                var decision by remember(selected, prefs, state.preferencesReady, state.browsers) { mutableStateOf<LinkDecision?>(null) }
                var resolveFailed by remember(selected, prefs, state.preferencesReady, state.browsers) { mutableStateOf(false) }
                LaunchedEffect(selected, prefs, state.preferencesReady, state.browsers) {
                    if (selected != null && state.preferencesReady) {
                        try { decision = container.linkEngine.resolve(selected, prefs) }
                        catch (e: CancellationException) { throw e }
                        catch (_: Exception) { resolveFailed = true }
                    }
                }
                fun choose(choice: LinkChoice) {
                    val token = container.pendingChoice.offer(choice)
                    try {
                        startActivity(Intent(this@LinkToolsActivity, LinkChooserActivity::class.java).putExtra(LinkChooserActivity.TOKEN, token))
                        finish()
                    } catch (e: Exception) {
                        container.pendingChoice.cancel(token)
                        throw e
                    }
                }
                fun launchResolved() {
                    val raw = selected ?: return
                    if (opening || !state.preferencesReady) return
                    opening = true
                    scope.launch {
                        try {
                            when (val result = container.linkEngine.resolve(raw, prefs)) {
                                is LinkDecision.Open -> {
                                    val uri = result.raw.toUri()
                                    val opened = if (result.browser) TabLauncher.openBrowser(this@LinkToolsActivity, container, result.target, uri) { !isFinishing && !isDestroyed }
                                    else TabLauncher.open(this@LinkToolsActivity, container, result.target, uri, prefs, result.mode) { !isFinishing && !isDestroyed }
                                    if (opened) finish() else notify(R.string.redirect_failed)
                                }
                                is LinkDecision.Ask -> choose(LinkChoice(result.raw.toUri(), prefs, result.mode, result.preferred, result.download))
                                else -> notify(R.string.select_browser_prompt)
                            }
                        } catch (e: CancellationException) { throw e }
                        catch (_: Exception) { notify(R.string.redirect_failed) }
                        finally { opening = false }
                    }
                }
                fun openChoice(browserOnly: Boolean) {
                    val raw = selected ?: return
                    if (opening || !state.preferencesReady) return
                    val rule = RoutingPolicy.match(raw, prefs.rules)
                    try {
                        choose(LinkChoice(raw.toUri(), prefs, if (browserOnly) TabPresentation.FULL else RoutingPolicy.presentation(prefs.presentation, rule),
                            rule?.provider ?: prefs.selectedBrowserPackage,
                            download = !browserOnly && analysis?.likelyDownload == true && prefs.downloadMode != DownloadMode.OFF,
                            browserOnly = browserOnly))
                    } catch (_: Exception) { notify(R.string.redirect_failed) }
                }
                GlassStage(wallpaper = {}, chrome = {}, screens = {
                OrbitSheet(onDismissRequest = { finish() }) {
                    if (editingRule && host != null) {
                        val normalizedHost = RoutingPolicy.normalizeHost(host)
                        if (normalizedHost != null) {
                            val existing = state.preferences.rules.firstOrNull { it.host == normalizedHost && it.pathPrefix.isEmpty() }
                            SiteEditor(existing, normalizedHost, state,
                                onSave = { draft, accept, first, complete -> viewModel.saveRule(draft, accept, first) { ok -> complete(ok); if (ok) editingRule = false } },
                                onCancel = { editingRule = false })
                        } else Text(stringResource(R.string.invalid_web_link), Modifier.padding(OrbitSpacing.lg))
                    } else {
                        Column(Modifier.fillMaxWidth().imePadding().verticalScroll(rememberScrollState()).padding(horizontal = OrbitSpacing.lg).padding(bottom = OrbitSpacing.lg),
                            verticalArrangement = Arrangement.spacedBy(OrbitSpacing.sm)) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(stringResource(R.string.link_sheet_eyebrow), style = ClearType.Label, color = MaterialTheme.colorScheme.primary)
                                    Text(host ?: stringResource(R.string.tools_title), modifier = Modifier.testTag("orbit_link_sheet_header"), style = ClearType.Headline, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                                OrbitIconButton(LucideIcons.CircleX, stringResource(R.string.cancel_action), { finish() })
                            }
                            if (analysis != null) {
                                Text(stringResource(if (analysis.likelyDownload) R.string.link_sheet_download else R.string.link_sheet_web), style = ClearType.Caption, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (analysis.original != analysis.cleaned) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(OrbitSpacing.sm)) {
                                        OrbitButton(onClick = { cleanOverride = false; qr = null }, modifier = Modifier.weight(1f), enabled = !opening, style = if (!clean) OrbitButtonStyle.Primary else OrbitButtonStyle.Secondary) { Text(stringResource(R.string.link_sheet_original)) }
                                        OrbitButton(onClick = { cleanOverride = true; qr = null }, modifier = Modifier.weight(1f), enabled = !opening, style = if (clean) OrbitButtonStyle.Primary else OrbitButtonStyle.Secondary) { Text(stringResource(R.string.link_sheet_clean)) }
                                    }
                                }
                                val resolved = decision
                                val label = when (resolved) {
                                    is LinkDecision.Open -> if (resolved.browser) stringResource(R.string.open_in_browser) else if (resolved.mode.external) stringResource(R.string.link_sheet_native) else stringResource(R.string.link_sheet_tab)
                                    is LinkDecision.Ask -> stringResource(R.string.action_open_with)
                                    else -> stringResource(R.string.open_link)
                                }
                                OrbitPanel(Modifier.fillMaxWidth()) {
                                    Text(stringResource(R.string.link_sheet_destination), style = ClearType.Label, color = MaterialTheme.colorScheme.primary)
                                    when (resolved) {
                                        is LinkDecision.Open -> {
                                            val appName = state.browsers.firstOrNull { it.packageName == resolved.target }?.appName ?: resolved.target
                                            Text(appName, style = ClearType.Title)
                                            Text(if (resolved.browser) stringResource(R.string.open_in_browser) else modeLabel(resolved.mode), style = ClearType.Caption)
                                        }
                                        is LinkDecision.Ask -> Text(stringResource(R.string.link_sheet_choose))
                                        LinkDecision.NoProvider -> Text(stringResource(R.string.empty_browsers))
                                        LinkDecision.Invalid -> Text(stringResource(R.string.invalid_web_link))
                                        null -> Text(stringResource(if (resolveFailed || state.preferencesError) R.string.settings_error else R.string.link_sheet_resolving))
                                    }
                                }
                                OrbitButton(onClick = { launchResolved() }, enabled = !opening && state.preferencesReady && (resolved is LinkDecision.Open || resolved is LinkDecision.Ask), modifier = Modifier.fillMaxWidth()) {
                                    Text(label)
                                }
                                if (selected != null) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(OrbitSpacing.sm)) {
                                        SheetAction(Icons.Outlined.ContentCopy, stringResource(R.string.dock_copy), { copy(selected) }, Modifier.weight(1f), !opening)
                                        SheetAction(Icons.Outlined.Share, stringResource(R.string.dock_share), {
                                            runCatching { startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, selected), getString(R.string.dock_share))) }
                                                .onFailure { notify(R.string.action_unavailable) }
                                        }, Modifier.weight(1f), !opening)
                                    }
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(OrbitSpacing.sm)) {
                                        if (FolioBridge.available(this@LinkToolsActivity)) SheetAction(LucideIcons.Bookmark, stringResource(R.string.dock_folio), {
                                            if (!FolioBridge.open(this@LinkToolsActivity, selected.toUri())) notify(R.string.folio_unavailable)
                                        }, Modifier.weight(1f), !opening)
                                        SheetAction(Icons.Outlined.QrCode, stringResource(R.string.link_sheet_qr), {
                                            if (generating) return@SheetAction
                                            generating = true
                                            scope.launch {
                                                try {
                                                    val bitmap = withContext(Dispatchers.Default) { createQr(selected) }
                                                    if (currentSelected == selected) qr = bitmap
                                                } catch (e: CancellationException) { throw e }
                                                catch (_: Exception) { notify(R.string.qr_failed) }
                                                finally { generating = false }
                                            }
                                        }, Modifier.weight(1f), !opening && !generating)
                                    }
                                    qr?.let { Image(it.asImageBitmap(), stringResource(R.string.tools_qr), Modifier.widthIn(max = OrbitSpacing.xxxl * 6).fillMaxWidth().aspectRatio(1f)) }
                                }
                                if (resolved !is LinkDecision.Ask) OrbitActionRow(stringResource(R.string.action_open_with), leading = { Icon(LucideIcons.Link, null) }, enabled = !opening && state.preferencesReady, onClick = { openChoice(false) })
                                if (resolved !is LinkDecision.Open || !resolved.browser) OrbitActionRow(stringResource(R.string.open_in_browser), leading = { Icon(LucideIcons.Globe, null) }, enabled = !opening && state.preferencesReady, onClick = { openChoice(true) })
                                OrbitActionRow(stringResource(R.string.action_rule), leading = { Icon(LucideIcons.Settings, null) }, enabled = !opening && state.preferencesReady && host?.let { RoutingPolicy.normalizeHost(it) } != null, onClick = { editingRule = true })
                                OrbitActionRow(stringResource(R.string.tools_inspect), leading = { Icon(LucideIcons.Ellipsis, null) }, onClick = { details = !details; reveal = false })
                                if (details) OrbitPanel {
                                    val uri = analysis.original.toUri()
                                    Text(stringResource(R.string.tools_host, uri.host.orEmpty()))
                                    Text(stringResource(R.string.tools_scheme, uri.scheme.orEmpty()))
                                    Text(stringResource(R.string.tools_query_count, uri.encodedQuery?.split('&')?.size ?: 0))
                                    Text(stringResource(if (analysis.original == analysis.cleaned) R.string.tools_unchanged else R.string.tools_cleaned))
                                    OrbitButton(onClick = { reveal = !reveal }, style = OrbitButtonStyle.Text) { Text(stringResource(if (reveal) R.string.link_sheet_hide else R.string.link_sheet_reveal)) }
                                    if (reveal && selected != null) SelectionContainer { Text(selected) }
                                }
                            }
                            OrbitButton(onClick = { editLink = !editLink }, enabled = !opening, style = OrbitButtonStyle.Text) { Text(stringResource(R.string.link_sheet_edit)) }
                            if (editLink || analysis == null) OrbitField(input, {
                                if (it.length <= 8192) { input = it; qr = null; reveal = false }
                            }, stringResource(R.string.tools_url), Modifier.fillMaxWidth(), enabled = !opening, isError = input.isNotBlank() && analysis == null, supportingText = stringResource(R.string.tools_hint))
                        }
                    }
                }
                })
            }
        }
    }

    private fun createQr(source: String): Bitmap {
        require(source.toByteArray(Charsets.UTF_8).size <= 2000)
        val matrix = QRCodeWriter().encode(source, BarcodeFormat.QR_CODE, 512, 512, mapOf(EncodeHintType.CHARACTER_SET to "UTF-8", EncodeHintType.MARGIN to 4))
        val pixels = IntArray(matrix.width * matrix.height) { i -> if (matrix[i % matrix.width, i / matrix.width]) Color.BLACK else Color.WHITE }
        return Bitmap.createBitmap(pixels, matrix.width, matrix.height, Bitmap.Config.ARGB_8888)
    }
    private fun notify(message: Int) = Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    private fun copy(value: String) {
        val manager = getSystemService(ClipboardManager::class.java) ?: return
        val clip = ClipData.newPlainText(getString(R.string.dock_copy), value)
        if (android.os.Build.VERSION.SDK_INT >= 33) clip.description.extras = PersistableBundle().apply { putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true) }
        manager.setPrimaryClip(clip)
        if (android.os.Build.VERSION.SDK_INT < 33) notify(R.string.link_copied)
    }
}

@Composable
private fun SheetAction(icon: ImageVector, label: String, action: () -> Unit, modifier: Modifier, enabled: Boolean) {
    OrbitButton(onClick = action, modifier = modifier, enabled = enabled, style = OrbitButtonStyle.Secondary) {
        Icon(icon, null)
        Spacer(Modifier.width(OrbitSpacing.xs))
        Text(label)
    }
}
