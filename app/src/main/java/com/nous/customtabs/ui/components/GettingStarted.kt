package com.nous.customtabs.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.felipeserver.nous.designsystem.components.NousButton
import com.felipeserver.nous.designsystem.components.NousButtonStyle
import com.felipeserver.nous.designsystem.components.NousCard
import com.nous.customtabs.MainViewModel
import com.nous.customtabs.R

@Composable
fun GettingStarted(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    if (!state.preferencesReady || state.preferences.onboardingDone) return
    var started by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    if (!state.isDefaultBrowser || !state.hasBrowserSelection) LaunchedEffect(Unit) { started = true }
    if (!started && state.isDefaultBrowser && state.hasBrowserSelection) return
    NousCard {
        Text(stringResource(R.string.onboarding_title), style = MaterialTheme.typography.titleLarge)
        Text(stringResource(R.string.onboarding_intro))
        Text(stringResource(R.string.onboarding_role, stringResource(if (state.isDefaultBrowser) R.string.step_done else R.string.step_pending)))
        Text(stringResource(R.string.onboarding_browser, stringResource(if (state.hasBrowserSelection) R.string.step_done else R.string.step_pending)))
        Text(stringResource(R.string.onboarding_mode))
        PresentationOptions(state.preferences.presentation, viewModel::setPresentation)
        Text(stringResource(R.string.onboarding_test))
        NousButton(onClick = viewModel::finishOnboarding, modifier = Modifier.fillMaxWidth(), style = NousButtonStyle.Text) { Text(stringResource(R.string.onboarding_skip)) }
    }
}
