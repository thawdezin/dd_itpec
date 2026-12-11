/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * Content models mirror docs/CONTENT_SCHEMA.md (contractVersion 2).
 * Every learner-visible string is Burmese-first: `my` is required, `en` is optional and
 * must stay absent in v1. See PROJECT.md decision D-07.
 */
package com.thawdezin.itpec.core.content

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** A learner-visible text. `my` is authoritative; `en` is reserved for a future edition. */
@Serializable
data class LocalizedText(
    val my: String = "",
    val en: String? = null,
) {
    /**
     * Resolve for display. Content is Burmese-only in v1, so this returns [my] unless an
     * English edition is ever authored. Never fall back to English for a missing `my`.
     */
    fun resolve(locale: String): String = if (locale == "en" && !en.isNullOrBlank()) en else my
}

@Serializable
data class ContentManifest(
    val schemaVersion: Int = 1,
    val contractVersion: Int = 2,
    val contentVersion: String = "",
    val contentLanguage: String = "my",
    val domains: List<DomainEntry> = emptyList(),
    val mocks: List<MockEntry> = emptyList(),
)

@Serializable
data class DomainEntry(
    val id: String = "",
    val paper: String = "A",
    val order: Int = 0,
    val title: LocalizedText = LocalizedText(),
    val blurb: LocalizedText = LocalizedText(),
    val stars: Int = 0,
    val topicCount: Int = 0,
    val cardCount: Int = 0,
    val itemCount: Int = 0,
    val tracerCount: Int = 0,
)

@Serializable
data class MockEntry(
    val id: String = "",
    val paper: String = "A",
    val durationMinutes: Int = 0,
    val itemCount: Int = 0,
)

@Serializable
data class DomainFile(
    val schemaVersion: Int = 1,
    val domainId: String = "",
    val paper: String = "A",
    val topics: List<Topic> = emptyList(),
)

@Serializable
data class Topic(
    val id: String = "",
    val order: Int = 0,
    val title: LocalizedText = LocalizedText(),
    val stars: Int = 0,
    val estMinutes: Int = 0,
    val examNote: LocalizedText? = null,
    val cards: List<RuleCard> = emptyList(),
)

@Serializable
data class RuleCard(
    val id: String = "",
    val order: Int = 0,
    val title: LocalizedText = LocalizedText(),
    val rule: LocalizedText = LocalizedText(),
    val body: LocalizedText = LocalizedText(),
    val trap: LocalizedText = LocalizedText(),
    val example: LocalizedText = LocalizedText(),
    val tags: List<String> = emptyList(),
)

@Serializable
data class ItemsFile(
    val schemaVersion: Int = 1,
    val domainId: String = "",
    val items: List<Item> = emptyList(),
)

@Serializable
data class Item(
    val id: String = "",
    val topicId: String = "",
    val paper: String = "A",
    val difficulty: Int = 1,
    val targetSeconds: Int = 60,
    val stem: LocalizedText = LocalizedText(),
    val choices: List<Choice> = emptyList(),
    val answerId: String = "",
    val explain: LocalizedText = LocalizedText(),
    val trapTag: String = "",
    val errorTag: String = "K",
)

@Serializable
data class Choice(
    val id: String = "",
    val text: LocalizedText = LocalizedText(),
)

@Serializable
data class TracerFile(
    val schemaVersion: Int = 1,
    val id: String = "",
    val domainId: String = "",
    val topicId: String = "",
    val paper: String = "B",
    val difficulty: Int = 1,
    val targetSeconds: Int = 120,
    val title: LocalizedText = LocalizedText(),
    val code: List<CodeLine> = emptyList(),
    val inputs: List<TraceInput> = emptyList(),
    val steps: List<TraceStep> = emptyList(),
    val finalOutput: String = "",
    val question: TraceQuestion? = null,
)

@Serializable
data class CodeLine(
    val line: Int = 0,
    val indent: Int = 0,
    val text: String = "",
)

@Serializable
data class TraceInput(
    val name: String = "",
    val value: String = "",
)

@Serializable
data class TraceStep(
    val step: Int = 0,
    val line: Int = 0,
    val vars: List<VarRow> = emptyList(),
    val arrays: List<ArrayRow> = emptyList(),
    val changed: List<String> = emptyList(),
    val note: LocalizedText? = null,
)

@Serializable
data class VarRow(
    val name: String = "",
    val value: String = "",
)

@Serializable
data class ArrayRow(
    val name: String = "",
    val cells: List<String> = emptyList(),
    val changedIndex: Int = -1,
)

@Serializable
data class TraceQuestion(
    val stem: LocalizedText = LocalizedText(),
    val choices: List<Choice> = emptyList(),
    val answerId: String = "",
    val explain: LocalizedText = LocalizedText(),
)

@Serializable
data class FormulaFile(
    val schemaVersion: Int = 1,
    val domainId: String = "",
    val groups: List<FormulaGroup> = emptyList(),
)

@Serializable
data class FormulaGroup(
    val id: String = "",
    val order: Int = 0,
    val title: LocalizedText = LocalizedText(),
    val entries: List<FormulaEntry> = emptyList(),
)

@Serializable
data class FormulaEntry(
    val id: String = "",
    val expr: String = "",
    val note: LocalizedText? = null,
    val tags: List<String> = emptyList(),
)

@Serializable
data class MockFile(
    val schemaVersion: Int = 1,
    val id: String = "",
    val paper: String = "A",
    val durationMinutes: Int = 90,
    val title: LocalizedText = LocalizedText(),
    val blueprint: Map<String, Int> = emptyMap(),
    @SerialName("itemIds") val itemIds: List<String> = emptyList(),
)
