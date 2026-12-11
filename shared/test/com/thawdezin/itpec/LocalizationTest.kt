/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * Locks in docs/CONTENT_SCHEMA.md §3 (Burmese is the teaching language) and §5 (character budgets
 * are enforced by tools/validate_content.py, but the *renderer* contract is enforced here).
 */
package com.thawdezin.itpec

import com.thawdezin.itpec.core.content.LocalizedText
import com.thawdezin.itpec.core.i18n.AppLanguage
import com.thawdezin.itpec.core.i18n.BurmeseStrings
import com.thawdezin.itpec.core.i18n.EnglishStrings
import com.thawdezin.itpec.core.i18n.UiStrings
import com.thawdezin.itpec.core.i18n.stringsFor
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LocalizedTextTest {

    @Test
    fun `burmese wins when no english translation exists`() {
        val text = LocalizedText(my = "ပရိုဂရမ်ရေးခြင်း")
        assertEquals("ပရိုဂရမ်ရေးခြင်း", text.resolve("my"))
        assertEquals("ပရိုဂရမ်ရေးခြင်း", text.resolve("en"))
    }

    @Test
    fun `english is used only when the learner chose english and a translation exists`() {
        val text = LocalizedText(my = "ခွဲဝေခြင်း", en = "partitioning")
        assertEquals("partitioning", text.resolve("en"))
        assertEquals("ခွဲဝေခြင်း", text.resolve("my"))
    }

    @Test
    fun `blank english is treated as absent`() {
        val text = LocalizedText(my = "ခွဲဝေခြင်း", en = "")
        assertEquals("ခွဲဝေခြင်း", text.resolve("en"))
    }
}

class StringsCatalogTest {

    private val catalogs: List<UiStrings> = listOf(EnglishStrings, BurmeseStrings)

    @Test
    fun `every string is non-blank`() {
        catalogs.forEach { strings ->
            allStrings(strings).forEach { (name, value) ->
                assertTrue(value.isNotBlank(), "${strings::class.simpleName}.$name is blank")
            }
        }
    }

    @Test
    fun `burmese catalog actually contains burmese`() {
        allStrings(BurmeseStrings)
            // docs/UI_CONTRACT.md §8.3 mandates the chooser label literally "English", in both
            // catalogs, so that an English-only reader can always find their way out.
            .filterKeys { it != "languageEnglish" }
            .forEach { (name, value) ->
                assertTrue(
                    value.any { it.code in 0x1000..0x109F },
                    "BurmeseStrings.$name has no Myanmar script: $value",
                )
            }
    }

    @Test
    fun `stringsFor maps each language to its own catalog`() {
        assertEquals(EnglishStrings, stringsFor(AppLanguage.English))
        assertEquals(BurmeseStrings, stringsFor(AppLanguage.Burmese))
    }

    @Test
    fun `language codes round trip`() {
        AppLanguage.entries.forEach { language ->
            assertEquals(language, AppLanguage.fromCode(language.code))
        }
        assertEquals(null, AppLanguage.fromCode(null))
        assertEquals(null, AppLanguage.fromCode("fr"))
    }

    /** Every member of the interface, so a newly added string cannot skip the checks above. */
    private fun allStrings(s: UiStrings): Map<String, String> = mapOf(
        "appName" to s.appName,
        "tabHome" to s.tabHome,
        "tabLearn" to s.tabLearn,
        "tabPractice" to s.tabPractice,
        "tabSettings" to s.tabSettings,
        "languageTitle" to s.languageTitle,
        "languageBody" to s.languageBody,
        "languageEnglish" to s.languageEnglish,
        "languageBurmese" to s.languageBurmese,
        "loading" to s.loading,
        "emptyTitle" to s.emptyTitle,
        "emptyBody" to s.emptyBody,
        "errorTitle" to s.errorTitle,
        "errorBody" to s.errorBody,
        "retry" to s.retry,
        "back" to s.back,
        "inProgress" to s.inProgress,
        "contentLabel" to s.contentLabel,
        "exitTitle" to s.exitTitle,
        "exitBody" to s.exitBody,
        "exitConfirm" to s.exitConfirm,
        "cancel" to s.cancel,
    )
}
