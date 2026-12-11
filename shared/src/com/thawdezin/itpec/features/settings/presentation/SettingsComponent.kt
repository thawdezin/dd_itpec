/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * Settings component (docs/UI_CONTRACT.md §7, W2-22/W2-23).
 *
 * It is the feature's state holder: it maps typed [SettingsAction] values onto [AppSettings] and
 * signals the shell for anything that leaves the tab. It never navigates itself — the root owns the
 * stack — and it never invents copy; the screen reads the catalog.
 *
 * Theme and language are applied through [AppSettings], whose flows the app root already collects,
 * so a change re-renders without a restart (W2-23).
 */
package com.thawdezin.itpec.features.settings

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.essenty.lifecycle.doOnDestroy
import com.thawdezin.itpec.app.AppSettings
import com.thawdezin.itpec.app.ThemeOverride
import com.thawdezin.itpec.core.i18n.AppLanguage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

interface SettingsComponent {
    val state: StateFlow<SettingsState>

    fun onAction(action: SettingsAction)
}

class DefaultSettingsComponent(
    componentContext: ComponentContext,
    private val appSettings: AppSettings,
    /** Platform policy: whether the donation section may be shown at all. */
    private val donationAllowed: Boolean,
    /** Leaves the tab. The root decides which route; this only names the intent. */
    private val onNavigate: (SettingsAction) -> Unit,
    private val onCopyErrorLog: () -> Unit,
    private val scope: CoroutineScope,
) : SettingsComponent {

    private val _state = MutableStateFlow(
        SettingsState(
            theme = appSettings.theme.value?.toChoice() ?: ThemeChoice.Light,
            language = appSettings.language.value,
            donate = donationAllowed,
        ),
    )
    override val state: StateFlow<SettingsState> = _state.asStateFlow()

    init {
        componentContext.lifecycle.doOnDestroy { scope.cancel() }
        // Preferences can change outside this screen (the first-launch chooser writes the language),
        // so mirror them rather than snapshotting once.
        scope.launch {
            appSettings.language.collect { language -> _state.value = _state.value.copy(language = language) }
        }
        scope.launch {
            appSettings.theme.collect { theme ->
                if (theme != null) _state.value = _state.value.copy(theme = theme.toChoice())
            }
        }
    }

    override fun onAction(action: SettingsAction) {
        when (action) {
            SettingsAction.SetTheme -> {
                val next = when (_state.value.theme) {
                    ThemeChoice.Light -> ThemeOverride.Dark
                    ThemeChoice.Dark -> ThemeOverride.Light
                }
                appSettings.chooseTheme(next)
                _state.value = _state.value.copy(theme = next.toChoice())
            }

            is SettingsAction.SetLanguage -> {
                appSettings.chooseLanguage(action.language)
                _state.value = _state.value.copy(language = action.language)
            }

            // Destructive: asks first, clears only on the explicit confirm (W2-27).
            SettingsAction.ResetProgress ->
                _state.value = _state.value.copy(resetProgressConfirming = true)

            SettingsAction.DismissResetProgress ->
                _state.value = _state.value.copy(resetProgressConfirming = false)

            SettingsAction.ConfirmResetProgress -> {
                _state.value = _state.value.copy(resetProgressConfirming = false)
                onNavigate(SettingsAction.ConfirmResetProgress)
            }

            SettingsAction.CopyErrorLog -> onCopyErrorLog()

            // Everything else leaves the tab; the root maps it to a typed route.
            else -> onNavigate(action)
        }
    }

    private fun ThemeOverride.toChoice(): ThemeChoice = when (this) {
        ThemeOverride.Light -> ThemeChoice.Light
        ThemeOverride.Dark -> ThemeChoice.Dark
    }
}
