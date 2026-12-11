/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * Learn tab models and the two pure functions that drive it. Keeping filtering out of the component
 * is what makes it testable without Compose, a dispatcher, or a content file.
 *
 * Shape note: the Learn tab is the *map*, not a domain browser. Each domain is a card, and the
 * topics inside it are rows that lead straight to `TopicDetail`. There is no separate domain route
 * in UI_CONTRACT.md §4, so the card never navigates — only its topic rows do.
 */
package com.thawdezin.itpec.features.learn.domain

import com.thawdezin.itpec.core.content.DomainEntry

enum class LearnFilter { All, PaperA, PaperB, Weakest, Due }

/** One topic row inside a domain card. */
data class TopicSummary(
    val id: String,
    val title: String,
    val stars: Int,
    val estMinutes: Int,
    val cardCount: Int,
)

data class DomainSummary(
    val id: String,
    val paper: String,
    val title: String,
    val blurb: String,
    val stars: Int,
    val topicCount: Int,
    val cardCount: Int,
    val itemCount: Int,
    /** `null` until study state exists (W2-06). Never render `null` as 0%. */
    val progressPercent: Int?,
    val dueCount: Int,
    val topics: List<TopicSummary>,
)

/** Why the list is empty. Each case has its own copy — "no match" and "no data" are different. */
enum class LearnEmpty { NoContent, NoMatch, NoPractice, NothingDue }

/**
 * Manifest entry → renderable card.
 *
 * [locale] is the UI language. Content resolves through [com.thawdezin.itpec.core.content.LocalizedText.resolve]
 * so a future English edition works without touching this file; in v1 `en` is empty everywhere, so
 * this is always the Burmese text (CONTENT_SCHEMA.md §3.1).
 */
fun DomainEntry.toSummary(
    locale: String,
    topics: List<TopicSummary> = emptyList(),
): DomainSummary = DomainSummary(
    id = id,
    paper = paper,
    title = title.resolve(locale),
    blurb = blurb.resolve(locale),
    stars = stars,
    topicCount = topicCount,
    cardCount = cardCount,
    itemCount = itemCount,
    progressPercent = null,
    dueCount = 0,
    topics = topics,
)

/**
 * Applies the chip and the query in that order, then keeps only the topics that match.
 *
 * Ordering is the repository's: stars first. `Weakest` and `Due` re-sort because those two filters
 * exist precisely to answer "what should I do next", not "what exists".
 */
fun filterDomains(
    domains: List<DomainSummary>,
    query: String,
    filter: LearnFilter,
): List<DomainSummary> {
    val needle = query.trim().lowercase()

    val byChip = when (filter) {
        LearnFilter.All -> domains
        LearnFilter.PaperA -> domains.filter { it.paper == "A" }
        LearnFilter.PaperB -> domains.filter { it.paper == "B" }
        // Only domains with data can be ranked; an unstarted domain is not "weakest".
        LearnFilter.Weakest -> domains
            .filter { it.progressPercent != null && it.progressPercent < 100 }
            .sortedBy { it.progressPercent }
        LearnFilter.Due -> domains
            .filter { it.dueCount > 0 }
            .sortedByDescending { it.dueCount }
    }

    if (needle.isEmpty()) return byChip

    return byChip.mapNotNull { domain ->
        val domainHit = domain.title.lowercase().contains(needle) ||
            domain.blurb.lowercase().contains(needle)
        val matchingTopics = domain.topics.filter { it.title.lowercase().contains(needle) }
        when {
            // A domain-level hit keeps the whole card: the learner searched for the subject.
            domainHit -> domain
            matchingTopics.isNotEmpty() -> domain.copy(topics = matchingTopics)
            else -> null
        }
    }
}

/**
 * `null` when something is visible. Otherwise the reason, in priority order: no content at all,
 * then the two filters that depend on practice data, then a plain no-match.
 */
fun emptyReason(
    all: List<DomainSummary>,
    visible: List<DomainSummary>,
    query: String,
    filter: LearnFilter,
): LearnEmpty? {
    if (visible.isNotEmpty()) return null
    if (all.isEmpty()) return LearnEmpty.NoContent
    if (query.isNotBlank()) return LearnEmpty.NoMatch
    return when (filter) {
        LearnFilter.Weakest -> LearnEmpty.NoPractice
        LearnFilter.Due -> LearnEmpty.NothingDue
        else -> LearnEmpty.NoMatch
    }
}
