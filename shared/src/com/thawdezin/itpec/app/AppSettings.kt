/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * App-level preferences exposed as state.
 *
 * [language] is null until the learner picks one — that is what drives the blocking first-launch
 * chooser (docs/UI_CONTRACT.md §8.1). [themeOverride] is null until the learner picks Light or
 * Dark, so "follow the system" stays the default and the app does not fight the OS on first launch.
 */
package com.thawdezin.itpec.app

import com.thawdezin.itpec.core.i18n.AppLanguage
import com.thawdezin.itpec.core.storage.PreferenceKeys
import com.thawdezin.itpec.core.storage.Preferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Explicit Light/Dark choice. Absence of a choice means "follow the system". */
enum class ThemeOverride { Light, Dark }

class AppSettings(private val preferences: Preferences) {

    private val _language = MutableStateFlow(
        AppLanguage.fromCode(preferences.getString(PreferenceKeys.LANGUAGE)),
    )
    val language: StateFlow<AppLanguage?> = _language.asStateFlow()

    private val _theme = MutableStateFlow(
        when (preferences.getString(PreferenceKeys.THEME)) {
            ThemeOverride.Light.name -> ThemeOverride.Light
            ThemeOverride.Dark.name -> ThemeOverride.Dark
            else -> null
        },
    )
    val theme: StateFlow<ThemeOverride?> = _theme.asStateFlow()

    fun chooseLanguage(language: AppLanguage) {
        preferences.putString(PreferenceKeys.LANGUAGE, language.code)
        _language.value = language
    }

    fun chooseTheme(theme: ThemeOverride) {
        preferences.putString(PreferenceKeys.THEME, theme.name)
        _theme.value = theme
    }

    /**
     * Locale for resolving content. Falls back to Burmese, not English: content is Burmese-only
     * (D-07), so an unset preference must never turn a missing `my` into an English fallback
     * (CONTENT_SCHEMA.md §3.1).
     */
    fun localeCode(): String = (_language.value ?: AppLanguage.Burmese).code
}
