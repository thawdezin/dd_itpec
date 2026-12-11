/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * Tab navigation. docs/UI_CONTRACT.md §4: the tab bar owns its own ChildStack and switching tabs
 * uses `bringToFront`, so tapping tabs never grows the root back stack and each tab keeps its own
 * saved state (scroll position, pager page) through `Children`'s SaveableStateHolder.
 *
 * W0 renders a placeholder per tab. W1/W2 replace `TabChild.Placeholder` with the real feature
 * components one at a time; the stack, the keys and the selected-tab logic do not change.
 */
package com.thawdezin.itpec.navigation

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.bringToFront
import com.arkivanov.decompose.router.stack.childStack
import com.arkivanov.decompose.value.Value

interface TabsComponent {
    val stack: Value<ChildStack<TabConfig, TabChild>>

    fun selectTab(tab: TabConfig)
}

sealed interface TabChild {
    data class Placeholder(val tab: TabConfig) : TabChild
}

class DefaultTabsComponent(
    componentContext: ComponentContext,
) : TabsComponent {

    private val navigation = StackNavigation<TabConfig>()

    override val stack: Value<ChildStack<TabConfig, TabChild>> = componentContext.childStack(
        source = navigation,
        serializer = TabConfig.serializer(),
        initialStack = { listOf(DEFAULT_TAB) },
        key = KEY_TABS,
        handleBackButton = false,
        childFactory = { configuration, _ -> TabChild.Placeholder(configuration) },
    )

    override fun selectTab(tab: TabConfig) {
        if (stack.value.active.configuration == tab) return
        navigation.bringToFront(tab)
    }

    private companion object {
        const val KEY_TABS = "tabs"
        val DEFAULT_TAB: TabConfig = TabConfig.Home
    }
}
