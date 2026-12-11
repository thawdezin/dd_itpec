/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * Root stack invariants that only a real Decompose stack can prove. `RootNavigationTest` covers the
 * documented behaviour; this file pins the failure mode that a shallow guard misses:
 * Decompose rejects a duplicate configuration *anywhere* in the stack, not just on top.
 */
package com.thawdezin.itpec

import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.arkivanov.essenty.lifecycle.resume
import com.thawdezin.itpec.app.AppDependencies
import com.thawdezin.itpec.app.AppSettings
import com.thawdezin.itpec.core.content.ContentSource
import com.thawdezin.itpec.features.learn.data.LearnRepository
import com.thawdezin.itpec.navigation.DefaultRootComponent
import com.thawdezin.itpec.navigation.RootComponent
import com.thawdezin.itpec.navigation.RootConfig
import kotlin.test.Test
import kotlin.test.assertEquals

class RootStackIntegrityTest {

    private fun newRoot(): RootComponent {
        val preferences = FakePreferences()
        val lifecycle = LifecycleRegistry()
        lifecycle.resume()
        return DefaultRootComponent(
            componentContext = DefaultComponentContext(lifecycle = lifecycle),
            dependencies = AppDependencies(
                preferences = preferences,
                settings = AppSettings(preferences),
                content = ContentSource(),
                learn = LearnRepository(ContentSource()),
            ),
            exitApp = {},
        )
    }

    /**
     * A pushed route can reach the same destination again through a different path — "review this
     * topic" from a drill result while that topic is already open below. Decompose requires unique
     * configurations and throws `IllegalStateException` otherwise, which would crash the app from a
     * click handler, so the component must not forward the duplicate.
     *
     * The fix is single-top semantics (`pushToFront`): the existing entry moves to the top. That is
     * better than ignoring the tap, because ignoring leaves the learner staring at a screen that did
     * not change after a deliberate action.
     */
    @Test
    fun `pushing a route that is already deeper in the stack moves it to the top without crashing`() {
        val root = newRoot()

        root.push(RootConfig.About)
        root.push(RootConfig.FormulaSheet)

        // Same configuration as the bottom of the stack, not the top.
        root.push(RootConfig.About)

        // Moved to the front, never duplicated: the stack is still unique.
        assertEquals(RootConfig.About, root.stack.value.active.configuration)
        assertEquals(2, root.stack.value.backStack.size)

        // Back now returns to the screen the learner was on before this tap.
        root.onBack()
        assertEquals(RootConfig.FormulaSheet, root.stack.value.active.configuration)
    }

    /**
     * Tab routes and pushed routes live in different stacks, so this only checks that repeated tab
     * switching keeps the root stack at one entry.
     */
    @Test
    fun `tab switching after a push does not duplicate the tab host`() {
        val root = newRoot()

        root.push(RootConfig.Vault)
        root.onBack()
        root.push(RootConfig.Vault)

        assertEquals(RootConfig.Vault, root.stack.value.active.configuration)
        assertEquals(1, root.stack.value.backStack.size)
    }
}
