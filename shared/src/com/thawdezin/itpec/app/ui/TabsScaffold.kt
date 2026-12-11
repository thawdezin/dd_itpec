/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * The four-tab shell. Owns the bottom bar and the tab ChildStack's `Children`. Screens inside a
 * tab never draw the bar themselves.
 */
package com.thawdezin.itpec.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import com.arkivanov.decompose.extensions.compose.stack.Children
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import com.thawdezin.itpec.core.i18n.UiStrings
import com.thawdezin.itpec.navigation.RootConfig
import com.thawdezin.itpec.navigation.TabChild
import com.thawdezin.itpec.navigation.TabConfig
import com.thawdezin.itpec.navigation.TabsComponent
import com.thawdezin.itpec.ui.theme.Radius
import com.thawdezin.itpec.ui.theme.Spacing

@Composable
fun TabsScaffold(
    tabs: TabsComponent,
    strings: UiStrings,
    onNavigate: (RootConfig) -> Unit,
) {
    val stack by tabs.stack.subscribeAsState()
    val selected = stack.active.configuration

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            TabBar(
                items = tabItems(strings),
                selected = selected,
                onSelect = tabs::selectTab,
            )
        },
    ) { padding ->
        Children(
            stack = stack,
            modifier = Modifier.fillMaxSize().padding(padding),
        ) { child ->
            when (val instance = child.instance) {
                is TabChild.Placeholder -> TabPlaceholder(
                    tab = instance.tab,
                    strings = strings,
                    onNavigate = onNavigate,
                )
                else -> Unit
            }
        }
    }
}

private fun tabItems(strings: UiStrings): List<Pair<TabConfig, String>> = listOf(
    TabConfig.Home to strings.tabHome,
    TabConfig.Learn to strings.tabLearn,
    TabConfig.Practice to strings.tabPractice,
    TabConfig.Settings to strings.tabSettings,
)

/**
 * Text-only bar. Icons arrive with the design pass in W2 — a nav bar built from text needs no icon
 * dependency and reads correctly in Burmese, which is the language most users will see.
 */
@Composable
private fun TabBar(
    items: List<Pair<TabConfig, String>>,
    selected: TabConfig,
    onSelect: (TabConfig) -> Unit,
) {
    Surface(color = MaterialTheme.colorScheme.surface) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = Spacing.sm, vertical = Spacing.sm),
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            items.forEach { (config, label) ->
                val isSelected = config == selected
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(Radius.button))
                        .background(
                            if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                Color.Transparent
                            },
                        )
                        .clickable(role = Role.Tab) { onSelect(config) }
                        .padding(horizontal = Spacing.xs, vertical = Spacing.md),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
            }
        }
    }
}

/** W0 stand-in for a tab whose feature has not landed yet. */
@Composable
private fun TabPlaceholder(
    tab: TabConfig,
    strings: UiStrings,
    onNavigate: (RootConfig) -> Unit,
) {
    val title = tabItems(strings).first { it.first == tab }.second
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = Spacing.xxl, vertical = Spacing.xxl),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = strings.inProgress,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        // W0-07 navigation probe. Delete when the first real screen ships in W1.
        if (tab == TabConfig.Home) {
            Box(Modifier.padding(top = Spacing.xxl)) {
                NavigationProbe(onNavigate = onNavigate)
            }
        }
    }
}
