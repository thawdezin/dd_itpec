/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * W2-03 — TopicDetail. One topic's cards, plus the two ways out of reading: open a card, or drill
 * the topic. Tracers are declared in the contract but are owned by W2-10 (`Tracer entry points`),
 * so the state carries a count and the screen renders the section only when it is non-zero.
 */
package com.thawdezin.itpec.features.learn.presentation

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.essenty.lifecycle.doOnDestroy
import com.thawdezin.itpec.core.ui.UiError
import com.thawdezin.itpec.core.ui.toUiError
import com.thawdezin.itpec.features.learn.data.LearnRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CardPreview(
    val id: String,
    val title: String,
    val rule: String,
)

data class TopicDetailUiState(
    val phase: Phase = Phase.Loading,
    val error: UiError? = null,
    val topicId: String = "",
    val title: String = "",
    val domainTitle: String = "",
    val stars: Int = 0,
    val estMinutes: Int = 0,
    val examNote: String? = null,
    val cards: List<CardPreview> = emptyList(),
    val tracerCount: Int = 0,
) {
    enum class Phase { Loading, Ready, Error }
}

interface TopicDetailComponent {
    val state: StateFlow<TopicDetailUiState>

    fun retry()

    fun onBack()

    fun onOpenCard(cardId: String)

    fun onDrill()
}

class DefaultTopicDetailComponent(
    componentContext: ComponentContext,
    private val repository: LearnRepository,
    private val topicId: String,
    private val locale: () -> String,
    private val onBack: () -> Unit,
    private val onOpenCard: (cardId: String) -> Unit,
    private val onDrill: (domainId: String, topicId: String) -> Unit,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate),
) : TopicDetailComponent {

    private val _state = MutableStateFlow(TopicDetailUiState(topicId = topicId))
    override val state: StateFlow<TopicDetailUiState> = _state.asStateFlow()

    init {
        componentContext.lifecycle.doOnDestroy { scope.cancel() }
        load()
    }

    override fun retry() = load()

    override fun onBack() = onBack.invoke()

    override fun onOpenCard(cardId: String) = onOpenCard.invoke(cardId)

    override fun onDrill() {
        val current = _state.value
        if (current.phase == TopicDetailUiState.Phase.Ready) {
            onDrill.invoke(current.topicId.substringBefore('.'), current.topicId)
        }
    }

    private fun load() {
        _state.value = _state.value.copy(phase = TopicDetailUiState.Phase.Loading, error = null)
        scope.launch {
            repository.topic(topicId)
                .onSuccess { detail ->
                    val language = locale()
                    _state.value = TopicDetailUiState(
                        phase = TopicDetailUiState.Phase.Ready,
                        topicId = detail.topic.id,
                        title = detail.topic.title.resolve(language),
                        domainTitle = detail.domainTitle,
                        stars = detail.topic.stars,
                        estMinutes = detail.topic.estMinutes,
                        examNote = detail.topic.examNote?.resolve(language)?.takeIf { it.isNotBlank() },
                        cards = detail.cards.map { card ->
                            CardPreview(
                                id = card.id,
                                title = card.title.resolve(language),
                                rule = card.rule.resolve(language),
                            )
                        },
                    )
                }
                .onFailure { failure ->
                    _state.value = _state.value.copy(
                        phase = TopicDetailUiState.Phase.Error,
                        error = failure.toUiError(),
                    )
                }
        }
    }
}
