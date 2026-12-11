/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 */
package com.thawdezin.itpec.core.storage

import android.content.Context
import android.content.SharedPreferences

private const val FILE_NAME = "dditpec_prefs"

private var applicationContext: Context? = null

/**
 * Installs the application context. Called once from `MainActivity` before `setContent`.
 * Kept out of the composable layer so no Compose code touches a Context.
 */
fun installAndroidContext(context: Context) {
    applicationContext = context.applicationContext
}

actual fun createPreferences(): Preferences {
    val context = requireNotNull(applicationContext) {
        "installAndroidContext() must be called before createPreferences()"
    }
    return AndroidPreferences(context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE))
}

private class AndroidPreferences(private val prefs: SharedPreferences) : Preferences {
    override fun getString(key: String): String? = prefs.getString(key, null)

    override fun putString(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    override fun remove(key: String) {
        prefs.edit().remove(key).apply()
    }
}
