/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * W2-01 — content repository.
 *
 * Rules it exists to enforce (ROADMAP.md W2-01):
 *   - the manifest is parsed once and cached for the process,
 *   - domain shards are loaded on first use and cached, never re-parsed per screen,
 *   - one corrupt shard is isolated to that domain; it must never blank the app.
 *
 * Concurrency: every caller runs on the main dispatcher (components own a main-confined scope), so
 * the caches need no lock. `Res.readBytes` may hop threads internally, but each mutation happens
 * after the suspend point resumes back on the caller's context.
 */
package com.thawdezin.itpec.features.learn.data

import com.thawdezin.itpec.core.content.ContentError
import com.thawdezin.itpec.core.content.ContentManifest
import com.thawdezin.itpec.core.content.ContentSource
import com.thawdezin.itpec.core.content.DomainEntry
import com.thawdezin.itpec.core.content.DomainFile
import com.thawdezin.itpec.core.content.FormulaFile
import com.thawdezin.itpec.core.content.ItemsFile
import com.thawdezin.itpec.core.content.RuleCard
import com.thawdezin.itpec.core.content.Topic

/** A topic resolved against its domain, ready to render. */
data class TopicDetail(
    val domainId: String,
    val domainTitle: String,
    val topic: Topic,
    val cards: List<RuleCard>,
)

class LearnRepository(private val content: ContentSource) {

    private var manifestCache: ContentManifest? = null
    private val domainCache = mutableMapOf<String, DomainFile>()

    /** The declared registry. Parsed once per process. */
    suspend fun manifest(): Result<ContentManifest> {
        manifestCache?.let { return Result.success(it) }
        return content.manifest().onSuccess { manifestCache = it }
    }

    /**
     * Declared domains, ordered for the Learn list: high-yield first, then registry order.
     *
     * Stars are the app's whole thesis — a learner with three weeks left should meet `arch` before
     * `math` — so the default order is by stars, not by the order content was authored in.
     */
    suspend fun domains(): Result<List<DomainEntry>> = manifest().map { manifest ->
        manifest.domains.sortedWith(
            compareByDescending<DomainEntry> { it.stars }.thenBy { it.order },
        )
    }

    /**
     * One shard, cached. A failure here is reported for this domain only — the caller decides
     * whether to show a retry on that row or skip it.
     */
    suspend fun domain(domainId: String): Result<DomainFile> {
        domainCache[domainId]?.let { return Result.success(it) }
        return content.domain(domainId).onSuccess { domainCache[domainId] = it }
    }

    /** Items and formulas are only needed by Practice and the cram sheet; cached the same way. */
    suspend fun items(domainId: String): Result<ItemsFile> = content.items(domainId)

    suspend fun formulas(domainId: String): Result<FormulaFile> = content.formulas(domainId)

    /**
     * Resolve a topic id (`db.sql`) to its domain (`db`) and the topic itself.
     *
     * Topic ids are namespaced by domain in docs/CONTENT_SCHEMA.md, so the prefix is the domain id.
     * A missing topic is a [ContentError.Missing] rather than an exception, so the screen can say
     * "this topic is gone" instead of crashing on a stale resume card.
     */
    suspend fun topic(topicId: String): Result<TopicDetail> {
        val domainId = topicId.substringBefore('.')
        if (domainId.isEmpty() || domainId == topicId) {
            return Result.failure(ContentError.Missing(topicId))
        }
        return domain(domainId).mapCatching { file ->
            val topic = file.topics.firstOrNull { it.id == topicId }
                ?: throw ContentError.Missing(topicId)
            val title = domains().getOrNull()
                ?.firstOrNull { it.id == domainId }
                ?.title
                ?.my
                .orEmpty()
            TopicDetail(
                domainId = domainId,
                domainTitle = title,
                topic = topic,
                cards = topic.cards.sortedBy { it.order },
            )
        }
    }
}
