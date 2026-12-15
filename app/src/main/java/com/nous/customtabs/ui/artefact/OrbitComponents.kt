package com.nous.customtabs.ui.artefact

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.nous.designsystem.ui.LucideIcons
import com.nous.designsystem.ui.desk.ScreenHeader
import com.nous.designsystem.ui.desk.SettingsSection
import com.nous.designsystem.ui.glass.*
import com.nous.designsystem.ui.theme.clear

// Product-level layouts and adapters: all glass rendering belongs to the remote NOUS library.
// Keep the existing action availability, validation and state contract during migration.
internal object OrbitSpacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 24.dp
    val xxl = 32.dp
    val xxxl = 48.dp
    val touchTarget = MinTouch
}
internal enum class OrbitButtonStyle { Primary, Secondary, Text }
@Composable
internal fun OrbitButton(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true,
                        style: OrbitButtonStyle = OrbitButtonStyle.Primary, content: @Composable RowScope.() -> Unit) {
    val buttonHeight = (48f * LocalDensity.current.fontScale.coerceAtLeast(1f)).dp
    val p = LocalOrbitTokens.current
    val primary = style == OrbitButtonStyle.Primary
    val ink = when {
        !enabled -> p.tertiary
        primary -> p.onAccent
        style == OrbitButtonStyle.Text -> p.accent
        else -> p.ink
    }
    if (!enabled || style == OrbitButtonStyle.Text) {
        Row(modifier.heightIn(min = buttonHeight)
            .then(if (enabled) Modifier.pressable(onClick, role = Role.Button)
                else Modifier.background(p.muted, OrbitShapes.control).semantics { disabled() })
            .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically) {
            CompositionLocalProvider(LocalContentColor provides ink) {
                ProvideTextStyle(OrbitType.BodyStrong) { content() }
            }
        }
        return
    }
    GlassPill(onClick = onClick, modifier = modifier, surface = if (primary) p.accent else p.muted,
        height = buttonHeight, shape = OrbitShapes.control) {
        CompositionLocalProvider(LocalContentColor provides ink) {
            ProvideTextStyle(OrbitType.BodyStrong) { content() }
        }
    }
}
@Composable
internal fun OrbitPanel(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val p = LocalOrbitTokens.current
    Surface(modifier.fillMaxWidth(), color = p.surface, contentColor = p.ink,
        shape = OrbitShapes.card, border = BorderStroke(1.dp, p.border)) {
        Column(Modifier.fillMaxWidth().padding(OrbitSpacing.lg), verticalArrangement = Arrangement.spacedBy(OrbitSpacing.sm), content = content)
    }
}
@Composable
internal fun OrbitHeader(title: String) = ScreenHeader(eyebrow = null, title = title, titleStyle = OrbitType.Display, onWallpaper = false)
@Composable
internal fun OrbitProgress(modifier: Modifier = Modifier) {
    Box(modifier, contentAlignment = Alignment.Center) { CircularProgressIndicator(Modifier.size(32.dp)) }
}
@Composable
internal fun OrbitIconButton(icon: ImageVector, label: String, onClick: () -> Unit) {
    GlassCircle(onClick = onClick, size = MinTouch, label = label) { Icon(icon, null, tint = LocalGlassInk.current) }
}
@Composable
internal fun OrbitSheet(onDismissRequest: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    GlassSheet(onDismiss = onDismissRequest, content = content)
}
@Composable
internal fun OrbitDialog(title: String, message: String, confirm: String, dismiss: String,
                         onConfirm: () -> Unit, onDismiss: () -> Unit) {
    GlassDialog(onDismiss = onDismiss, title = title, confirm = confirm, onConfirm = onConfirm,
        dismiss = dismiss, accent = OrbitPalette.accent, destructiveAccent = OrbitPalette.error, confirmInk = LocalOrbitTokens.current.onAccent) { Text(message, style = OrbitType.Body, color = clear.ink) }
}
@Composable
internal fun OrbitField(value: String, onValueChange: (String) -> Unit, label: String,
                        modifier: Modifier = Modifier, enabled: Boolean = true, isError: Boolean = false,
                        supportingText: String? = null) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(OrbitSpacing.xs)) {
        Text(label, style = OrbitType.Label, color = clear.inkSoft)
        GlassTextField(value, onValueChange, label, Modifier.fillMaxWidth(), enabled = enabled, error = isError, accent = OrbitPalette.accent, errorColor = OrbitPalette.error, containerColor = LocalOrbitTokens.current.muted)
        supportingText?.let { Text(it, style = OrbitType.Caption, color = if (isError) OrbitPalette.error else clear.inkSoft) }
    }
}
@Composable
internal fun OrbitSettingsGroup(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(OrbitSpacing.sm)) {
        Text(title, style = OrbitType.Title, color = clear.inkSoft, modifier = Modifier.padding(horizontal = OrbitSpacing.xs))
        OrbitPanel(content = content)
    }
}
@Composable
internal fun OrbitToggle(label: String, body: String?, checked: Boolean, onChange: (Boolean) -> Unit,
                         enabled: Boolean = true) {
    Row(Modifier.fillMaxWidth().heightIn(min = MinTouch), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(OrbitSpacing.md)) {
        Column(Modifier.weight(1f).then(if (enabled) Modifier.pressable({ onChange(!checked) }) else Modifier.semantics { disabled() })) {
            Text(label, style = OrbitType.Body, color = clear.ink)
            if (body != null) Text(body, style = OrbitType.Caption, color = clear.inkSoft)
        }
        if (enabled) GlassToggle(checked, onChange, accent = OrbitPalette.accent) else Switch(checked, null, enabled = false)
    }
}
@Composable
internal fun OrbitActionRow(title: String, subtitle: String? = null,
                            leading: (@Composable () -> Unit)? = null, enabled: Boolean = true, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = MinTouch).pressable(onClick, enabled = enabled)
        .alpha(if (enabled) 1f else 0.55f).padding(vertical = OrbitSpacing.sm),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(OrbitSpacing.md)) {
        leading?.invoke()
        Column(Modifier.weight(1f)) {
            Text(title, style = OrbitType.BodyStrong, color = clear.ink)
            subtitle?.let { Text(it, style = OrbitType.Caption, color = clear.inkSoft) }
        }
        Icon(LucideIcons.ChevronRight, null, tint = clear.inkSoft)
    }
}
@Composable
internal fun OrbitDestinationPicker(label: String, options: List<Pair<String, String>>, selected: String?,
                                    onSelect: (String) -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    var expanded by remember { mutableStateOf(false) }
    val active = enabled && options.isNotEmpty()
    OrbitButton(onClick = { expanded = true }, modifier = modifier, enabled = active, style = OrbitButtonStyle.Secondary) {
        Text(options.firstOrNull { it.first == selected }?.second ?: label, Modifier.weight(1f))
        Icon(LucideIcons.ChevronDown, null)
    }
    if (expanded && active) GlassSheet(onDismiss = { expanded = false }, title = label) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
            options.forEach { (id, text) ->
                GlassRow(label = text, accent = OrbitPalette.accent, onClick = { expanded = false; onSelect(id) },
                    trailing = if (id == selected) ({ Icon(LucideIcons.Check, null, tint = clear.ink) }) else null)
            }
        }
    }
}

/** Only floating navigation uses the refractive shared tab engine. */
@Composable
internal fun OrbitTabs(tabs: List<GlassTab>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val p = LocalOrbitTokens.current
    GlassTabs(tabs, selected, onSelect, modifier, height = 60.dp, textStyle = OrbitType.Label,
        selectedSurface = p.selected, selectedInk = p.ink, selectedTintAlpha = 0f,
        opaqueSelection = p.selected, selectedBlur = 8.dp)
}
