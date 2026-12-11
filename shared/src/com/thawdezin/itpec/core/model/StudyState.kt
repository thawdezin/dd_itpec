/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * Study state — the learner's own data, kept separate from bundled content.
 *
 * PROJECT.md D-04: persisted as one atomic JSON document with a `schemaVersion` and forward
 * migration. Everything here is bounded, because a study file that grows without limit is a
 * privacy and performance problem, not a feature.
 */
package com.thawdezin.itpec.core.model

import kotlinx.serialization.Serializable

/** The two exam papers. Both must be passed; readiness tracks them separately. */
@Serializable
enum class Paper { A, B }

/**
 * One card's place in the learner's memory.
 *
 * [box] is the Leitner box (ROADMAP §7: 0 → 10 min → 1 day → 3 days → 7 days → 21 days).
 * [dueAt] is an epoch-millisecond instant, so "due" survives a timezone change.
 */
@Serializable
data class CardProgress(
    val cardId: String = "",
    val known: Boolean = false,
    val reviewLater: Boolean = false,
    val box: Int = 0,
    val lapses: Int = 0,
    val dueAt: Long = 0L,
    val lastSeenAt: Long = 0L,
)

/**
 * One graded answer. The minimum needed to compute readiness, speed and error tags.
 *
 * Deliberately does **not** store the chosen text or the item stem: the item is already in bundled
 * content, and duplicating learner-visible text into a study file would make the file a copy of the
 * content for no benefit.
 */
@Serializable
data class AnswerRecord(
    val itemId: String = "",
    val domainId: String = "",
    val topicId: String = "",
    val correct: Boolean = false,
    val elapsedMillis: Long = 0L,
    val targetSeconds: Int = 60,
    val errorTag: String = "",
    val at: Long = 0L,
)

/**
 * Daily streak, keyed on a local-day index rather than a timestamp so a clock skew inside one day
 * cannot advance it twice (W2-21 owns the advancement rules; Home only displays it).
 */
@Serializable
data class Streak(
    val current: Int = 0,
    val best: Int = 0,
    val lastActiveDay: Int? = null,
)

/** Where to offer "Continue" from. Ids only — navigation maps them to a typed config. */
@Serializable
data class StudyResume(
    val domainId: String = "",
    val topicId: String = "",
    val cardId: String? = null,
    val at: Long = 0L,
)

/**
 * The whole persisted study document.
 *
 * `schemaVersion` is written by every save and checked on every load; see
 * `com.thawdezin.itpec.core.storage.StudyStore` for the migration policy.
 */
@Serializable
data class StudyState(
    val schemaVersion: Int = SCHEMA_VERSION,
    val cards: Map<String, CardProgress> = emptyMap(),
    val answers: List<AnswerRecord> = emptyList(),
    val streak: Streak = Streak(),
    val resume: StudyResume? = null,
    /** True once the learner finished *or explicitly skipped* the first-run diagnostic. */
    val diagnosticSettled: Boolean = false,
) {
    /** Oldest answers are dropped first; readiness only reads the last 200 anyway. */
    fun bounded(): StudyState =
        if (answers.size <= MAX_ANSWERS) this else copy(answers = answers.takeLast(MAX_ANSWERS))

    /** False until the learner has produced any signal we can estimate from. */
    val hasAnyProgress: Boolean
        get() = answers.isNotEmpty() || cards.isNotEmpty()

    companion object {
        const val SCHEMA_VERSION: Int = 1

        /** W1-02 requirement: the answer log is capped, not append-forever. */
        const val MAX_ANSWERS: Int = 2_000
    }
}
