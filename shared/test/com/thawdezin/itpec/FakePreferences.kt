/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 */
package com.thawdezin.itpec

import com.thawdezin.itpec.core.storage.Preferences

/** In-memory [Preferences] so shared code can be tested without a platform context. */
class FakePreferences(seed: Map<String, String> = emptyMap()) : Preferences {
    private val values = seed.toMutableMap()

    override fun getString(key: String): String? = values[key]

    override fun putString(key: String, value: String) {
        values[key] = value
    }

    override fun remove(key: String) {
        values.remove(key)
    }
}
