/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * Android entry point. Order matters: the application context is installed before anything asks for
 * preferences, and the Decompose context is created after `super.onCreate` so that the saved-state
 * registry exists and the navigation stack survives process death.
 */
package com.thawdezin.itpec

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.arkivanov.decompose.defaultComponentContext
import com.thawdezin.itpec.app.AppDependencies
import com.thawdezin.itpec.app.AppRoot
import com.thawdezin.itpec.app.ui.LanguageChooser
import com.thawdezin.itpec.core.storage.installAndroidContext
import com.thawdezin.itpec.navigation.DefaultRootComponent
import com.thawdezin.itpec.ui.theme.AppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installAndroidContext(this)
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val dependencies = AppDependencies.create()
        val root = DefaultRootComponent(
            componentContext = defaultComponentContext(),
            dependencies = dependencies,
            exitApp = { finish() },
        )

        setContent {
            AppRoot(root = root, dependencies = dependencies)
        }
    }
}

/** Previews render a stateless screen; they never build the dependency container. */
@Preview
@Composable
fun LanguageChooserPreview() {
    AppTheme(darkTheme = false) {
        LanguageChooser(onChoose = {})
    }
}
