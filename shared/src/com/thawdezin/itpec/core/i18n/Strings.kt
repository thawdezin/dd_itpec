/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * UI chrome is bilingual (docs/UI_CONTRACT.md §8.1). Learning content is Burmese-only and
 * does not live here — it comes from the bundled content JSON (D-07).
 *
 * The interface is the contract: a new string is a compile error in both catalogs until it is
 * translated, which is cheaper than a runtime "missing key" box in front of a Burmese learner.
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
    val errorContentBody: String
    val retry: String
    val back: String
    val inProgress: String
    val contentLabel: String
    val exitTitle: String
    val exitBody: String
    val exitConfirm: String
    val cancel: String
    val theme: String
    val light: String
    val dark: String
    val language: String
    val english: String
    val burmese: String
    val shareFeedback: String
    val updateNoticeIos: String
    val updateNoticeA11y: String
    val shareA11y: String
    val studySettings: String
    val studySettingsDesc: String
    val close: String
    val shareApp: String
    val moreApps: String
    val aboutApp: String
    val supportDiagnostics: String
    val copyErrorLog: String
    val donation: String
    val contact: String
    val resetProgressTitle: String
    val resetProgressBody: String
    val resetProgressConfirm: String

    // Learn tab
    val learnTitle: String
    val learnSearchPlaceholder: String
    val filterAll: String
    val filterPaperA: String
    val filterPaperB: String
    val filterWeakest: String
    val filterDue: String
    val starCaption: String
    val topicUnit: String
    val cardUnit: String
    val minuteUnit: String
    val dueUnit: String
    val progressNotStarted: String
    val noWeakTitle: String
    val noWeakBody: String
    val noDueTitle: String
    val noDueBody: String
    val noMatchTitle: String
    val noMatchBody: String
    val noContentTitle: String
    val noContentBody: String

    // Topic detail and card reader
    val examNoteTitle: String
    val cardsTitle: String
    val drillTopic: String
    val tracersTitle: String
    val ruleLabel: String
    val trapLabel: String
    val exampleLabel: String
    val gotIt: String
    val reviewLater: String
    val topicMissingTitle: String
    val topicMissingBody: String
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
    override val errorContentBody = "The content file could not be read. Try restarting the app."
    override val retry = "Retry"
    override val back = "Back"
    override val inProgress = "This screen is still being built."
    override val contentLabel = "Content"
    override val exitTitle = "Leave ITPEC Pass?"
    override val exitBody = "Your progress is saved. You can continue any time."
    override val exitConfirm = "Exit"
    override val cancel = "Cancel"

    override val theme = "Theme"
    override val light = "Light"
    override val dark = "Dark"
    override val language = "Language"
    override val english = "English"
    override val burmese = "မြန်မာ (Burmese)"
    override val shareFeedback = "Share / feedback"
    override val updateNoticeIos = "iOS update available"
    override val updateNoticeA11y = "iOS update available"
    override val shareA11y = "Share"
    override val studySettings = "Study settings"
    override val studySettingsDesc = "Daily goal, strict timer, reset progress"
    override val close = "Close"
    override val shareApp = "Share App"
    override val moreApps = "More apps"
    override val aboutApp = "About App"
    override val supportDiagnostics = "Support diagnostics"
    override val copyErrorLog = "Copy error log"
    override val donation = "Donation"
    override val contact = "Contact"
    override val resetProgressTitle = "Reset all progress?"
    override val resetProgressBody =
        "This deletes your answers, card progress and streak. Study content and settings are kept. This cannot be undone."
    override val resetProgressConfirm = "Delete progress"

    override val learnTitle = "Topics"
    override val learnSearchPlaceholder = "Search topics"
    override val filterAll = "All"
    override val filterPaperA = "Paper A"
    override val filterPaperB = "Paper B"
    override val filterWeakest = "Weakest"
    override val filterDue = "Due"
    override val starCaption = "Historical repeat frequency, not official weight."
    override val topicUnit = "topics"
    override val cardUnit = "cards"
    override val minuteUnit = "min"
    override val dueUnit = "due"
    override val progressNotStarted = "Not started"
    override val noWeakTitle = "No weak areas yet"
    override val noWeakBody = "Answer a few drills and this list fills in."
    override val noDueTitle = "Nothing due"
    override val noDueBody = "No cards are waiting for review."
    override val noMatchTitle = "No match"
    override val noMatchBody = "Try a different word."
    override val noContentTitle = "No content yet"
    override val noContentBody = "Content is being added."

    override val examNoteTitle = "Exam note"
    override val cardsTitle = "Cards"
    override val drillTopic = "Drill this topic"
    override val tracersTitle = "Step through"
    override val ruleLabel = "Rule"
    override val trapLabel = "Common trap"
    override val exampleLabel = "Example"
    override val gotIt = "Got it"
    override val reviewLater = "Review later"
    override val topicMissingTitle = "Topic not found"
    override val topicMissingBody = "This topic cannot be opened. Go back and pick another."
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
    override val errorContentBody = "အကြောင်းအရာ ဖိုင်ကို ဖတ်လို့ မရပါ။ အက်ပ်ကို ပြန်ဖွင့်ကြည့်ပါ။"
    override val retry = "ထပ်ကြိုးစား"
    override val back = "နောက်သို့"
    override val inProgress = "ဒီမျက်နှာပြင်ကို ဖန်တီးနေဆဲ ဖြစ်ပါသည်။"
    override val contentLabel = "အကြောင်းအရာ"
    override val exitTitle = "ITPEC အောင်မြင်ရေးကို ပိတ်မလား?"
    override val exitBody = "သင့်တိုးတက်မှုကို သိမ်းထားပြီးပါပြီ။ ဘယ်အချိန်မဆို ပြန်ဆက်လို့ရပါတယ်။"
    override val exitConfirm = "ပိတ်မည်"
    override val cancel = "မလုပ်တော့ပါ"

    override val theme = "အပြင်အဆင်"
    override val light = "အလင်း"
    override val dark = "အမှောင်"
    override val language = "ဘာသာစကား"
    override val english = "အင်္ဂလိပ်"
    override val burmese = "မြန်မာ (Burmese)"
    override val shareFeedback = "ဝေမျှ / အကြံပြု"
    override val updateNoticeIos = "iOS ဗားရှင်း အသစ် ရနိုင်ပါသည်"
    override val updateNoticeA11y = "iOS ဗားရှင်း အသစ် ရနိုင်ပါသည်"
    override val shareA11y = "ဝေမျှ"
    override val studySettings = "သင်ယူမှု ဆက်တင်"
    override val studySettingsDesc = "နေ့စဉ် ပန်းတိုင်၊ အချိန်ကန့်သတ်၊ တိုးတက်မှု ရှင်းလင်း"
    override val close = "ပိတ်"
    override val shareApp = "အက်ပ် ဝေမျှ"
    override val moreApps = "အခြား အက်ပ်များ"
    override val aboutApp = "အက်ပ် အကြောင်း"
    override val supportDiagnostics = "ပံ့ပိုးမှု စစ်ဆေးချက်"
    override val copyErrorLog = "အမှား မှတ်တမ်း ကူးယူ"
    override val donation = "လှူဒါန်းမှု"
    override val contact = "ဆက်သွယ်ရန်"
    override val resetProgressTitle = "တိုးတက်မှု အားလုံး ရှင်းမလား?"
    override val resetProgressBody =
        "သင့်အဖြေများ၊ ကတ် တိုးတက်မှုနှင့် ဆက်တိုက် လုပ်ခဲ့မှု အားလုံး ပျက်သွားပါမည်။ သင်ခန်းစာ အကြောင်းအရာနှင့် ဆက်တင်များ ကျန်ပါမည်။ ပြန်လည် မရနိုင်ပါ။"
    override val resetProgressConfirm = "တိုးတက်မှု ဖျက်မည်"

    override val learnTitle = "ခေါင်းစဉ်များ"
    override val learnSearchPlaceholder = "ခေါင်းစဉ် ရှာရန်"
    override val filterAll = "အားလုံး"
    override val filterPaperA = "ဘာသာ A"
    override val filterPaperB = "ဘာသာ B"
    override val filterWeakest = "အားနည်းချက်"
    override val filterDue = "ပြန်လုပ်ရန်"
    override val starCaption = "အတိတ်က မေးခဲ့တဲ့ အကြိမ်ရေ — တရားဝင် အလေးချိန် မဟုတ်ပါ။"
    override val topicUnit = "ခေါင်းစဉ်"
    override val cardUnit = "ကတ်"
    override val minuteUnit = "မိနစ်"
    override val dueUnit = "ခု"
    override val progressNotStarted = "မစသေးပါ"
    override val noWeakTitle = "အားနည်းချက် မသိရသေးပါ"
    override val noWeakBody = "လေ့ကျင့်ခန်း အနည်းငယ် ဖြေပြီးမှ ဒီစာရင်း ပေါ်လာပါမယ်။"
    override val noDueTitle = "ပြန်လုပ်ရန် မရှိပါ"
    override val noDueBody = "အခု ပြန်လုပ်ရမယ့် ကတ် မရှိသေးပါ။"
    override val noMatchTitle = "ရှာဖွေမှု မတွေ့ပါ"
    override val noMatchBody = "စကားလုံး ပြောင်းပြီး ထပ်ရှာကြည့်ပါ။"
    override val noContentTitle = "အကြောင်းအရာ မရှိသေးပါ"
    override val noContentBody = "အကြောင်းအရာများ ထည့်သွင်းနေပါသည်။"

    override val examNoteTitle = "စာမေးပွဲ အကြောင်း"
    override val cardsTitle = "ကတ်များ"
    override val drillTopic = "ဒီခေါင်းစဉ်ကို လေ့ကျင့်"
    override val tracersTitle = "လိုက်ကြည့်ရန်"
    override val ruleLabel = "စည်းမျဉ်း"
    override val trapLabel = "မှားတတ်တဲ့ နေရာ"
    override val exampleLabel = "ဥပမာ"
    override val gotIt = "နားလည်ပြီ"
    override val reviewLater = "နောက်မှ ပြန်ကြည့်"
    override val topicMissingTitle = "ခေါင်းစဉ် မတွေ့ပါ"
    override val topicMissingBody = "ဒီခေါင်းစဉ်ကို ဖွင့်လို့ မရပါ။ နောက်သို့ ပြန်သွားပါ။"
}

fun stringsFor(language: AppLanguage): UiStrings = when (language) {
    AppLanguage.English -> EnglishStrings
    AppLanguage.Burmese -> BurmeseStrings
}
