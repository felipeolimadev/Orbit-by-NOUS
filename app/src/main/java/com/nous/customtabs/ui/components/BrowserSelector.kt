package com.nous.customtabs.ui.components

import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgeDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nous.customtabs.BrowserRepository
import com.nous.customtabs.MainViewModel
import com.nous.customtabs.PreferencesRepository
import com.nous.customtabs.R
import com.nous.customtabs.ui.theme.NousOrbitTheme
import com.nous.customtabs.ui.theme.PillShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selectable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.paddingFrom

/**
 * Browser selector card (R4 in DESIGN.md).
 * Shows list of browsers with radio button selection.
 * Custom Tabs capable browsers shown first with 'Custom Tabs' badge.
 */
@Composable
fun BrowserSelector(
    viewModel: MainViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val browsers by viewModel.browsers.collectAsStateWithLifecycle()
    val selectedPackage by viewModel.selectedBrowserPackage.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoadingBrowsers.collectAsStateWithLifecycle()

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = NousOrbitTheme.colorScheme.surfaceContainer
        ),
        shape = NousOrbitTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Section title
            Text(
                text = stringResource(R.string.select_browser),
                style = NousOrbitTheme.typography.titleMedium,
                color = NousOrbitTheme.colorScheme.onSurface
            )

            if (isLoading) {
                // Skeleton loading rows (3 items)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    repeat(3) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(NousOrbitTheme.colorScheme.surfaceContainerHigh)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(16.dp)
                                        .background(NousOrbitTheme.colorScheme.surfaceContainerHigh)
                                )
                                Box(
                                    modifier = Modifier
                                        .width(80.dp)
                                        .height(12.dp)
                                        .background(NousOrbitTheme.colorScheme.surfaceContainerHigh)
                                )
                            }
                        }
                    }
                }
            } else if (browsers.isEmpty()) {
                // Empty state
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                        tint = NousOrbitTheme.colorScheme.onSurfaceVariant
                    )
                    Column(
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.empty_browsers),
                            style = NousOrbitTheme.typography.bodyMedium,
                            color = NousOrbitTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.install_browser_prompt),
                            style = NousOrbitTheme.typography.bodySmall,
                            color = NousOrbitTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                // Browser list
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    browsers.forEach { browser ->
                        val isSelected = selectedPackage == browser.packageName
                        val iconBitmap = remember(browser.packageName) {
                            browser.icon?.let { drawable ->
                                if (drawable is BitmapDrawable) {
                                    drawable.bitmap
                                } else {
                                    val bitmap = Bitmap.createBitmap(
                                        drawable.intrinsicWidth,
                                        drawable.intrinsicHeight,
                                        Bitmap.Config.ARGB_8888
                                    )
                                    val canvas = android.graphics.Canvas(bitmap)
                                    drawable.setBounds(0, 0, canvas.width, canvas.height)
                                    drawable.draw(canvas)
                                    bitmap
                                }
                            }
                        }

                        BrowserRow(
                            browser = browser,
                            iconBitmap = iconBitmap,
                            isSelected = isSelected,
                            onClick = { viewModel.selectBrowser(browser.packageName) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BrowserRow(
    browser: BrowserRepository.BrowserInfo,
    iconBitmap: android.graphics.Bitmap?,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val role = if (isSelected) Role.RadioButton else Role.RadioButton
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .padding(vertical = 8.dp, horizontal = 4.dp)
            .selectable(
                selected = isSelected,
                onClick = onClick,
                role = role
            )
            .paddingFrom(baseline = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // App icon
        if (iconBitmap != null) {
            androidx.compose.ui.graphics.ImageBitmap.asImageBitmap(iconBitmap).let { imageBitmap ->
                Icon(
                    bitmap = imageBitmap,
                    contentDescription = null, // Name is adjacent text
                    modifier = Modifier.size(40.dp)
                )
            }
        } else {
            androidx.compose.foundation.Box(
                modifier = Modifier.size(40.dp),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    tint = NousOrbitTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // App name + package name + badge
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = browser.appName,
                    style = NousOrbitTheme.typography.titleSmall,
                    color = NousOrbitTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.TextOverflow.Ellipsis
                )
                if (browser.supportsCustomTabs) {
                    Badge(
                        badgeContent = {
                            Text(
                                text = stringResource(R.string.badge_custom_tabs),
                                style = NousOrbitTheme.typography.labelMedium
                            )
                        },
                        colors = BadgeDefaults.badgeColors(
                            containerColor = NousOrbitTheme.colorScheme.secondaryContainer,
                            contentColor = NousOrbitTheme.colorScheme.onSecondaryContainer
                        ),
                        shape = PillShape
                    )
                }
            }
            Text(
                text = browser.packageName,
                style = NousOrbitTheme.typography.bodySmall,
                color = NousOrbitTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = androidx.compose.ui.text.TextOverflow.Ellipsis
            )
        }

        // Radio button
        RadioButton(
            selected = isSelected,
            onClick = null, // Handled by row's selectable
            colors = androidx.compose.material3.RadioButtonDefaults.colors(
                selectedColor = NousOrbitTheme.colorScheme.primary,
                unselectedColor = NousOrbitTheme.colorScheme.outline
            )
        )
    }
}
