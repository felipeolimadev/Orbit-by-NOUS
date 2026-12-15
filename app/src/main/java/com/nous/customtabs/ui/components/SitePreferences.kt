package com.nous.customtabs.ui.components

import com.nous.customtabs.ui.artefact.*
import com.nous.designsystem.ui.theme.ClearType
import com.nous.designsystem.ui.LucideIcons

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri
import com.nous.customtabs.BrowserRepository
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nous.customtabs.DomainRule
import com.nous.customtabs.MainViewModel
import com.nous.customtabs.OrbitUiState
import com.nous.customtabs.R
import com.nous.customtabs.RoutingPolicy
import com.nous.customtabs.TabPresentation
import java.util.UUID

@Composable
private fun browserLabel(state: OrbitUiState, provider: String?): String =
    if (provider == null) stringResource(R.string.browser_inherit)
    else state.browsers.firstOrNull { it.packageName == provider }?.appName
        ?: installedLabel(provider) ?: stringResource(R.string.browser_missing_label, provider)

@Composable
private fun installedLabel(provider: String): String? {
    val context = LocalContext.current
    return remember(provider) { runCatching { context.packageManager.getApplicationLabel(context.packageManager.getApplicationInfo(provider, 0)).toString() }.getOrNull() }
}

@Composable
fun RulesScreen(viewModel: MainViewModel, onDefaults: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val rules = state.preferences.rules
    var editing by rememberSaveable { mutableStateOf<String?>(null) }
    var deleting by rememberSaveable { mutableStateOf<String?>(null) }
    var priority by rememberSaveable { mutableStateOf(false) }
    Text(stringResource(R.string.sites_description), style = ClearType.Body)
    OrbitPanel {
        OrbitActionRow(stringResource(R.string.default_behavior),
            subtitle = browserLabel(state, state.preferences.selectedBrowserPackage) + " · " + modeLabel(state.preferences.presentation),
            onClick = onDefaults)
    }
    OrbitButton(onClick = { editing = "new" }, enabled = state.preferencesReady && rules.size < RoutingPolicy.MAX_RULES,
        modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.add_rule)) }
    Text(stringResource(R.string.site_count, rules.size), style = ClearType.BodyStrong)
    if (rules.isEmpty()) Text(stringResource(R.string.rules_empty))
    rules.forEachIndexed { index, rule ->
        key(rule.id) {
            OrbitPanel {
                val title = rule.host + rule.pathPrefix
                val subtitle = browserLabel(state, rule.provider) + " · " + modeLabel(rule.presentation) +
                    if (!rule.enabled) " · " + stringResource(R.string.rule_paused) else ""
                OrbitActionRow(title, subtitle = subtitle, onClick = { editing = rule.id }, enabled = state.preferencesReady)
                if (priority) {
                    Text(stringResource(R.string.priority_number, index + 1))
                    Row(horizontalArrangement = Arrangement.spacedBy(OrbitSpacing.xs)) {
                        OrbitButton(onClick = { viewModel.moveRule(rule.id, -1) }, enabled = state.preferencesReady && index > 0,
                            modifier = Modifier.weight(1f), style = OrbitButtonStyle.Secondary) { Text(stringResource(R.string.move_up)) }
                        OrbitButton(onClick = { viewModel.moveRule(rule.id, 1) }, enabled = state.preferencesReady && index < rules.lastIndex,
                            modifier = Modifier.weight(1f), style = OrbitButtonStyle.Secondary) { Text(stringResource(R.string.move_down)) }
                    }
                }
            }
        }
    }
    if (rules.size > 1) {
        OrbitButton(onClick = { priority = !priority }, style = OrbitButtonStyle.Text) {
            Text(stringResource(if (priority) R.string.hide_priority else R.string.manage_priority))
        }
        if (priority) Text(stringResource(R.string.priority_help))
    }
    PopularSites(viewModel)
    editing?.let { id ->
        val existing = rules.firstOrNull { it.id == id }
        if (id == "new" || existing != null) {
            OrbitSheet(onDismissRequest = { editing = null }) {
                SiteEditor(existing, "", state,
                    onSave = { draft, accept, first, complete ->
                        viewModel.saveRule(draft, accept, first) { success -> complete(success); if (success) editing = null }
                    }, onCancel = { editing = null },
                    onDelete = existing?.let { rule -> { editing = null; deleting = rule.id } })
            }
        }
    }
    deleting?.let { id ->
        OrbitDialog(stringResource(R.string.delete_rule), stringResource(R.string.delete_confirm),
            stringResource(R.string.delete_rule), stringResource(R.string.cancel_action),
            onConfirm = { viewModel.removeRule(id); deleting = null }, onDismiss = { deleting = null })
    }
}

