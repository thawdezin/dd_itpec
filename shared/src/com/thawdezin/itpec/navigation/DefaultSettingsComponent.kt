/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 */
package com.thawdezin.itpec.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.thawdezin.itpec.features.settings.SettingsScreen
import com.thawdezin.itpec.features.settings.SettingsViewModel
import com.thawdezin.itpec.core.i18n.UiStrings
import com.thawdezin.itpec.core.i18n.AppLanguage
import com.thawdezin.itpec.core.i18n.stringsFor
import com.thawdezin.itpec.core.storage.PreferenceKeys
import com.thawdezin.itpec.core.storage.createPreferences
import com.thawdezin.itpec.app.AppSettings

/**
 * W0 stand-in for the Settings tab. In W1/W2 this will be replaced by the real
 * SettingsScreen composable wired through the dependency container.
 *
 * Creates a minimal [SettingsViewModel] with [createPreferences()] so the settings
 * rows render and preferences can be persisted. The [UiStrings] are resolved for
 * the current language chooser selection.
 */
@Composable
fun DefaultSettingsComponent() {
    val preferences = createPreferences()
    val appSettings = AppSettings(preferences)
    val viewModel = SettingsViewModel(preferences = preferences)

    // Read the current language from preferences (sync read at init time)
    val languageCode = preferences.getString(PreferenceKeys.LANGUAGE) ?: "en"
    val appLanguage = AppLanguage.fromCode(languageCode) ?: AppLanguage.English
    val strings = stringsFor(appLanguage)

    SettingsScreen(
        viewModel = viewModel,
        strings = strings,
        appSettings = appSettings,
    )
}