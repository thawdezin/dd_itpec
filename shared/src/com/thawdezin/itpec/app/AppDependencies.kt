/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * Manual dependency container (ROADMAP §7). Created once at the root, passed down by constructor.
 * No DI framework in v1; no composable may construct a dependency.
 *
 * Repositories live here, not in the components, so their caches are process-wide: the manifest is
 * parsed once no matter how many screens ask for it (W2-01).
 */
package com.thawdezin.itpec.app

import com.thawdezin.itpec.core.content.ContentSource
import com.thawdezin.itpec.core.storage.Preferences
import com.thawdezin.itpec.core.storage.createPreferences
import com.thawdezin.itpec.features.learn.data.LearnRepository

class AppDependencies(
    val preferences: Preferences,
    val settings: AppSettings,
    val content: ContentSource,
    val learn: LearnRepository,
) {
    companion object {
        fun create(): AppDependencies {
            val preferences = createPreferences()
            val content = ContentSource()
            return AppDependencies(
                preferences = preferences,
                settings = AppSettings(preferences),
                content = content,
                learn = LearnRepository(content),
            )
        }
    }
}
