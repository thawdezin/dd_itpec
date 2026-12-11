/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * Root navigation. docs/UI_CONTRACT.md §4: one root ChildStack, serializable configs, no string
 * routes, no navigation from inside a ViewModel.
 *
 * Back contract:
 *   - a pushed root route pops exactly one level,
 *   - the root itself never pops,
 *   - back at the root raises an exit confirmation instead of closing the app.
 * The tab stack is deliberately *not* part of the back chain: switching tabs uses `bringToFront`
 * and must not grow the back history (see TabsComponent).
 */
package com.thawdezin.itpec.navigation

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.childStack
import com.arkivanov.decompose.router.stack.pop
import com.arkivanov.decompose.router.stack.pushToFront
import com.arkivanov.decompose.value.Value
import com.arkivanov.essenty.backhandler.BackCallback
import com.thawdezin.itpec.app.AppDependencies
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

interface RootComponent {
    val stack: Value<ChildStack<RootConfig, RootChild>>

    /** True while the "leave the app?" confirmation is showing. */
    val exitRequested: StateFlow<Boolean>

    /**
     * Pushes [configuration]. If the same destination is already in the stack it is moved to the
     * top instead of being added twice, so a repeat tap is a no-op and a route reached again by a
     * different path does not violate Decompose's unique-configuration rule.
     */
    fun push(configuration: RootConfig)

    /** One level of back, or an exit confirmation at the root. */
    fun onBack()

    fun dismissExitRequest()

    fun confirmExit()
}

/**
 * What a root route actually renders.
 *
 * [Pending] is the W0 stand-in for a route whose feature has not landed yet. Each one is replaced
 * by a typed child (`TopicDetail`, `CardReader`, `Drill`, …) as that feature ships, and the
 * `Pending` branch shrinks until it is deleted.
 */
sealed interface RootChild {
    data class Tabs(val component: TabsComponent) : RootChild

    data class Pending(val configuration: RootConfig) : RootChild
}

class DefaultRootComponent(
    private val componentContext: ComponentContext,
    // Held for the children that land in W1/W2 (TopicDetail, Drill, Mock…). W0 children are
    // placeholders and need nothing yet.
    @Suppress("unused") private val dependencies: AppDependencies,
    private val exitApp: () -> Unit,
) : RootComponent {

    private val navigation = StackNavigation<RootConfig>()

    override val stack: Value<ChildStack<RootConfig, RootChild>> = componentContext.childStack(
        source = navigation,
        serializer = RootConfig.serializer(),
        initialStack = { listOf(RootConfig.Tabs) },
        key = KEY_ROOT,
        // Back is handled below so that the root can raise an exit confirmation instead of
        // silently doing nothing when the stack is down to one entry.
        handleBackButton = false,
        childFactory = ::createChild,
    )

    private val _exitRequested = MutableStateFlow(false)
    override val exitRequested: StateFlow<Boolean> = _exitRequested.asStateFlow()

    /**
     * Registered once, never re-registered: the callback stays in the dispatcher and the stack
     * decides what back means. Registering from a composable would reorder callbacks on every
     * recomposition and make back handling depend on render order.
     */
    init {
        componentContext.backHandler.register(BackCallback { onBack() })
    }

    override fun push(configuration: RootConfig) {
        // pushToFront, not push or pushNew.
        //
        // Decompose requires configurations to be unique *anywhere* in a stack and throws
        // `IllegalStateException` otherwise — a crash from a click handler. `pushNew` only compares
        // against the top, so `Tabs -> About -> FormulaSheet -> About` (reaching a route again
        // through a different path) would crash the app.
        //
        // pushToFront is the single-top semantic navigation-ios.md asks for: an existing entry is
        // moved to the top instead of being duplicated, and a repeat tap on the current screen
        // leaves the stack unchanged rather than growing it.
        navigation.pushToFront(configuration)
    }

    override fun onBack() {
        if (stack.value.backStack.isNotEmpty()) {
            navigation.pop()
        } else if (!_exitRequested.value) {
            _exitRequested.value = true
        }
    }

    override fun dismissExitRequest() {
        _exitRequested.value = false
    }

    override fun confirmExit() {
        _exitRequested.value = false
        exitApp()
    }

    private fun createChild(
        configuration: RootConfig,
        componentContext: ComponentContext,
    ): RootChild = when (configuration) {
        RootConfig.Tabs -> RootChild.Tabs(
            DefaultTabsComponent(
                componentContext = componentContext,
                dependencies = dependencies,
                onNavigate = ::push,
            ),
        )

        else -> RootChild.Pending(configuration)
    }

    private companion object {
        const val KEY_ROOT = "root"
    }
}
