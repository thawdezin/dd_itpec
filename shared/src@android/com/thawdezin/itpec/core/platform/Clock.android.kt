/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * Android clock. Uses the JVM calendar in the device timezone; no network, no locale formatting.
 */
package com.thawdezin.itpec.core.platform

import java.util.Calendar

actual fun createClock(): Clock = AndroidClock()

private class AndroidClock : Clock {
    override fun nowMillis(): Long = System.currentTimeMillis()

    override fun localDay(): Int {
        val calendar = Calendar.getInstance()
        return calendar.get(Calendar.YEAR) * 10_000 +
            (calendar.get(Calendar.MONTH) + 1) * 100 +
            calendar.get(Calendar.DAY_OF_MONTH)
    }
}
