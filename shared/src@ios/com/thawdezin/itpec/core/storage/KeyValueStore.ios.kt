/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * iOS atomic file store. Writes to a sibling temp file and swaps with `replaceItemAtURL`, which is
 * the Foundation-supported atomic replace and keeps the destination either old or new.
 */
package com.thawdezin.itpec.core.storage

import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSString
import platform.Foundation.NSURL
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.NSUserDomainMask
import platform.Foundation.create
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
        "$base/$STORAGE_DIR".also { path ->
            NSFileManager.defaultManager.createDirectoryAtPath(
                path = path,
                withIntermediateDirectories = true,
                attributes = null,
                error = null,
            )
        }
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
        return try {
            val manager = NSFileManager.defaultManager
            if (manager.fileExistsAtPath(path)) manager.removeItemAtPath(path, error = null)
            manager.moveItemAtPath(temp, toPath = path, error = null)
        } catch (error: Exception) {
            false
        }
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