@Composable
internal fun SiteEditor(rule: DomainRule?, initialHost: String, state: OrbitUiState,
                        onSave: (DomainRule, Boolean, Boolean, (Boolean) -> Unit) -> Unit,
                        onCancel: () -> Unit, onDelete: (() -> Unit)? = null) {
    // Raw pasted input is only in composition memory, never saved in Bundle/DataStore.
    var input by remember(rule?.id, initialHost) { mutableStateOf(rule?.host ?: initialHost) }
    var path by remember(rule?.id) { mutableStateOf(rule?.pathPrefix.orEmpty()) }
    var subdomains by remember(rule?.id) { mutableStateOf(rule?.includeSubdomains ?: true) }
    var provider by remember(rule?.id) { mutableStateOf(rule?.provider) }
    var mode by remember(rule?.id) { mutableStateOf(rule?.presentation ?: TabPresentation.DEFAULT) }
    var active by remember(rule?.id) { mutableStateOf(rule?.enabled ?: true) }
    var advanced by remember(rule?.id) { mutableStateOf(rule?.pathPrefix?.isNotEmpty() == true || rule?.includeSubdomains == false || rule?.enabled == false) }
    var saving by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    val id = remember(rule?.id) { rule?.id ?: UUID.randomUUID().toString() }
    val host = RoutingPolicy.siteFromInput(input)
    val context = LocalContext.current.applicationContext
    val repository = remember(context) { BrowserRepository(context) }
    var nativeApps by remember { mutableStateOf<List<BrowserRepository.BrowserInfo>>(emptyList()) }
    LaunchedEffect(host, path, mode) {
        nativeApps = emptyList()
        if (host != null && mode == TabPresentation.NATIVE && RoutingPolicy.validPath(path)) {
            try { nativeApps = repository.nativeAppsForRule(host, path) }
            catch (e: kotlinx.coroutines.CancellationException) { throw e }
            catch (_: Exception) { nativeApps = emptyList() }
        }
    }
    val draft = host?.let { RoutingPolicy.normalize(DomainRule(id, it, subdomains, path, provider, mode, active)) }
    val others = state.preferences.rules.filterNot { it.id == id }
    val duplicate = draft != null && others.any { RoutingPolicy.sameScope(it, draft) }
    val conflicts = if (draft == null) emptyList() else others.filter { RoutingPolicy.overlaps(it, draft) }
    var conflictChoice by remember(draft?.host, draft?.pathPrefix, draft?.includeSubdomains, active, conflicts.map { it.id }) { mutableStateOf<String?>(null) }
    val valid = draft != null && !duplicate && (mode != TabPresentation.NATIVE || provider == rule?.provider || nativeApps.any { it.packageName == provider }) && (conflicts.isEmpty() || conflictChoice != null)
    val enabled = state.preferencesReady && !saving
    val candidates = if (mode == TabPresentation.NATIVE) nativeApps else state.browsers
    val browserOptions = (if (mode == TabPresentation.NATIVE) emptyList() else listOf("" to stringResource(R.string.browser_inherit))) +
        candidates.map { it.packageName to it.appName } +
        listOfNotNull(provider?.takeIf { pkg -> candidates.none { it.packageName == pkg } }?.let { it to browserLabel(state, it) })
    Column(Modifier.fillMaxWidth().imePadding().verticalScroll(rememberScrollState()).padding(OrbitSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(OrbitSpacing.md)) {
        Text(stringResource(R.string.personalize_site), style = ClearType.Headline)
        OrbitField(input, { input = it.take(8192); failed = false }, stringResource(R.string.site_input),
            Modifier.fillMaxWidth(), enabled = enabled, isError = input.isNotBlank() && host == null,
            supportingText = host?.let { stringResource(R.string.site_identified, it) } ?: stringResource(R.string.site_input_help))
        Text(stringResource(R.string.presentation_title), style = ClearType.Title)
        OrbitDestinationPicker(stringResource(R.string.presentation_title),
            TabPresentation.entries.map { it.name to modeLabel(it) }, mode.name,
            { val next = TabPresentation.valueOf(it); if ((next == TabPresentation.NATIVE) != (mode == TabPresentation.NATIVE)) provider = null; mode = next }, Modifier.fillMaxWidth(), enabled)
        Text(stringResource(if (mode == TabPresentation.NATIVE) R.string.target_app else R.string.which_browser), style = ClearType.Title)
        OrbitDestinationPicker(stringResource(R.string.target_app), browserOptions, provider.orEmpty(),
            { provider = it.ifEmpty { null } }, Modifier.fillMaxWidth(), enabled && browserOptions.isNotEmpty())
        if (mode == TabPresentation.NATIVE) Text(stringResource(if (nativeApps.isEmpty()) R.string.native_unavailable else R.string.preset_native_fallback))
        if (mode == TabPresentation.ADAPTIVE) Text(stringResource(R.string.adaptive_help))
        OrbitButton(onClick = { advanced = !advanced }, enabled = enabled, style = OrbitButtonStyle.Text) {
            Text(stringResource(if (advanced) R.string.hide_advanced else R.string.advanced_options))
        }
        if (advanced) {
            OrbitToggle(stringResource(R.string.rule_subdomains), stringResource(R.string.subdomain_help), subdomains, { subdomains = it }, enabled = enabled)
            OrbitField(path, { path = it.take(512) }, stringResource(R.string.rule_path), Modifier.fillMaxWidth(),
                enabled = enabled, isError = !RoutingPolicy.validPath(path), supportingText = stringResource(R.string.path_help))
            OrbitToggle(stringResource(R.string.rule_enabled), null, active, { active = it }, enabled = enabled)
        }
        if (duplicate) Text(stringResource(R.string.duplicate_rule), color = MaterialTheme.colorScheme.error)
        if (conflicts.isNotEmpty()) {
            OrbitPanel {
                Text(stringResource(R.string.conflict_title), style = ClearType.Title)
                Text(stringResource(R.string.conflict_help, conflicts.joinToString(", ") { it.host + it.pathPrefix }))
                OrbitDestinationPicker(stringResource(R.string.conflict_choose),
                    listOf("keep" to stringResource(R.string.conflict_keep), "first" to stringResource(R.string.conflict_first)),
                    conflictChoice, { conflictChoice = it }, Modifier.fillMaxWidth(), enabled)
            }
        }
        host?.let {
            OrbitPanel {
                Text(stringResource(R.string.rule_summary), style = ClearType.BodyStrong)
                Text(stringResource(R.string.summary_site, it + path, (candidates.firstOrNull { app -> app.packageName == provider }?.appName ?: browserLabel(state, provider)), modeLabel(mode)))
                Text(stringResource(if (subdomains) R.string.scope_subdomains else R.string.scope_exact), style = ClearType.Caption)
            }
        }
        if (failed) Text(stringResource(R.string.settings_error), color = MaterialTheme.colorScheme.error)
        OrbitButton(onClick = {
            val candidate = draft ?: return@OrbitButton
            saving = true; failed = false
            onSave(candidate, conflictChoice != null, conflictChoice == "first") { success -> saving = false; failed = !success }
        }, enabled = enabled && valid, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.save_rule)) }
        OrbitButton(onClick = onCancel, enabled = !saving, style = OrbitButtonStyle.Secondary, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.cancel_action)) }
        if (onDelete != null) OrbitButton(onClick = onDelete, enabled = !saving, style = OrbitButtonStyle.Text) { Text(stringResource(R.string.delete_rule)) }
    }
}
