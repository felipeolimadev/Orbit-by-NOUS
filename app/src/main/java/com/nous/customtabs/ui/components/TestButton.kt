package com.nous.customtabs.ui.components

import com.nous.customtabs.ui.artefact.*
import com.nous.designsystem.ui.theme.ClearType
import com.nous.designsystem.ui.LucideIcons

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nous.customtabs.LinkChoice
import com.nous.customtabs.LinkChooserActivity
import com.nous.customtabs.LinkDecision
import com.nous.customtabs.MainViewModel
import com.nous.customtabs.NousApplication
import com.nous.customtabs.R
import com.nous.customtabs.TabLauncher
import com.nous.customtabs.TabPresentation
import com.nous.customtabs.WebUrlPolicy
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
fun TestButton(viewModel: MainViewModel, modifier: Modifier = Modifier) {
    val activity = LocalActivity.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var input by remember { mutableStateOf("https://example.com") }
    var opening by remember { mutableStateOf(false) }
    OrbitPanel(modifier.fillMaxWidth()) {
        Text(stringResource(R.string.lab_title), style = ClearType.Title)
        Text(stringResource(R.string.lab_help), style = ClearType.Caption)
        OrbitField(input, { if (it.length <= 8192) input = it }, stringResource(R.string.tools_url),
            Modifier.fillMaxWidth(), isError = !WebUrlPolicy.isValid(input.trim()))
        for (mode in listOf(TabPresentation.FULL, TabPresentation.ADAPTIVE, TabPresentation.ASK)) {
            OrbitButton(onClick = {
                val owner = activity ?: return@OrbitButton
                val container = (owner.application as NousApplication).container
                val raw = input.trim()
                val prefs = state.preferences.copy(presentation = mode, rules = emptyList())
                opening = true
                scope.launch {
                    try {
                        val result = container.linkEngine.resolve(raw, prefs)
                        val ok = when (result) {
                            is LinkDecision.Open -> if (result.browser) TabLauncher.openBrowser(owner, container, result.target, result.raw.toUri())
                                else TabLauncher.open(owner, container, result.target, result.raw.toUri(), prefs, result.mode)
                            is LinkDecision.Ask -> {
                                val token = container.pendingChoice.offer(LinkChoice(result.raw.toUri(), prefs, result.mode, result.preferred, result.download))
                                owner.startActivity(Intent(owner, LinkChooserActivity::class.java).putExtra(LinkChooserActivity.TOKEN, token))
                                true
                            }
                            else -> false
                        }
                        if (!ok) Toast.makeText(owner, R.string.redirect_failed, Toast.LENGTH_SHORT).show()
                    } catch (e: CancellationException) { throw e }
                    catch (_: Exception) { Toast.makeText(owner, R.string.redirect_failed, Toast.LENGTH_SHORT).show() }
                    finally { opening = false }
                }
            }, enabled = activity != null && state.hasBrowserSelection && !opening && WebUrlPolicy.isValid(input.trim()), modifier = Modifier.fillMaxWidth(), style = OrbitButtonStyle.Secondary) { Text(modeLabel(mode)) }
        }
    }
}
