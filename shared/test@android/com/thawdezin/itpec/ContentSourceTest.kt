/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * Lives in the Android test source set only because it needs a blocking coroutine bridge; the code
 * under test is common and identical on iOS.
 */
package com.thawdezin.itpec

import com.thawdezin.itpec.core.content.ContentError
import com.thawdezin.itpec.core.content.ContentSource
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ContentSourceTest {

    private val manifestJson = """
        {
          "schemaVersion": 1,
          "contractVersion": 2,
          "contentVersion": "2026.12.0-w0",
          "contentLanguage": "my",
          "domains": [],
          "mocks": []
        }
    """.trimIndent()

    @Test
    fun `reads and decodes the bundled manifest`() = runBlocking {
        val source = ContentSource(readBytes = { manifestJson.encodeToByteArray() })

        val manifest = source.manifest().getOrThrow()

        assertEquals(2, manifest.contractVersion)
        assertEquals("my", manifest.contentLanguage)
        assertEquals("2026.12.0-w0", manifest.contentVersion)
        assertTrue(manifest.domains.isEmpty())
    }

    @Test
    fun `requests the manifest from the documented path`() = runBlocking {
        var requested: String? = null
        val source = ContentSource(
            readBytes = { path ->
                requested = path
                manifestJson.encodeToByteArray()
            },
        )

        source.manifest().getOrThrow()

        assertEquals(ContentSource.MANIFEST_PATH, requested)
    }

    @Test
    fun `a broken shard becomes a typed error, never an exception to the caller`() = runBlocking {
        val source = ContentSource(readBytes = { "{ not json".encodeToByteArray() })

        val result = source.manifest()

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is ContentError.Corrupt)
    }

    @Test
    fun `a missing shard reports the path it tried`() = runBlocking {
        val source = ContentSource(readBytes = { throw IllegalStateException("no such resource") })

        val result = source.domain("db")

        assertTrue(result.isFailure)
        val error = result.exceptionOrNull()
        assertTrue(error is ContentError.Corrupt)
        assertEquals("corrupt content: domains/db", error.message)
    }
}
