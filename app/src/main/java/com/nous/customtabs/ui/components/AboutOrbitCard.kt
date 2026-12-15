package com.nous.customtabs.ui.components

import com.nous.customtabs.ui.artefact.*
import com.nous.designsystem.ui.theme.ClearType
import com.nous.designsystem.ui.LucideIcons

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.nous.customtabs.BuildConfig
import com.nous.customtabs.R

@Composable
fun AboutOrbitCard() {
    OrbitPanel(Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(OrbitSpacing.sm)) {
            Text(stringResource(R.string.about_orbit), style = ClearType.Title)
            SelectionContainer {
                Column(verticalArrangement = Arrangement.spacedBy(OrbitSpacing.xs)) {
                    Text(stringResource(R.string.about_version, BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE))
                    Text(stringResource(R.string.about_build, BuildConfig.CI_BUILD))
                    Text(stringResource(R.string.about_commit, BuildConfig.BUILD_COMMIT))
                    Text(stringResource(R.string.about_design_system, BuildConfig.DESIGN_SYSTEM_VERSION))
                    Text(stringResource(R.string.about_design_commit, BuildConfig.DESIGN_SYSTEM_COMMIT))
                }
            }
        }
    }
}
