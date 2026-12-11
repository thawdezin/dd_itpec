/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * Readiness model — ROADMAP §7 "The four algorithms". Bands and the disclaimer wording are frozen
 * by docs/UI_CONTRACT.md §7, so they live beside the number instead of in a screen.
 */
package com.thawdezin.itpec.core.model

/**
 * Bands from ROADMAP §7: `<50` not ready · `50–64` borderline · `65–79` likely pass · `>=80` safe.
 *
 * A band is a label for an estimate. It never replaces the real pass bar, which every screen that
 * shows a score must also state: 60/100 per subject (docs/UI_CONTRACT.md §7).
 */
enum class ReadinessBand {
    NotReady,
    Borderline,
    LikelyPass,
    Safe,
    ;

    companion object {
        fun of(percent: Int): ReadinessBand = when {
            percent < 50 -> NotReady
            percent < 65 -> Borderline
            percent < 80 -> LikelyPass
            else -> Safe
        }
    }
}

/**
 * One subject's readiness estimate plus the three components it was built from.
 *
 * The components are kept because the Progress screen must explain *why* a number moved, and
 * because a percentage without them is not debuggable.
 */
data class Readiness(
    val percent: Int,
    val band: ReadinessBand,
    val coverage: Double,
    val accuracy: Double,
    val speed: Double,
) {
    companion object {
        val None = Readiness(
            percent = 0,
            band = ReadinessBand.NotReady,
            coverage = 0.0,
            accuracy = 0.0,
            speed = 0.0,
        )
    }
}
