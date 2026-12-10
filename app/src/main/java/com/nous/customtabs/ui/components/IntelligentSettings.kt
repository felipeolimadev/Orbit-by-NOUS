package com.nous.customtabs.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.felipeserver.nous.designsystem.components.NousButton
import com.felipeserver.nous.designsystem.components.NousButtonStyle
import com.felipeserver.nous.designsystem.components.NousCard
import com.felipeserver.nous.designsystem.components.NousDialog
import com.felipeserver.nous.designsystem.components.NousTextField
import com.felipeserver.nous.designsystem.foundation.NousSpacing
import com.felipeserver.nous.designsystem.patterns.NousSettingsGroup
import com.felipeserver.nous.designsystem.patterns.NousSettingsSwitch
import com.nous.customtabs.DomainRule
import com.nous.customtabs.MainViewModel
import com.nous.customtabs.OrbitUiState
import com.nous.customtabs.R
import com.nous.customtabs.RoutingPolicy
import com.nous.customtabs.SessionStatus
import com.nous.customtabs.TabPresentation
import java.util.UUID

@Composable
internal fun modeLabel(mode: TabPresentation): String = stringResource(when (mode) {
    TabPresentation.DEFAULT -> R.string.mode_default
    TabPresentation.FULL -> R.string.mode_full
    TabPresentation.BOTTOM -> R.string.mode_bottom
    TabPresentation.SIDE -> R.string.mode_side
    TabPresentation.ASK -> R.string.mode_ask
})

@Composable
fun CapabilityCard(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val session by viewModel.sessionStatus.collectAsStateWithLifecycle()
    NousCard(Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.capability_title))
        Text(stringResource(if (state.browsers.isEmpty()) R.string.empty_browsers else R.string.capability_available))
        Text(stringResource(when (session) {
            SessionStatus.IDLE -> R.string.session_idle
            SessionStatus.CONNECTING -> R.string.session_connecting
            SessionStatus.READY -> R.string.session_ready
            SessionStatus.UNAVAILABLE -> R.string.session_unavailable
        }))
        Text(stringResource(R.string.optional_features_note))
    }
}

@Composable
fun IntelligentSettings(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val p = state.preferences
    val enabled = state.preferencesReady
    NousSettingsGroup(stringResource(R.string.presentation_title)) {
        TabPresentation.entries.filter { it != TabPresentation.DEFAULT }.forEach { mode ->
            NousButton(onClick = { viewModel.setPresentation(mode) }, enabled = enabled,
                modifier = Modifier.fillMaxWidth(), style = if (p.presentation == mode) NousButtonStyle.Primary else NousButtonStyle.Secondary) { Text(modeLabel(mode)) }
        }
        Text(stringResource(R.string.optional_features_note))
        NousSettingsSwitch(stringResource(R.string.animations_title), null, p.animations, viewModel::setAnimations, enabled = enabled)
    }
    NousSettingsGroup(stringResource(R.string.performance_title)) {
        NousSettingsSwitch(stringResource(R.string.warmup_title), stringResource(R.string.warmup_note), p.warmup, viewModel::setWarmup, enabled = enabled)
    }
    NousSettingsGroup(stringResource(R.string.orbit_actions_title)) {
        NousSettingsSwitch(stringResource(R.string.actions_title), null, p.actions, viewModel::setActions, enabled = enabled)
        NousSettingsSwitch(stringResource(R.string.toolbar_title), stringResource(R.string.optional_features_note), p.secondaryToolbar, viewModel::setToolbar, enabled = enabled && p.actions)
        NousSettingsSwitch(stringResource(R.string.rule_fallback_title), null, p.allowRuleFallback, viewModel::setRuleFallback, enabled = enabled)
    }
}

