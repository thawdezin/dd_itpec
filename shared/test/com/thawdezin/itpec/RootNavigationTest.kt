/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * Locks in docs/UI_CONTRACT.md §4 back behaviour and the tab rule, using a real Decompose stack so
 * the test exercises the same code the app runs.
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
import com.thawdezin.itpec.navigation.RootChild
import com.thawdezin.itpec.navigation.RootComponent
import com.thawdezin.itpec.navigation.RootConfig
import com.thawdezin.itpec.navigation.TabConfig
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RootNavigationTest {

    private fun newRoot(onExit: () -> Unit = {}): RootComponent {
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
            exitApp = onExit,
        )
    }

    @Test
    fun `starts on the tab host with nothing in the back stack`() {
        val root = newRoot()
        assertTrue(root.stack.value.active.instance is RootChild.Tabs)
        assertTrue(root.stack.value.backStack.isEmpty())
        assertFalse(root.exitRequested.value)
    }

    @Test
    fun `pushing a route grows the stack and back pops exactly one level`() {
        val root = newRoot()

        root.push(RootConfig.About)
        root.push(RootConfig.FormulaSheet)
        assertEquals(2, root.stack.value.backStack.size)
        assertEquals(RootConfig.FormulaSheet, root.stack.value.active.configuration)

        root.onBack()
        assertEquals(1, root.stack.value.backStack.size)
        assertEquals(RootConfig.About, root.stack.value.active.configuration)

        root.onBack()
        assertTrue(root.stack.value.backStack.isEmpty())
        assertTrue(root.stack.value.active.instance is RootChild.Tabs)
    }

    @Test
    fun `pushing the same route twice does not stack it twice`() {
        val root = newRoot()
        root.push(RootConfig.Vault)
        root.push(RootConfig.Vault)
        assertEquals(1, root.stack.value.backStack.size)
    }

    @Test
    fun `back at the root asks for confirmation instead of popping or exiting`() {
        var exited = false
        val root = newRoot(onExit = { exited = true })

        root.onBack()

        assertTrue(root.exitRequested.value)
        assertFalse(exited)
        assertTrue(root.stack.value.backStack.isEmpty())

        root.dismissExitRequest()
        assertFalse(root.exitRequested.value)
        assertFalse(exited)
    }

    @Test
    fun `confirming exit calls the platform exit hook once`() {
        var exits = 0
        val root = newRoot(onExit = { exits++ })

        root.onBack()
        root.confirmExit()

        assertEquals(1, exits)
        assertFalse(root.exitRequested.value)
    }

    @Test
    fun `switching tabs never grows the root back stack`() {
        val root = newRoot()
        val tabs = (root.stack.value.active.instance as RootChild.Tabs).component

        tabs.selectTab(TabConfig.Learn)
        tabs.selectTab(TabConfig.Practice)
        tabs.selectTab(TabConfig.Settings)

        assertEquals(TabConfig.Settings, tabs.stack.value.active.configuration)
        assertTrue(root.stack.value.backStack.isEmpty())
    }

    @Test
    fun `selecting the current tab is a no-op`() {
        val root = newRoot()
        val tabs = (root.stack.value.active.instance as RootChild.Tabs).component
        val before = tabs.stack.value.active.key

        tabs.selectTab(TabConfig.Home)

        assertEquals(before, tabs.stack.value.active.key)
    }
}
