/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * W2-04 — CardReader screen. One card per page, swipe or tap to move.
 *
 * The pager and the component hold the same index, so the two must not fight. Both directions are
 * guarded by an inequality check, which makes the pair converge instead of ping-ponging: the pager
 * only reports a page it is actually on, and it only animates when the component moved it.
 *
 * The card body scrolls vertically because a Burmese card can be 680 characters on a small phone;
 * the page itself never scrolls horizontally beyond the swipe.
 */
package com.thawdezin.itpec.features.learn.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import com.thawdezin.itpec.core.i18n.UiStrings
import com.thawdezin.itpec.core.ui.components.EmptyState
import com.thawdezin.itpec.core.ui.components.ErrorState
import com.thawdezin.itpec.core.ui.components.ExampleBlock
import com.thawdezin.itpec.core.ui.components.LabelledBlock
import com.thawdezin.itpec.core.ui.components.LoadingState
import com.thawdezin.itpec.core.ui.components.TrapCallout
import com.thawdezin.itpec.ui.theme.Spacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardReaderScreen(
    component: CardReaderComponent,
    strings: UiStrings,
    modifier: Modifier = Modifier,
) {
    val state by component.state.subscribeAsState()
    val total = state.cards.size

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (total == 0) "" else "${state.index + 1} / $total",
                        style = MaterialTheme.typography.titleLarge,
                    )
                },
                navigationIcon = {
                    TextButton(onClick = component::onClose) {
                        Text(text = strings.close, style = MaterialTheme.typography.labelLarge)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                ),
            )
        },
        bottomBar = {
            if (state.phase == CardReaderUiState.Phase.Ready && total > 0) {
                Surface(color = MaterialTheme.colorScheme.surface) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(Spacing.lg),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                    ) {
                        OutlinedButton(
                            onClick = component::markReview,
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(
                                text = strings.reviewLater,
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                        Button(
                            onClick = component::markKnown,
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(text = strings.gotIt, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        },
    ) { padding ->
        when {
            state.phase == CardReaderUiState.Phase.Loading ->
                LoadingState(modifier = Modifier.padding(padding))

            state.phase == CardReaderUiState.Phase.Error -> ErrorState(
                title = strings.errorTitle,
                body = strings.errorContentBody,
                retryLabel = strings.retry,
                onRetry = component::retry,
                modifier = Modifier.padding(padding),
            )

            total == 0 -> EmptyState(
                title = strings.noContentTitle,
                body = strings.noContentBody,
                modifier = Modifier.padding(padding),
            )

            else -> Pager(state = state, component = component, strings = strings, modifier = Modifier.padding(padding))
        }
    }
}

@Composable
private fun Pager(
    state: CardReaderUiState,
    component: CardReaderComponent,
    strings: UiStrings,
    modifier: Modifier = Modifier,
) {
    val pagerState = rememberPagerState(
        initialPage = state.index,
        pageCount = { state.cards.size },
    )

    // Pager → component. Only reports a page it has settled on.
    LaunchedEffect(pagerState.currentPage) {
        if (pagerState.currentPage != state.index) component.onPageChange(pagerState.currentPage)
    }
    // Component → pager. Only animates when the two actually disagree, so `Got it` moves the page
    // and a swipe does not bounce back.
    LaunchedEffect(state.index) {
        if (pagerState.currentPage != state.index) pagerState.animateScrollToPage(state.index)
    }

    HorizontalPager(
        state = pagerState,
        modifier = modifier.fillMaxSize(),
    ) { page ->
        val card = state.cards[page]
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.lg, vertical = Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Text(
                text = card.title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            LabelledBlock(label = strings.ruleLabel) {
                Text(
                    text = card.rule,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Text(
                text = card.body,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            LabelledBlock(label = strings.trapLabel) {
                TrapCallout(text = card.trap)
            }
            LabelledBlock(label = strings.exampleLabel) {
                ExampleBlock(text = card.example)
            }
            // Breathing room so the last block is not glued to the bottom bar.
            Spacer(modifier = Modifier.height(Spacing.xxl))
        }
    }
}
