/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 */
package com.thawdezin.itpec.features.settings

import com.thawdezin.itpec.features.settings.SettingsAction
import com.thawdezin.itpec.core.i18n.AppLanguage
import com.thawdezin.itpec.core.i18n.UiError
import com.thawdezin.itpec.core.storage.PreferenceKeys
import com.thawdezin.itpec.core.storage.Preferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * ViewModel for the Settings screen.
 *
 * Holds UI state and handles user actions. Dependencies are minimal:
 * only [Preferences] for persisting theme and language choices.
 */
class SettingsViewModel(
    private val preferences: Preferences,
) : ViewModel() {

    private val _state = MutableStateFlow(
        SettingsState(
            theme = if (preferences.getString(PreferenceKeys.THEME)?.equals("dark") == true) ThemeChoice.Dark else ThemeChoice.Light,
            language = AppLanguage.fromCode(preferences.getString(PreferenceKeys.LANGUAGE)),
            donate = false,
            error = null,
            resetProgressConfirming = false,
        )
    )
    val state: StateFlow<SettingsState> = _state.asStateFlow()

    fun onAction(action: SettingsAction) {
        when (action) {
            SetTheme -> {
                val newTheme = if (_state.value.theme == ThemeChoice.Light) ThemeChoice.Dark else ThemeChoice.Light
                preferences.putString(PreferenceKeys.THEME, if (newTheme == ThemeChoice.Dark) "dark" else "light")
                _state.value = _state.value.copy(theme = newTheme)
            }
            SetLanguage(language) -> {
                preferences.putString(PreferenceKeys.LANGUAGE, language.code)
                _state.value = _state.value.copy(language = language)
            }
            ShareApp -> {
                // TODO: emit effect to open share sheet
            }
            OpenMoreApps -> {
                // TODO: navigate to More apps screen
            }
            OpenAbout -> {
                // TODO: navigate to About screen
            }
            CopyErrorLog -> {
                // TODO: copy encrypted error log to clipboard
            }
            OpenDonation -> {
                // TODO: navigate to donation section
            }
            OpenContact -> {
                // TODO: navigate to Contact section (Messenger / Telegram)
            }
            ResetProgress -> {
                // TODO: show destructive confirmation dialog
            }
        }
    }
}