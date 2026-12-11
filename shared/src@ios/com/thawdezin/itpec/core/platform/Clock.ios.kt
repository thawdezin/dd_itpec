/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * iOS clock. `NSCalendar` in the device timezone, matching the Android implementation's contract.
 */
package com.thawdezin.itpec.core.platform

import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarUnitDay
import platform.Foundation.NSCalendarUnitMonth
import platform.Foundation.NSCalendarUnitYear
import platform.Foundation.NSDate
import platform.Foundation.timeIntervalSince1970

actual fun createClock(): Clock = IosClock()

private class IosClock : Clock {
    override fun nowMillis(): Long = (NSDate().timeIntervalSince1970 * 1000.0).toLong()

    override fun localDay(): Int {
        val components = NSCalendar.currentCalendar.components(
            NSCalendarUnitYear or NSCalendarUnitMonth or NSCalendarUnitDay,
            fromDate = NSDate(),
        )
        return components.year.toInt() * 10_000 +
            components.month.toInt() * 100 +
            components.day.toInt()
    }
}
