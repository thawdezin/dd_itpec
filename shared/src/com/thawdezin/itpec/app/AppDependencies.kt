/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * Manual dependency container (ROADMAP §7). Created once at the root, passed down by constructor.
 * No DI framework in v1; no composable may construct a dependency.
 *
 * Repositories live here, not in the components, so their caches are process-wide: the manifest is
 * parsed once no matter how many screens ask for it (W2-01).
 *
 * [newScope] exists for testability, not ceremony. A component that writes
 * `CoroutineScope(Dispatchers.Main)` into its own constructor cannot be instantiated on a JVM test
 * run — `Dispatchers.Main` throws `MissingMainCoroutineDispatcher` there — so every navigation test
 * would crash the moment a tab with a real component is selected. Injecting the scope keeps the
 * production wiring identical while letting a test supply an unconfined one.
 */
package com.thawdezin.itpec.app

import com.thawdezin.itpec.core.content.ContentSource
import com.thawdezin.itpec.core.storage.Preferences
import com.thawdezin.itpec.core.storage.createPreferences
import com.thawdezin.itpec.core.storage.createKeyValueStore
import com.thawdezin.itpec.features.learn.data.LearnRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class AppDependencies(
    val preferences: Preferences,
    val settings: AppSettings,
    val content: ContentSource,
    val learn: LearnRepository,
    /**
     * Creates the scope a component owns for its lifetime. The component cancels it from its
     * Decompose lifecycle; this factory only decides which dispatcher it runs on.
     */
    val newScope: () -> CoroutineScope = {
        CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    },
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
