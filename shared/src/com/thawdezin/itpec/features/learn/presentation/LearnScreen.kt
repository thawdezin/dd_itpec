/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * W2-02 — Learn screen. A pure function of [LearnUiState]; every interaction goes back through the
 * component. The list state is `rememberLazyListState`, which is saveable, so scroll position
 * survives both a tab switch and a push to TopicDetail (Decompose's SaveableStateHolder keeps it).
 */
package com.thawdezin.itpec.features.learn.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import com.thawdezin.itpec.core.i18n.UiStrings
import com.thawdezin.itpec.core.ui.components.DomainTile
import com.thawdezin.itpec.core.ui.components.DomainTileTopic
import com.thawdezin.itpec.core.ui.components.EmptyState
import com.thawdezin.itpec.core.ui.components.ErrorState
import com.thawdezin.itpec.core.ui.components.LoadingState
import com.thawdezin.itpec.core.ui.components.SearchField
import com.thawdezin.itpec.core.ui.components.SegmentedChips
import com.thawdezin.itpec.features.learn.domain.DomainSummary
import com.thawdezin.itpec.features.learn.domain.LearnEmpty
import com.thawdezin.itpec.features.learn.domain.LearnFilter
import com.thawdezin.itpec.ui.theme.Spacing

@Composable
fun LearnScreen(
    component: LearnComponent,
    strings: UiStrings,
    modifier: Modifier = Modifier,
) {
    val state by component.state.subscribeAsState()

    Column(modifier = modifier.fillMaxSize()) {
        Text(
            text = strings.learnTitle,
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(
                start = Spacing.lg,
                end = Spacing.lg,
                top = Spacing.lg,
                bottom = Spacing.md,
            ),
        )

        // Search and chips stay pinned: a learner narrowing 64 topics scrolls the results, not the
        // controls that produced them.
        if (state.phase != LearnUiState.Phase.Error) {
            SearchField(
                value = state.query,
                onValueChange = component::onQueryChange,
                placeholder = strings.learnSearchPlaceholder,
                modifier = Modifier.padding(horizontal = Spacing.lg),
            )
            SegmentedChips(
                options = LearnFilter.entries,
                selected = state.filter,
                onSelect = component::onFilterChange,
                label = { filter -> filterLabel(filter, strings) },
                modifier = Modifier.padding(
                    start = Spacing.lg,
                    end = Spacing.lg,
                    top = Spacing.md,
                    bottom = Spacing.md,
                ),
            )
        }

        val emptyReason = state.emptyReason
        when {
            state.phase == LearnUiState.Phase.Loading -> LoadingState()

            state.phase == LearnUiState.Phase.Error -> ErrorState(
                title = strings.errorTitle,
                body = strings.errorContentBody,
                retryLabel = strings.retry,
                onRetry = component::retry,
            )

            emptyReason != null -> EmptyFor(reason = emptyReason, strings = strings)

            else -> {
                val listState = rememberLazyListState()
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = Spacing.lg,
                        end = Spacing.lg,
                        bottom = Spacing.xxl,
                    ),
                    verticalArrangement = Arrangement.spacedBy(Spacing.md),
                ) {
                    items(state.domains, key = { it.id }) { domain ->
                        DomainCard(domain = domain, strings = strings, onOpenTopic = component::onOpenTopic)
                    }
                }
            }
        }
    }
}

@Composable
private fun DomainCard(
    domain: DomainSummary,
    strings: UiStrings,
    onOpenTopic: (String) -> Unit,
) {
    val meta = buildString {
        append(domain.topicCount).append(' ').append(strings.topicUnit)
        append(" · ")
        append(domain.cardCount).append(' ').append(strings.cardUnit)
        if (domain.dueCount > 0) {
            append(" · ")
            append(domain.dueCount).append(' ').append(strings.dueUnit)
        }
    }
    DomainTile(
        title = domain.title,
        blurb = domain.blurb,
        stars = domain.stars,
        starCaption = strings.starCaption,
        meta = meta,
        progressPercent = domain.progressPercent,
        progressLabel = domain.progressPercent?.let { "$it%" } ?: strings.progressNotStarted,
        topics = domain.topics.map { topic ->
            DomainTileTopic(
                id = topic.id,
                title = topic.title,
                stars = topic.stars,
                meta = "${topic.cardCount} ${strings.cardUnit} · ${topic.estMinutes} ${strings.minuteUnit}",
            )
        },
        onOpenTopic = onOpenTopic,
    )
}

@Composable
private fun EmptyFor(
    reason: LearnEmpty,
    strings: UiStrings,
) {
    val title = when (reason) {
        LearnEmpty.NoContent -> strings.noContentTitle
        LearnEmpty.NoMatch -> strings.noMatchTitle
        LearnEmpty.NoPractice -> strings.noWeakTitle
        LearnEmpty.NothingDue -> strings.noDueTitle
    }
    val body = when (reason) {
        LearnEmpty.NoContent -> strings.noContentBody
        LearnEmpty.NoMatch -> strings.noMatchBody
        LearnEmpty.NoPractice -> strings.noWeakBody
        LearnEmpty.NothingDue -> strings.noDueBody
    }
    EmptyState(title = title, body = body)
}

private fun filterLabel(filter: LearnFilter, strings: UiStrings): String = when (filter) {
    LearnFilter.All -> strings.filterAll
    LearnFilter.PaperA -> strings.filterPaperA
    LearnFilter.PaperB -> strings.filterPaperB
    LearnFilter.Weakest -> strings.filterWeakest
    LearnFilter.Due -> strings.filterDue
}
