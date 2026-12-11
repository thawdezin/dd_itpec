/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * W2-02 — the Learn tab component. It is the ViewModel: it owns state, lifecycle and the content
 * load, and the screen is a pure function of [LearnUiState]. Navigation leaves through callbacks,
 * never from inside here (AGENTS.md §4.4).
 *
 * Two-phase load, and why:
 *   1. manifest only  → the list paints from the registry alone, so the first frame does not wait
 *                       on 192 cards,
 *   2. shards in the background → each domain's topic rows and full-text search arrive a moment
 *                       later. A shard that fails is simply missing its topics; it never blanks
 *                       the screen (ROADMAP.md W2-01).
 */
package com.thawdezin.itpec.features.learn.presentation

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.essenty.lifecycle.doOnDestroy
import com.thawdezin.itpec.core.content.Topic
import com.thawdezin.itpec.core.ui.UiError
import com.thawdezin.itpec.core.ui.toUiError
import com.thawdezin.itpec.features.learn.data.LearnRepository
import com.thawdezin.itpec.features.learn.domain.DomainSummary
import com.thawdezin.itpec.features.learn.domain.LearnEmpty
import com.thawdezin.itpec.features.learn.domain.LearnFilter
import com.thawdezin.itpec.features.learn.domain.TopicSummary
import com.thawdezin.itpec.features.learn.domain.emptyReason
import com.thawdezin.itpec.features.learn.domain.filterDomains
import com.thawdezin.itpec.features.learn.domain.toSummary
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LearnUiState(
    val phase: Phase = Phase.Loading,
    val query: String = "",
    val filter: LearnFilter = LearnFilter.All,
    val domains: List<DomainSummary> = emptyList(),
    val totalCount: Int = 0,
    val emptyReason: LearnEmpty? = null,
    val error: UiError? = null,
) {
    enum class Phase { Loading, Ready, Error }
}

interface LearnComponent {
    val state: StateFlow<LearnUiState>

    fun retry()

    fun onQueryChange(query: String)

    fun onFilterChange(filter: LearnFilter)

    fun onOpenTopic(topicId: String)
}

class DefaultLearnComponent(
    componentContext: ComponentContext,
    private val repository: LearnRepository,
    /** UI language only — content stays Burmese (§8.2). */
    private val locale: () -> String,
    private val onOpenTopic: (String) -> Unit,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate),
) : LearnComponent {

    private val _state = MutableStateFlow(LearnUiState())
    override val state: StateFlow<LearnUiState> = _state.asStateFlow()

    /** Everything the manifest declared, in registry order. Filtering is applied on top of this. */
    private var all: List<DomainSummary> = emptyList()

    init {
        componentContext.lifecycle.doOnDestroy { scope.cancel() }
        load()
    }

    override fun retry() = load()

    override fun onQueryChange(query: String) {
        _state.value = _state.value.copy(query = query)
        publish()
    }

    override fun onFilterChange(filter: LearnFilter) {
        _state.value = _state.value.copy(filter = filter)
        publish()
    }

    override fun onOpenTopic(topicId: String) = onOpenTopic.invoke(topicId)

    private fun load() {
        _state.value = _state.value.copy(phase = LearnUiState.Phase.Loading, error = null)
        scope.launch {
            repository.domains()
                .onSuccess { entries ->
                    all = entries.map { it.toSummary(locale()) }
                    _state.value = _state.value.copy(phase = LearnUiState.Phase.Ready)
                    publish()
                    enrich()
                }
                .onFailure { failure ->
                    all = emptyList()
                    _state.value = _state.value.copy(
                        phase = LearnUiState.Phase.Error,
                        error = failure.toUiError(),
                        domains = emptyList(),
                        emptyReason = null,
                    )
                }
        }
    }

    /**
     * Second phase. Runs after the list is already on screen, so a slow or broken shard costs
     * topic rows and search coverage — never the frame the learner is looking at.
     */
    private fun enrich() {
        scope.launch {
            val entries = repository.domains().getOrNull() ?: return@launch
            val language = locale()
            all = entries.map { entry ->
                val topics = repository.domain(entry.id).getOrNull()
                    ?.topics
                    ?.sortedBy(Topic::order)
                    ?.map { topic ->
                        TopicSummary(
                            id = topic.id,
                            title = topic.title.resolve(language),
                            stars = topic.stars,
                            estMinutes = topic.estMinutes,
                            cardCount = topic.cards.size,
                        )
                    }
                    .orEmpty()
                entry.toSummary(language, topics)
            }
            publish()
        }
    }

    /** Recomputes what is visible from the current query and chip. One place, so they cannot drift. */
    private fun publish() {
        val current = _state.value
        val visible = filterDomains(all, current.query, current.filter)
        _state.value = current.copy(
            domains = visible,
            totalCount = all.size,
            emptyReason = emptyReason(all, visible, current.query, current.filter),
        )
    }
}
