/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 */
package com.thawdezin.itpec.app

import com.thawdezin.itpec.core.i18n.AppLanguage
import com.thawdezin.itpec.core.storage.PreferenceKeys
import com.thawdezin.itpec.core.storage.Preferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * App-level preferences exposed as state.
 *
 * [language] is null until the learner picks one — that is what drives the blocking first-launch
 * chooser (docs/UI_CONTRACT.md §8.1).
 */
class AppSettings(private val preferences: Preferences) {

    private val _language = MutableStateFlow(
        AppLanguage.fromCode(preferences.getString(PreferenceKeys.LANGUAGE)),
    )
    val language: StateFlow<AppLanguage?> = _language.asStateFlow()

    fun chooseLanguage(language: AppLanguage) {
        preferences.putString(PreferenceKeys.LANGUAGE, language.code)
        _language.value = language
    }
}
