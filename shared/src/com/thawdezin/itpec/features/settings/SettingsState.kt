/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * Settings contract (docs/UI_CONTRACT.md §7). Actions are typed and feature-scoped — no strings,
 * no booleans, no navigation from inside the state holder.
 */
package com.thawdezin.itpec.features.settings

import com.thawdezin.itpec.core.i18n.AppLanguage

/** Presentation state for the Settings tab. */
data class SettingsState(
    val theme: ThemeChoice = ThemeChoice.Light,
    /** Null until the learner has chosen a language; the blocking chooser covers that case. */
    val language: AppLanguage? = null,
    /** True when the remote config says an iOS update is waiting. Gates the notice row. */
    val updateAvailable: Boolean = false,
    /**
     * Whether the donation section is shown. Platform policy decides: it is hidden entirely on iOS
     * when the store rules require it, rather than shown disabled (UI_CONTRACT.md §7).
     */
    val donate: Boolean = false,
    /** True while the destructive reset confirmation is on screen. */
    val resetProgressConfirming: Boolean = false,
)

enum class ThemeChoice { Light, Dark }

/** Typed input into the Settings feature. */
sealed interface SettingsAction {
    data object SetTheme : SettingsAction

    data class SetLanguage(val language: AppLanguage) : SettingsAction

    data object ShareApp : SettingsAction

    data object OpenStudySettings : SettingsAction

    data object OpenMoreApps : SettingsAction

    data object OpenAbout : SettingsAction

    data object CopyErrorLog : SettingsAction

    data object OpenDonation : SettingsAction

    data object OpenContact : SettingsAction

    data object ResetProgress : SettingsAction

    data object ConfirmResetProgress : SettingsAction

    data object DismissResetProgress : SettingsAction
}
