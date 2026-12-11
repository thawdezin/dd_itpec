/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * Navigation contract: docs/UI_CONTRACT.md §4. Configs are the single source of truth for
 * every destination. Adding a route means adding a config here, never a string route.
 */
package com.thawdezin.itpec.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed interface RootConfig {
    @Serializable
    data object Tabs : RootConfig

    @Serializable
    data class TopicDetail(val topicId: String) : RootConfig

    @Serializable
    data class CardReader(val topicId: String, val startCardId: String? = null) : RootConfig

    @Serializable
    data class TracerPlayer(val tracerId: String) : RootConfig

    @Serializable
    data class Drill(
        val domainId: String? = null,
        val mode: DrillMode = DrillMode.Quick,
        val count: Int = 10,
        /** Set for [DrillMode.Topic]; null for quick, weak and review drills. */
        val topicId: String? = null,
    ) : RootConfig

    @Serializable
    data object Diagnostic : RootConfig

    @Serializable
    data class MockRunner(val mockId: String) : RootConfig

    @Serializable
    data class MockResult(val sessionId: String) : RootConfig

    @Serializable
    data object Vault : RootConfig

    @Serializable
    data object FormulaSheet : RootConfig

    @Serializable
    data object Progress : RootConfig

    @Serializable
    data object MoreApps : RootConfig

    @Serializable
    data object About : RootConfig

    @Serializable
    data object SupportDiagnostics : RootConfig
}

@Serializable
enum class DrillMode { Quick, Topic, Weak, Review }

@Serializable
sealed interface TabConfig {
    @Serializable
    data object Home : TabConfig

    @Serializable
    data object Learn : TabConfig

    @Serializable
    data object Practice : TabConfig

    @Serializable
    data object Settings : TabConfig
}