@Composable
fun RulesScreen(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val rules = state.preferences.rules
    var editing by rememberSaveable { mutableStateOf<String?>(null) }
    var deleting by rememberSaveable { mutableStateOf<String?>(null) }
    val current = editing
    if (current != null) {
        val rule = rules.firstOrNull { it.id == current }
        RuleEditor(rule, state, onSave = { draft, done -> viewModel.saveRule(draft) { success -> done(success); if (success) editing = null } }, onCancel = { editing = null })
        return
    }
    NousButton(onClick = { editing = "new" }, enabled = state.preferencesReady && rules.size < RoutingPolicy.MAX_RULES, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.add_rule)) }
    if (rules.isEmpty()) Text(stringResource(R.string.rules_empty))
    rules.forEachIndexed { index, rule ->
        key(rule.id) {
            NousCard(Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(NousSpacing.sm)) {
                    Text(rule.host)
                    if (rule.includeSubdomains) Text(stringResource(R.string.rule_subdomains))
                    Text(rule.pathPrefix.ifEmpty { "/" })
                    Text(modeLabel(rule.presentation))
                    Text(state.browsers.firstOrNull { it.packageName == rule.provider }?.appName ?: rule.provider ?: stringResource(R.string.mode_default))
                    NousSettingsSwitch(stringResource(R.string.rule_enabled), null, rule.enabled, { viewModel.toggleRule(rule.id, it) }, enabled = state.preferencesReady)
                    Row(horizontalArrangement = Arrangement.spacedBy(NousSpacing.xs)) {
                        NousButton(onClick = { viewModel.moveRule(rule.id, -1) }, enabled = state.preferencesReady && index > 0, modifier = Modifier.weight(1f), style = NousButtonStyle.Secondary) { Text(stringResource(R.string.move_up)) }
                        NousButton(onClick = { viewModel.moveRule(rule.id, 1) }, enabled = state.preferencesReady && index < rules.lastIndex, modifier = Modifier.weight(1f), style = NousButtonStyle.Secondary) { Text(stringResource(R.string.move_down)) }
                    }
                    NousButton(onClick = { editing = rule.id }, enabled = state.preferencesReady, modifier = Modifier.fillMaxWidth(), style = NousButtonStyle.Secondary) { Text(stringResource(R.string.edit_rule)) }
                    NousButton(onClick = { deleting = rule.id }, enabled = state.preferencesReady, modifier = Modifier.fillMaxWidth(), style = NousButtonStyle.Text) { Text(stringResource(R.string.delete_rule)) }
                }
            }
        }
    }
    deleting?.let { id ->
        NousDialog(stringResource(R.string.delete_rule), stringResource(R.string.delete_confirm), stringResource(R.string.delete_rule),
            stringResource(R.string.cancel_action), onConfirm = { viewModel.removeRule(id); deleting = null }, onDismiss = { deleting = null })
    }
}

@Composable
private fun RuleEditor(rule: DomainRule?, state: OrbitUiState, onSave: (DomainRule, (Boolean) -> Unit) -> Unit, onCancel: () -> Unit) {
    var host by rememberSaveable(rule?.id) { mutableStateOf(rule?.host.orEmpty()) }
    var path by rememberSaveable(rule?.id) { mutableStateOf(rule?.pathPrefix.orEmpty()) }
    var subdomains by rememberSaveable(rule?.id) { mutableStateOf(rule?.includeSubdomains ?: false) }
    var provider by rememberSaveable(rule?.id) { mutableStateOf(rule?.provider) }
    var mode by rememberSaveable(rule?.id) { mutableStateOf(rule?.presentation ?: TabPresentation.DEFAULT) }
    var saving by remember { mutableStateOf(false) }
    val normalizedHost = RoutingPolicy.normalizeHost(host)
    val duplicate = state.preferences.rules.any { it.id != rule?.id && it.host == normalizedHost && it.pathPrefix == path.trimEnd('/') && it.includeSubdomains == subdomains }
    val valid = normalizedHost != null && RoutingPolicy.validPath(path) && !duplicate
    NousCard(Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(NousSpacing.sm)) {
            NousTextField(host, { host = it }, stringResource(R.string.rule_host), Modifier.fillMaxWidth(), isError = host.isNotBlank() && RoutingPolicy.normalizeHost(host) == null)
            NousTextField(path, { path = it }, stringResource(R.string.rule_path), Modifier.fillMaxWidth(), isError = !RoutingPolicy.validPath(path))
            NousSettingsSwitch(stringResource(R.string.rule_subdomains), null, subdomains, { subdomains = it })
            Text(stringResource(R.string.section_browser))
            NousButton(onClick = { provider = null }, modifier = Modifier.fillMaxWidth(), style = if (provider == null) NousButtonStyle.Primary else NousButtonStyle.Secondary) { Text(stringResource(R.string.mode_default)) }
            state.browsers.forEach { browser ->
                NousButton(onClick = { provider = browser.packageName }, modifier = Modifier.fillMaxWidth(), style = if (provider == browser.packageName) NousButtonStyle.Primary else NousButtonStyle.Secondary) { Text(browser.appName) }
            }
            if (provider != null && state.browsers.none { it.packageName == provider }) Text(stringResource(R.string.rule_provider_missing))
            Text(stringResource(R.string.presentation_title))
            TabPresentation.entries.forEach { option ->
                NousButton(onClick = { mode = option }, modifier = Modifier.fillMaxWidth(), style = if (mode == option) NousButtonStyle.Primary else NousButtonStyle.Secondary) { Text(modeLabel(option)) }
            }
            if (duplicate) Text(stringResource(R.string.duplicate_rule))
            NousButton(onClick = {
                saving = true
                onSave(DomainRule(rule?.id ?: UUID.randomUUID().toString(), host, subdomains, path, provider, mode, rule?.enabled ?: true)) { saving = false }
            }, enabled = valid && state.preferencesReady && !saving, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.save_rule)) }
            NousButton(onClick = onCancel, style = NousButtonStyle.Secondary, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.cancel_action)) }
        }
    }
}
