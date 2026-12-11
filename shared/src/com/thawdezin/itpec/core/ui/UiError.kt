/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * What a screen is allowed to know about a failure. Content errors carry file paths and parser
 * text; neither belongs on a learner's screen (AGENTS.md §8), so they are collapsed into these
 * three cases and the copy is chosen per case (UI_CONTRACT.md §7, "ErrorState").
 */
package com.thawdezin.itpec.core.ui

import com.thawdezin.itpec.core.content.ContentError

enum class UiError {
    /** The shard is not in the artifact. A build mistake, not a learner's problem. */
    ContentMissing,

    /** The shard is present but unparseable. Retry is the only honest action. */
    ContentCorrupt,

    /** Anything unclassified. Same copy as corrupt; kept separate so it can diverge later. */
    Unknown,
}

fun Throwable.toUiError(): UiError = when (this) {
    is ContentError.Missing -> UiError.ContentMissing
    is ContentError.Corrupt -> UiError.ContentCorrupt
    else -> UiError.Unknown
}
