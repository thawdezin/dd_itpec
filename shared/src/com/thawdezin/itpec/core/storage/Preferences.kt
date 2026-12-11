/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 */
package com.thawdezin.itpec.core.storage

/**
 * Small key-value store for user preferences (language, theme, study settings).
 *
 * Study progress does not live here — it goes through the atomic JSON store (PROJECT.md D-04).
 * Values are never logged; see tools/scan_sensitive_output.sh.
 */
interface Preferences {
    fun getString(key: String): String?
    fun putString(key: String, value: String)
    fun remove(key: String)
}

/** Platform factory. Android must call `installAndroidContext(...)` before this runs. */
expect fun createPreferences(): Preferences

object PreferenceKeys {
    const val LANGUAGE = "app.language"
    const val THEME = "app.theme"
    const val ONBOARDED = "app.onboarded"
}
