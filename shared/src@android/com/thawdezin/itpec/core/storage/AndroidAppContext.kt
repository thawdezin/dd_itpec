/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * One holder for the application context on Android.
 *
 * It exists so that only one place can be wrong about installation order: `MainActivity` calls
 * `installAndroidContext(...)` before `setContent`, and every `create*()` factory reads it here.
 * Compose code never sees a `Context`.
 */
package com.thawdezin.itpec.core.storage

import android.content.Context

internal object AndroidAppContext {
    private var installed: Context? = null

    fun install(context: Context) {
        installed = context.applicationContext
    }

    fun require(): Context = requireNotNull(installed) {
        "installAndroidContext() must be called before createPreferences()/createKeyValueStore()"
    }
}
