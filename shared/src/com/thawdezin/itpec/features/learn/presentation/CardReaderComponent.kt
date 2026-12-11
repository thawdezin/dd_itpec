/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * W2-04 — CardReader. One card at a time, full attention, no chrome beyond the page indicator.
 *
 * Persistence: `Got it` / `Review later` currently record in memory for the session only. Writing
 * them to disk is W1-02 (`StudyStore`) / W2-06 (`Card progress + due filter`), which owns the
 * schema for per-card state. Inventing a second store here would give that task two sources of
 * truth to reconcile, so the marks are deliberately session-scoped and the seam is this component.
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

/** A rule card with every learner-visible field already resolved to the display language. */
data class CardView(
    val id: String,
    val title: String,
    val rule: String,
    val body: String,
    val trap: String,
    val example: String,
)

data class CardReaderUiState(
    val phase: Phase = Phase.Loading,
    val error: UiError? = null,
    val cards: List<CardView> = emptyList(),
    val index: Int = 0,
) {
    enum class Phase { Loading, Ready, Error }

    val current: CardView? get() = cards.getOrNull(index)
    val isLast: Boolean get() = index >= cards.lastIndex
}

interface CardReaderComponent {
    val state: StateFlow<CardReaderUiState>

    fun retry()

    fun onClose()

    /** The pager is the source of truth for which card is visible; it reports back here. */
    fun onPageChange(index: Int)

    fun markKnown()

    fun markReview()
}

class DefaultCardReaderComponent(
    componentContext: ComponentContext,
    private val repository: LearnRepository,
    private val topicId: String,
    private val startCardId: String?,
    private val locale: () -> String,
    private val onClose: () -> Unit,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate),
) : CardReaderComponent {

    private val _state = MutableStateFlow(CardReaderUiState())
    override val state: StateFlow<CardReaderUiState> = _state.asStateFlow()

    private val markedKnown = mutableSetOf<String>()
    private val markedReview = mutableSetOf<String>()

    init {
        componentContext.lifecycle.doOnDestroy { scope.cancel() }
        load()
    }

    override fun retry() = load()

    override fun onClose() = onClose.invoke()

    override fun onPageChange(index: Int) {
        val cards = _state.value.cards
        if (index in cards.indices) {
            _state.value = _state.value.copy(index = index)
        }
    }

    override fun markKnown() = mark(markedKnown)

    override fun markReview() = mark(markedReview)

    private fun mark(into: MutableSet<String>) {
        val current = _state.value.current ?: return
        into += current.id
        advance()
    }

    /**
     * Moves to the next card, or closes at the end. A card that was marked is never re-marked on a
     * later page turn, so the sets stay a record of intent rather than of navigation.
     */
    private fun advance() {
        val current = _state.value
        if (current.isLast) {
            onClose.invoke()
        } else {
            _state.value = current.copy(index = current.index + 1)
        }
    }

    private fun load() {
        _state.value = _state.value.copy(phase = CardReaderUiState.Phase.Loading, error = null)
        scope.launch {
            repository.topic(topicId)
                .onSuccess { detail ->
                    val language = locale()
                    val cards = detail.cards.map { card ->
                        CardView(
                            id = card.id,
                            title = card.title.resolve(language),
                            rule = card.rule.resolve(language),
                            body = card.body.resolve(language),
                            trap = card.trap.resolve(language),
                            example = card.example.resolve(language),
                        )
                    }
                    val start = startCardId?.let { id -> cards.indexOfFirst { it.id == id } } ?: -1
                    _state.value = CardReaderUiState(
                        phase = CardReaderUiState.Phase.Ready,
                        cards = cards,
                        index = if (start >= 0) start else 0,
                    )
                }
                .onFailure { failure ->
                    _state.value = _state.value.copy(
                        phase = CardReaderUiState.Phase.Error,
                        error = failure.toUiError(),
                    )
                }
        }
    }
}
