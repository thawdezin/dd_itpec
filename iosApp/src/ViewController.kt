/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * iOS entry point. `ComposeUIViewController` is not inside a UINavigationController, so the app owns
 * its own lifecycle registry; it is driven to RESUMED once here and the leading-edge swipe-back in
 * shared code provides the gesture iOS users expect.
 */
package com.thawdezin.itpec

import androidx.compose.ui.window.ComposeUIViewController
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.arkivanov.essenty.lifecycle.resume
import com.thawdezin.itpec.app.AppDependencies
import com.thawdezin.itpec.app.AppRoot
import com.thawdezin.itpec.navigation.DefaultRootComponent
import platform.UIKit.UIViewController

private val rootLifecycle = LifecycleRegistry()

fun ViewController(): UIViewController {
    rootLifecycle.resume()

    val dependencies = AppDependencies.create()
    val root = DefaultRootComponent(
        componentContext = DefaultComponentContext(lifecycle = rootLifecycle),
        dependencies = dependencies,
        // iOS apps are never closed programmatically; the root exit confirmation is unreachable
        // there because back at the root does not exist.
        exitApp = {},
    )

    return ComposeUIViewController {
        AppRoot(root = root, dependencies = dependencies)
    }
}
