/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 */
package com.thawdezin.itpec.core.content

import com.thawdezin.itpec.resources.Res
import kotlinx.serialization.json.Json

/**
 * Reads bundled study content from Compose Resources.
 *
 * Content ships inside the artifact; nothing is downloaded. A parse failure is reported as a
 * typed [ContentError] so a screen can show a retry — one bad shard must never blank the app.
 */
class ContentSource(
    private val readBytes: suspend (String) -> ByteArray = { Res.readBytes(it) },
) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        explicitNulls = false
    }

    suspend fun manifest(): Result<ContentManifest> = runCatching {
        json.decodeFromString(ContentManifest.serializer(), readText(MANIFEST_PATH))
    }.recoverCatching { throw ContentError.Corrupt("manifest", it) }

    suspend fun domain(domainId: String): Result<DomainFile> = runCatching {
        json.decodeFromString(DomainFile.serializer(), readText("$CONTENT_DIR/domains/$domainId.json"))
    }.recoverCatching { throw ContentError.Corrupt("domains/$domainId", it) }

    suspend fun items(domainId: String): Result<ItemsFile> = runCatching {
        json.decodeFromString(ItemsFile.serializer(), readText("$CONTENT_DIR/items/$domainId.json"))
    }.recoverCatching { throw ContentError.Corrupt("items/$domainId", it) }

    suspend fun tracer(domainId: String, tracerId: String): Result<TracerFile> = runCatching {
        json.decodeFromString(
            TracerFile.serializer(),
            readText("$CONTENT_DIR/tracers/$domainId/$tracerId.json"),
        )
    }.recoverCatching { throw ContentError.Corrupt("tracers/$domainId/$tracerId", it) }

    suspend fun formulas(domainId: String): Result<FormulaFile> = runCatching {
        json.decodeFromString(FormulaFile.serializer(), readText("$CONTENT_DIR/formulas/$domainId.json"))
    }.recoverCatching { throw ContentError.Corrupt("formulas/$domainId", it) }

    suspend fun mock(mockId: String): Result<MockFile> = runCatching {
        json.decodeFromString(MockFile.serializer(), readText("$CONTENT_DIR/mocks/$mockId.json"))
    }.recoverCatching { throw ContentError.Corrupt("mocks/$mockId", it) }

    private suspend fun readText(path: String): String = readBytes(path).decodeToString()

    companion object {
        private const val CONTENT_DIR = "files/content"
        const val MANIFEST_PATH = "$CONTENT_DIR/manifest.json"
    }
}

/** Typed content failure. Never carries raw parser text to the UI. */
sealed class ContentError(message: String, cause: Throwable? = null) : Exception(message, cause) {
    class Missing(val path: String) : ContentError("missing content: $path")
    class Corrupt(val path: String, cause: Throwable? = null) : ContentError("corrupt content: $path", cause)
}
