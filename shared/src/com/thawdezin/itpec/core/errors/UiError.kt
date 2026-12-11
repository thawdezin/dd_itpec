/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * Closed set of presentable failures (docs/UI_CONTRACT.md §5).
 *
 * A screen may show copy for one of these and offer a retry. It may never show a message from an
 * exception, a parser, or an HTTP library — those can carry file paths, keys and user text.
 */
package com.thawdezin.itpec.core.errors

sealed interface UiError {
    data object Offline : UiError
    data object Timeout : UiError
    data object NotFound : UiError
    data object Corrupt : UiError

    /** For an unclassified failure. [code] is an allow-listed slug, never a message. */
    data class Unknown(val code: String) : UiError
}
