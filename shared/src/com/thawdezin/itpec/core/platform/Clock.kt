/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * Time boundary. Readiness, the today plan and the streak all depend on "what day is it", so the
 * day calculation lives behind one declaration instead of being re-derived per screen.
 */
package com.thawdezin.itpec.core.platform

/** Milliseconds since the epoch, plus the device's local day. */
interface Clock {
    fun nowMillis(): Long

    /**
     * Local calendar day as a monotonically increasing integer (`year × 10000 + month × 100 + day`).
     *
     * Deliberately not "days since epoch": the streak must follow the learner's local midnight, and
     * an integer day index is the smallest value that survives storage and comparison.
     */
    fun localDay(): Int
}

expect fun createClock(): Clock
