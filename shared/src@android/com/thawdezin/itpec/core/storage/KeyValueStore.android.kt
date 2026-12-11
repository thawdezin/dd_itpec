/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * Android atomic file store: temp file in the same directory, then `renameTo` over the target.
 * Same-filesystem rename is atomic on every Android version we target, so a kill during a write
 * leaves either the old file or the new one, never a truncated mix.
 */
package com.thawdezin.itpec.core.storage

import java.io.File

actual fun createKeyValueStore(): KeyValueStore =
    AndroidFileStore(directory = File(AndroidAppContext.require().filesDir, STORAGE_DIR))

private const val STORAGE_DIR = "study"

private class AndroidFileStore(private val directory: File) : KeyValueStore {

    override fun <T> read(name: String, decode: (String) -> T): ReadResult<T> {
        val file = File(directory, name)
        if (!file.exists()) return ReadResult.Missing
        return try {
            ReadResult.Found(decode(file.readText()))
        } catch (error: Exception) {
            // Includes malformed JSON and a partially readable file. Do not delete: the caller may
            // want to keep the bytes, and a delete would turn "corrupt" into "no progress".
            ReadResult.Corrupt
        }
    }

    override fun write(name: String, content: String): Boolean {
        if (!directory.exists() && !directory.mkdirs()) return false
        val target = File(directory, name)
        val temp = File(directory, "$name.tmp")
        return try {
            temp.writeText(content)
            // `renameTo` replaces the destination atomically on the same filesystem.
            if (!temp.renameTo(target)) {
                temp.delete()
                false
            } else {
                true
            }
        } catch (error: Exception) {
            temp.delete()
            false
        }
    }

    override fun delete(name: String): Boolean {
        val file = File(directory, name)
        return !file.exists() || file.delete()
    }
}
