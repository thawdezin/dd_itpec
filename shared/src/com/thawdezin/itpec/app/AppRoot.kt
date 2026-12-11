/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * The composable root. Platform entry points (MainActivity, ViewController) build the dependency
 * container and the root component, then call this exactly once.
 *
 * Ordering here is a rule, not a preference:
 *   1. theme wraps everything, so the chooser is already themed,
 *   2. the language chooser is blocking — nothing else renders until a language is stored,
 *   3. only then does the navigation host mount, so no feature can observe a half-configured app.
 */
package com.thawdezin.itpec.app

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.arkivanov.decompose.extensions.compose.stack.Children
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import com.thawdezin.itpec.app.ui.ExitConfirmationDialog
import com.thawdezin.itpec.app.ui.LanguageChooser
import com.thawdezin.itpec.app.ui.PendingScreen
import com.thawdezin.itpec.app.ui.TabsScaffold
import com.thawdezin.itpec.core.i18n.UiStrings
import com.thawdezin.itpec.core.i18n.stringsFor
import com.thawdezin.itpec.core.platform.usesEdgeSwipeBack
import com.thawdezin.itpec.core.ui.EdgeSwipeBack
import com.thawdezin.itpec.navigation.RootChild
import com.thawdezin.itpec.navigation.RootComponent
import com.thawdezin.itpec.ui.theme.AppTheme

@Composable
fun AppRoot(
    root: RootComponent,
    dependencies: AppDependencies,
) {
    val language by dependencies.settings.language.collectAsState()

    AppTheme(darkTheme = isSystemInDarkTheme()) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            val chosen = language
            if (chosen == null) {
                LanguageChooser(onChoose = dependencies.settings::chooseLanguage)
            } else {
                RootContent(root = root, strings = stringsFor(chosen))
            }
        }
    }
}

@Composable
private fun RootContent(
    root: RootComponent,
    strings: UiStrings,
) {
    val stack by root.stack.subscribeAsState()
    val exitRequested by root.exitRequested.collectAsState()

    Children(stack = stack) { child ->
        when (val instance = child.instance) {
            is RootChild.Tabs -> TabsScaffold(
                tabs = instance.component,
                strings = strings,
                onNavigate = root::push,
            )

            is RootChild.Pending -> EdgeSwipeBack(
                enabled = usesEdgeSwipeBack,
                onBack = root::onBack,
            ) {
                PendingScreen(
                    configuration = instance.configuration,
                    strings = strings,
                    onBack = root::onBack,
                )
            }
        }
    }

    if (exitRequested) {
        ExitConfirmationDialog(
            strings = strings,
            onConfirm = root::confirmExit,
            onDismiss = root::dismissExitRequest,
        )
    }
}
