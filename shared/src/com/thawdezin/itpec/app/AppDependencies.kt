/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * Manual dependency container (ROADMAP §7). Created once at the root, passed down by constructor.
 * No DI framework in v1; no composable may construct a dependency.
 */
package com.thawdezin.itpec.app

import com.thawdezin.itpec.core.content.ContentSource
import com.thawdezin.itpec.core.storage.Preferences
import com.thawdezin.itpec.core.storage.createPreferences

class AppDependencies(
    val preferences: Preferences,
    val settings: AppSettings,
    val content: ContentSource,
) {
    companion object {
        fun create(): AppDependencies {
            val preferences = createPreferences()
            return AppDependencies(
                preferences = preferences,
                settings = AppSettings(preferences),
                content = ContentSource(),
            )
        }
    }
}
