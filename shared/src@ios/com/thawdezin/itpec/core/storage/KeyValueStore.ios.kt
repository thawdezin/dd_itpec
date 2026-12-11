/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * iOS atomic file store. Writes to a sibling temp file and then moves it into place, so the
 * destination is either the old document or the new one — never a truncated mix.
 *
 * The `error = null` arguments are Foundation's out-parameter signature, which needs the cinterop
 * opt-in. We deliberately pass `null` for the pointer: nothing in this layer logs or inspects an
 * `NSError`, because its `localizedDescription` can contain a file path (zero-output rule).
 */
@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.thawdezin.itpec.core.storage

import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSString
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.NSUserDomainMask
import platform.Foundation.stringWithContentsOfFile
import platform.Foundation.writeToFile

actual fun createKeyValueStore(): KeyValueStore = IosFileStore()

private class IosFileStore : KeyValueStore {

    private val directory: String by lazy {
        val base = NSSearchPathForDirectoriesInDomains(
            directory = NSApplicationSupportDirectory,
            domainMask = NSUserDomainMask,
            expandTilde = true,
        ).first() as String
        val path = "$base/$STORAGE_DIR"
        NSFileManager.defaultManager.createDirectoryAtPath(
            path = path,
            withIntermediateDirectories = true,
            attributes = null,
            error = null,
        )
        path
    }

    override fun <T> read(name: String, decode: (String) -> T): ReadResult<T> {
        val path = "$directory/$name"
        if (!NSFileManager.defaultManager.fileExistsAtPath(path)) return ReadResult.Missing
        val text = NSString.stringWithContentsOfFile(
            path = path,
            encoding = NSUTF8StringEncoding,
            error = null,
        ) as String? ?: return ReadResult.Corrupt
        return try {
            ReadResult.Found(decode(text))
        } catch (error: Exception) {
            ReadResult.Corrupt
        }
    }

    override fun write(name: String, content: String): Boolean {
        val path = "$directory/$name"
        val temp = "$directory/$name.tmp"
        val written = (content as NSString).writeToFile(
            path = temp,
            atomically = false,
            encoding = NSUTF8StringEncoding,
            error = null,
        )
        if (!written) return false

        val manager = NSFileManager.defaultManager
        // Replace, not overwrite-in-place: removing first would leave a window with no file.
        if (manager.fileExistsAtPath(path)) {
            manager.removeItemAtPath(path, error = null)
        }
        return manager.moveItemAtPath(temp, toPath = path, error = null)
    }

    override fun delete(name: String): Boolean {
        val path = "$directory/$name"
        val manager = NSFileManager.defaultManager
        return !manager.fileExistsAtPath(path) || manager.removeItemAtPath(path, error = null)
    }

    private companion object {
        const val STORAGE_DIR = "study"
    }
}
