/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * Settings tab (docs/UI_CONTRACT.md §7). The row order is a contract, not a design preference:
 * 1 iOS update notice (only when donate && remote > installed) · 2 share/feedback · 3 Light/Dark ·
 * 4 English/Burmese · 5 study settings · 6 Share App · 7 More apps · 8 About App ·
 * 9 Support diagnostics · 10 Donation (hidden on iOS when policy says hide) · 11 Contact.
 *
 * Text-only on purpose: the app is single-font (PROJECT.md D-06) and ships no icon set, so every
 * row is a label plus a chevron glyph drawn as text. An icon-only row would be a tofu box for a
 * Burmese learner and unreadable for a screen reader.
 */
package com.thawdezin.itpec.features.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.thawdezin.itpec.core.i18n.AppLanguage
import com.thawdezin.itpec.core.i18n.UiStrings
import com.thawdezin.itpec.ui.theme.Radius
import com.thawdezin.itpec.ui.theme.Spacing

@Composable
fun SettingsScreen(
    state: SettingsState,
    strings: UiStrings,
    onAction: (SettingsAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing.lg, vertical = Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg),
    ) {
        Text(
            text = strings.tabSettings,
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.semantics { heading() },
        )

        // 1. iOS update notice — only when the remote flag is on. Never tied to donation.
        if (state.updateAvailable) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(Radius.card),
                color = MaterialTheme.colorScheme.surfaceVariant,
            ) {
                Text(
                    text = strings.updateNoticeIos,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(Spacing.md),
                )
            }
        }

        // 2. Share / feedback
        SettingsRow(
            label = strings.shareFeedback,
            value = null,
            onClick = { onAction(SettingsAction.ShareApp) },
        )

        SettingsGroup {
            // 3. Light / Dark
            SettingsRow(
                label = strings.theme,
                value = if (state.theme == ThemeChoice.Dark) strings.dark else strings.light,
                onClick = { onAction(SettingsAction.SetTheme) },
            )
            RowDivider()
            // 4. English / Burmese
            SettingsRow(
                label = strings.language,
                value = if (state.language == AppLanguage.Burmese) strings.burmese else strings.english,
                onClick = {
                    onAction(
                        SettingsAction.SetLanguage(
                            if (state.language == AppLanguage.Burmese) {
                                AppLanguage.English
                            } else {
                                AppLanguage.Burmese
                            },
                        ),
                    )
                },
            )
            RowDivider()
            // 5. Study settings
            SettingsRow(
                label = strings.studySettings,
                value = strings.studySettingsDesc,
                onClick = { onAction(SettingsAction.OpenStudySettings) },
            )
        }

        SettingsGroup {
            // 6. Share App
            SettingsRow(
                label = strings.shareApp,
                value = null,
                onClick = { onAction(SettingsAction.ShareApp) },
            )
            RowDivider()
            // 7. More apps
            SettingsRow(
                label = strings.moreApps,
                value = null,
                onClick = { onAction(SettingsAction.OpenMoreApps) },
            )
            RowDivider()
            // 8. About App
            SettingsRow(
                label = strings.aboutApp,
                value = null,
                onClick = { onAction(SettingsAction.OpenAbout) },
            )
        }

        SettingsGroup {
            // 9. Support diagnostics — the one visible action is the copy, per §7.
            SettingsRow(
                label = strings.supportDiagnostics,
                value = strings.copyErrorLog,
                onClick = { onAction(SettingsAction.CopyErrorLog) },
            )
            // 10. Donation — hidden entirely when the platform policy says so.
            if (state.donate) {
                RowDivider()
                SettingsRow(
                    label = strings.donation,
                    value = null,
                    onClick = { onAction(SettingsAction.OpenDonation) },
                )
            }
            RowDivider()
            // 11. Contact
            SettingsRow(
                label = strings.contact,
                value = null,
                onClick = { onAction(SettingsAction.OpenContact) },
            )
        }

        if (state.resetProgressConfirming) {
            ResetProgressDialog(
                strings = strings,
                onConfirm = { onAction(SettingsAction.ConfirmResetProgress) },
                onDismiss = { onAction(SettingsAction.DismissResetProgress) },
            )
        }
    }
}

@Composable
private fun SettingsGroup(content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(Radius.card),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column { content() }
    }
}

@Composable
private fun RowDivider() {
    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
}

/**
 * One settings row. [value] is the current selection ("Dark", "မြန်မာ (Burmese)"); `null` means
 * this row leads somewhere rather than toggling, so the chevron carries the affordance.
 *
 * The whole row is the touch target — 56dp tall, well above the 48dp Android / 44pt iOS minimum.
 */
@Composable
private fun SettingsRow(
    label: String,
    value: String?,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = Spacing.lg)
            .height(Spacing.xxxl + Spacing.xl),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            if (value != null) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = "›",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ResetProgressDialog(
    strings: UiStrings,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = strings.resetProgressTitle, style = MaterialTheme.typography.headlineMedium) },
        text = { Text(text = strings.resetProgressBody, style = MaterialTheme.typography.bodyLarge) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(text = strings.resetProgressConfirm, style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = strings.cancel, style = MaterialTheme.typography.labelLarge)
            }
        },
        containerColor = MaterialTheme.colorScheme.surface,
    )
}
