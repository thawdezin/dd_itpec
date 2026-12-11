/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * Atomic key-value file store (PROJECT.md D-04, docs/UI_CONTRACT.md §10).
 *
 * Contract, not implementation detail:
 *   - a write never leaves a half-written file: write to `<name>.tmp`, then rename over `<name>`,
 *   - a missing file returns the caller's default, not an exception,
 *   - a corrupt or truncated file returns the caller's default *and* is reported, so the caller can
 *     decide whether that is worth telling the learner,
 *   - one reader and one writer per process; the repository above this layer serialises writes.
 *
 * Nothing here logs. A storage failure is a typed result the feature turns into `UiError.Corrupt`.
 */
package com.thawdezin.itpec.core.storage

sealed interface ReadResult<out T> {
    data class Found<T>(val value: T) : ReadResult<T>

    /** No file yet — normal on first launch. */
    data object Missing : ReadResult<Nothing>

    /** The file exists but could not be decoded. The old bytes are left alone for inspection. */
    data object Corrupt : ReadResult<Nothing>
}

/** Platform factory. Android must call `installAndroidContext(...)` before this runs. */
expect fun createKeyValueStore(): KeyValueStore

interface KeyValueStore {
    /**
     * Reads [name]. [decode] receives the raw UTF-8 text and either returns a value or throws;
     * a throw is mapped to [ReadResult.Corrupt], never propagated.
     */
    fun <T> read(name: String, decode: (String) -> T): ReadResult<T>

    /**
     * Atomically replaces [name] with [content].
     *
     * Returns false when the write could not be committed; the previous content is then intact.
     */
    fun write(name: String, content: String): Boolean

    fun delete(name: String): Boolean
}
