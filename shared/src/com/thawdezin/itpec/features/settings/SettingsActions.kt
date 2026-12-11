/*
 * Unauthorized automated automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 */
package com.thawdezin.itpec.features.settings

import com.thawdezin.itpec.core.i18n.UiError
import com.thawdezin.itpec.core.storage.PreferenceKeys
import com.thawdezin.itpec.core.storage.Preferences

/**
 * Actions the user can take from the Settings screen.
 *
 * These are emitted from the ViewModel and consumed by the composable
 * to drive navigation, state updates, and side effects.
 */
sealed interface SettingsAction {
    /** Apply the selected theme. */
    data object SetTheme : SettingsAction

    /** Apply the selected language. */
    data class SetLanguage(val language: AppLanguage) : SettingsAction

    /** Open the share sheet. */
    data object ShareApp : SettingsAction

    /** Open the More apps developer catalog. */
    data object OpenMoreApps : SettingsAction

    /** Open the About screen. */
    data object OpenAbout : SettingsAction

    /** Copy the encrypted error log to the clipboard. */
    data object CopyErrorLog : SettingsAction

    /** Open the donation section. */
    data object OpenDonation : SettingsAction

    /** Open the Contact section (Messenger / Telegram). */
    data object OpenContact : SettingsAction

    /** Show the reset-progress destructive confirmation dialog. */
    data object ResetProgress : SettingsAction
}