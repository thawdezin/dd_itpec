/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 */
package com.thawdezin.itpec.features.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Row
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.thawdezin.itpec.app.ui.ExitConfirmationDialog
import com.thawdezin.itpec.app.ui.PendingScreen
import com.thawdezin.itpec.core.i18n.UiStrings
import com.thawdezin.itpec.core.i18n.stringsFor
import com.thawdezin.itpec.features.settings.SettingsAction
import com.thawdezin.itpec.features.settings.SettingsState
import com.thawdezin.itpec.features.settings.SettingsViewModel
import com.thawdezin.itpec.navigation.RootConfig
import com.thawdezin.itpec.ui.theme.Radius
import com.thawdezin.itpec.ui.theme.Spacing
import com.thawdezin.itpec.ui.theme.Tokens
import com.arkivanov.decompose.extensions.compose.stack.Children
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import com.thawdezin.itpec.navigation.TabsComponent
import kotlin.coroutines.jvm.Continuation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    strings: UiStrings,
    appSettings: com.thawdezin.itpec.app.AppSettings? = null,
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        windowInsetsPadding = androidx.compose.foundation.layout.WindowInsets.navigationBars,
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding.copy(top = Spacing.xl, bottom = Spacing.xl)),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(Spacing.xl),
        ) {
            // --- Row 1: iOS update notice (only when donate is true) ---
            if (state.donate) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = Spacing.sm, vertical = Spacing.xs),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = strings.updateNoticeIos,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.width(Spacing.xs))
                        Icon(
                            painter = painterResource(id = androidx.compose.ui.platform.R.id.ic_info_outline),
                            contentDescription = strings.updateNoticeA11y,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // --- Row 2: Share/Feedback card ---
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Spacing.sm, vertical = Spacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                    arrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = strings.shareFeedback,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Icon(
                        painter = painterResource(id = androidx.compose.ui.platform.R.id.ic_share),
                        contentDescription = strings.shareA11y,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // --- Row 3: Light/Dark theme ---
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Spacing.sm, vertical = Spacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                    arrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = strings.theme,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Row(
                        modifier = Modifier
                            .wrapContentWidth(align = Alignment.CenterEnd),
                        verticalAlignment = Alignment.Center,
                    ) {
                        MaterialTheme.typography.bodySmall
                        // Selected indicator + label for current theme
                        Text(
                            text = if (state.theme == ThemeChoice.Light) strings.light else strings.dark,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Icon(
                            painter = painterResource(
                                id = androidx.compose.ui.platform.R.id.ic_keyboard_arrow_down
                            ),
                            contentDescription = strings.themeA11y,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    // Theme select click area
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable(role = Role.Button) {
                                viewModel.onAction(SettingsAction.SetTheme)
                            }
                            .pointerInput(Unit) {
                            }
                    )
                }
            }

            // --- Row 4: English/Burmese language ---
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Spacing.sm, vertical = Spacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                    arrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = strings.language,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Row(
                        modifier = Modifier
                            .wrapContentWidth(align = Alignment.CenterEnd),
                        verticalAlignment = Alignment.Center,
                    ) {
                        MaterialTheme.typography.bodySmall
                        Text(
                            text = if (state.language == AppLanguage.English) strings.english else strings.burmese,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Icon(
                            painter = painterResource(
                                id = androidx.compose.ui.platform.R.id.ic_keyboard_arrow_down
                            ),
                            contentDescription = strings.languageA11y,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    // Language select click area
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable(role = Role.Button) {
                                viewModel.onAction(SettingsAction.SetLanguage(
                                    if (state.language == AppLanguage.English) AppLanguage.Burmese else AppLanguage.English
                                ))
                            }
                            .pointerInput(Unit) {
                            }
                    )
                }
            }

            // --- Row 5: Study settings (daily goal, strict timer, reset progress) ---
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Spacing.sm, vertical = Spacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                    arrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = strings.studySettings,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    // Placeholder for study settings row content
                    Text(
                        text = strings.studySettingsDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // --- Row 6: Share App ---
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Spacing.sm, vertical = Spacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                    arrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = strings.shareApp,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Icon(
                        painter = painterResource(id = androidx.compose.ui.platform.R.id.ic_keyboard_arrow_right),
                        contentDescription = strings.shareAppA11y,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // --- Row 7: More apps ---
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Spacing.sm, vertical = Spacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                    arrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = strings.moreApps,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Icon(
                        painter = painterResource(id = androidx.compose.ui.platform.R.id.ic_keyboard_arrow_right),
                        contentDescription = strings.moreAppsA11y,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // --- Row 8: About App ---
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Spacing.sm, vertical = Spacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                    arrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = strings.aboutApp,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Icon(
                        painter = painterResource(id = androidx.compose.ui.platform.R.id.ic_keyboard_arrow_right),
                        contentDescription = strings.aboutAppA11y,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // --- Row 9: Support diagnostics ---
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Spacing.sm, vertical = Spacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                    arrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = strings.supportDiagnostics,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = strings.copyErrorLog,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        onClick = {
                            viewModel.onAction(SettingsAction.CopyErrorLog)
                        },
                    )
                }
            }

            // --- Row 10: Donation ---
            if (state.donate) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surface,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = Spacing.sm, vertical = Spacing.xs),
                        verticalAlignment = Alignment.CenterVertically,
                        arrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = strings.donation,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Icon(
                            painter = painterResource(id = androidx.compose.ui.platform.R.id.ic_keyboard_arrow_right),
                            contentDescription = strings.donationA11y,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // --- Row 11: Contact ---
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Spacing.sm, vertical = Spacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                    arrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = strings.contact,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Icon(
                        painter = painterResource(id = androidx.compose.ui.platform.R.id.ic_keyboard_arrow_right),
                        contentDescription = strings.contactA11y,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}