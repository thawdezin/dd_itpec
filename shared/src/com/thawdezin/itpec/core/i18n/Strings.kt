/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * UI chrome is bilingual (docs/UI_CONTRACT.md §8.1). Learning content is Burmese-only and
 * does not live here — it comes from the bundled content JSON (D-07).
 */
package com.thawdezin.itpec.core.i18n

enum class AppLanguage(val code: String) {
    English("en"),
    Burmese("my"),
    ;

    companion object {
        fun fromCode(code: String?): AppLanguage? = entries.firstOrNull { it.code == code }
    }
}

/** Type-safe string catalog. Two implementations, identical member set — no key typos. */
interface UiStrings {
    val appName: String
    val tabHome: String
    val tabLearn: String
    val tabPractice: String
    val tabSettings: String
    val languageTitle: String
    val languageBody: String
    val languageEnglish: String
    val languageBurmese: String
    val loading: String
    val emptyTitle: String
    val emptyBody: String
    val errorTitle: String
    val errorBody: String
    val retry: String
    val back: String
    val inProgress: String
    val contentLabel: String
    val exitTitle: String
    val exitBody: String
    val exitConfirm: String
    val cancel: String
}

object EnglishStrings : UiStrings {
    override val appName = "ITPEC Pass"
    override val tabHome = "Home"
    override val tabLearn = "Learn"
    override val tabPractice = "Practice"
    override val tabSettings = "Settings"
    override val languageTitle = "Choose your language"
    override val languageBody = "You can change this later in Settings."
    override val languageEnglish = "English"
    override val languageBurmese = "မြန်မာ (Burmese)"
    override val loading = "Loading…"
    override val emptyTitle = "Nothing here yet"
    override val emptyBody = "Content is on the way."
    override val errorTitle = "Something went wrong"
    override val errorBody = "Try again."
    override val retry = "Retry"
    override val back = "Back"
    override val inProgress = "This screen is still being built."
    override val contentLabel = "Content"
    override val exitTitle = "Leave ITPEC Pass?"
    override val exitBody = "Your progress is saved. You can continue any time."
    override val exitConfirm = "Exit"
    override val cancel = "Cancel"
}

object BurmeseStrings : UiStrings {
    override val appName = "ITPEC အောင်မြင်ရေး"
    override val tabHome = "ပင်မ"
    override val tabLearn = "သင်ယူ"
    override val tabPractice = "လေ့ကျင့်"
    override val tabSettings = "ဆက်တင်"
    override val languageTitle = "ဘာသာစကား ရွေးပါ"
    override val languageBody = "နောက်မှ ဆက်တင်မှာ ပြောင်းလို့ရပါတယ်။"
    override val languageEnglish = "English"
    override val languageBurmese = "မြန်မာ (Burmese)"
    override val loading = "ဖွင့်နေသည်…"
    override val emptyTitle = "ဒီမှာ ဘာမှ မရှိသေးပါ"
    override val emptyBody = "အကြောင်းအရာများ ပြင်ဆင်နေပါသည်။"
    override val errorTitle = "တစ်ခုခု မှားယွင်းသွားပါသည်"
    override val errorBody = "ထပ်ကြိုးစားပါ။"
    override val retry = "ထပ်ကြိုးစား"
    override val back = "နောက်သို့"
    override val inProgress = "ဒီမျက်နှာပြင်ကို ဖန်တီးနေဆဲ ဖြစ်ပါသည်။"
    override val contentLabel = "အကြောင်းအရာ"
    override val exitTitle = "ITPEC အောင်မြင်ရေးကို ပိတ်မလား?"
    override val exitBody = "သင့်တိုးတက်မှုကို သိမ်းထားပြီးပါပြီ။ ဘယ်အချိန်မဆို ပြန်ဆက်လို့ရပါတယ်။"
    override val exitConfirm = "ပိတ်မည်"
    override val cancel = "မလုပ်တော့ပါ"
}

fun stringsFor(language: AppLanguage): UiStrings = when (language) {
    AppLanguage.English -> EnglishStrings
    AppLanguage.Burmese -> BurmeseStrings
}
