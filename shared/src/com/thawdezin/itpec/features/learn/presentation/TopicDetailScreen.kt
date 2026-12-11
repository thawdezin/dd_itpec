/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * W2-03 — TopicDetail screen. Title, stars with the frequency caption, the exam note, the card
 * list, and one primary action: drill this topic.
 *
 * The tracer section is present in the state but not rendered yet: tracer ids have no index in the
 * content contract, and `Tracer entry points` is W2-10. Rendering an empty section would be worse
 * than omitting it, so the count gates it.
 */
package com.thawdezin.itpec.features.learn.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import com.thawdezin.itpec.core.i18n.UiStrings
import com.thawdezin.itpec.core.ui.components.ErrorState
import com.thawdezin.itpec.core.ui.UiError
import com.thawdezin.itpec.core.ui.components.LoadingState
import com.thawdezin.itpec.core.ui.components.SectionHeader
import com.thawdezin.itpec.core.ui.components.StarBadge
import com.thawdezin.itpec.ui.theme.Radius
import com.thawdezin.itpec.ui.theme.Spacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopicDetailScreen(
    component: TopicDetailComponent,
    strings: UiStrings,
    modifier: Modifier = Modifier,
) {
    val state by component.state.subscribeAsState()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = state.domainTitle.ifBlank { strings.contentLabel },
                        style = MaterialTheme.typography.titleLarge,
                    )
                },
                navigationIcon = {
                    TextButton(onClick = component::onBack) {
                        Text(text = strings.back, style = MaterialTheme.typography.labelLarge)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                ),
            )
        },
        bottomBar = {
            if (state.phase == TopicDetailUiState.Phase.Ready && state.cards.isNotEmpty()) {
                Surface(color = MaterialTheme.colorScheme.surface) {
                    Button(
                        onClick = component::onDrill,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(Spacing.lg),
                    ) {
                        Text(text = strings.drillTopic, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        },
    ) { padding ->
        when {
            state.phase == TopicDetailUiState.Phase.Loading ->
                LoadingState(modifier = Modifier.padding(padding))

            state.phase == TopicDetailUiState.Phase.Error -> ErrorState(
                title = if (state.error == UiError.ContentMissing) {
                    strings.topicMissingTitle
                } else {
                    strings.errorTitle
                },
                body = if (state.error == UiError.ContentMissing) {
                    strings.topicMissingBody
                } else {
                    strings.errorContentBody
                },
                retryLabel = strings.retry,
                onRetry = component::retry,
                modifier = Modifier.padding(padding),
            )

            else -> LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(
                    start = Spacing.lg,
                    end = Spacing.lg,
                    top = Spacing.md,
                    bottom = Spacing.xxl,
                ),
                verticalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        Text(
                            text = state.title,
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            StarBadge(stars = state.stars)
                            Text(
                                text = "${state.cards.size} ${strings.cardUnit} · " +
                                    "${state.estMinutes} ${strings.minuteUnit}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            text = strings.starCaption,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                val examNote = state.examNote
                if (examNote != null) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                            SectionHeader(title = strings.examNoteTitle)
                            Text(
                                text = examNote,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                item { SectionHeader(title = strings.cardsTitle) }

                itemsIndexed(state.cards, key = { _, card -> card.id }) { index, card ->
                    CardRow(
                        index = index + 1,
                        title = card.title,
                        rule = card.rule,
                        onClick = { component.onOpenCard(card.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun CardRow(
    index: Int,
    title: String,
    rule: String,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radius.card))
            .background(MaterialTheme.colorScheme.surface)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        Text(
            text = "$index. $title",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Start,
        )
        Text(
            text = rule,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
