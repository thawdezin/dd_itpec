/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 */
package com.thawdezin.itpec.features.settings

import com.thawdezin.itpec.core.i18n.AppLanguage
import com.thawdezin.itpec.core.storage.PreferenceKeys
import com.thawdezin.itpec.core.storage.Preferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * UI state for the Settings screen.
 *
 * The screen renders rows based on this state. All UI chrome strings are bilingual
 * (EN + MY) per D-07 / UI_CONTRACT.md §8.1.
 */
data class SettingsState(
    /** Current UI theme selection. */
    val theme: ThemeChoice,

    /** Current language selection; null until the user picks one on first launch. */
    val language: AppLanguage?,

    /** Whether the donate flag is active (used to gate the iOS update notice). */
    val donate: Boolean,

    /** Error state for the support diagnostics copy operation. */
    val error: UiError?,

    /** Whether the reset-progress confirmation is showing. */
    val resetProgressConfirming: Boolean,
)

enum class ThemeChoice { Light, Dark }