# UI_CONTRACT.md — Design System, Navigation, and Screen Contracts

`contractVersion: 2` · **Frozen after W0.** Changes require a CCR posted in `AGENT_CHAT.md` (`AGENTS.md` §4.2).

**v2 change:** two language layers are now distinct — UI chrome is bilingual, learning content is Burmese-only. See §8.

Every screen in this app is built from this document. If a screen needs something that is not here, it is a CCR — not a local invention.

---

## 1. Package layout

```
shared/src/com/thawdezin/itpec/
├── app/                     # AppDependencies, AppRoot, startup ordering
├── navigation/              # RootComponent, configs, children, tab host
├── core/
│   ├── model/               # domain models shared by features
│   ├── storage/             # StudyStore, atomic file KeyValueStore contract
│   ├── network/             # Ktor client, apps.json
│   ├── platform/            # expect declarations
│   ├── logging/             # debug-only allow-listed diagnostics
│   ├── security/            # typed risk reasons, AEAD, export envelope
│   ├── errors/              # UiError, AppError
│   └── ui/                  # shared composables, insets helpers
├── features/
│   ├── home/                # presentation / domain / data
│   ├── learn/
│   ├── tracer/
│   ├── practice/
│   ├── progress/
│   ├── settings/
│   └── appconfig/           # remote apps.json policy
└── ui/theme/                # tokens, typography, MaterialTheme wrapper
```

Feature rule: `presentation/` always exists. `domain/` and `data/` exist only when the feature has real business rules or data access. A feature that only formats state is `Screen → ViewModel`.

## 2. Theme tokens

Owner: A1. Values are frozen; a visual change is a CCR.

### Color (semantic only — never hardcode a hex in a feature)

| Token | Light | Dark | Use |
| --- | --- | --- | --- |
| `bg` | `#FBFAF7` | `#0F1211` | App background (warm paper / true dark) |
| `surface` | `#FFFFFF` | `#171B1A` | Cards, sheets, list rows |
| `surfaceVariant` | `#F2EFE8` | `#212725` | Chips, inset blocks, code panel |
| `outline` | `#D9D4C9` | `#39423F` | Hairlines, card borders |
| `onBg` | `#1A1A1A` | `#EDEAE3` | Primary text |
| `onSurfaceVariant` | `#55504A` | `#B3BAB6` | Secondary text, meta |
| `primary` | `#0F5C54` | `#6FD3C4` | Primary action, active tab, progress fill |
| `onPrimary` | `#FFFFFF` | `#05201C` | Text on primary |
| `primaryContainer` | `#CFE8E2` | `#17322D` | Selected chip, callout background |
| `onPrimaryContainer` | `#073B36` | `#A8E6DC` | Text on that background |
| `accent` | `#9A4E06` | `#E0A45C` | High-yield stars, trap callouts |
| `success` | `#14663B` | `#6FCF97` | Correct answer |
| `danger` | `#A11B1B` | `#F08A8A` | Wrong answer, destructive action |
| `codeBg` | `#F4F1EA` | `#121615` | Pseudocode panel |
| `codeHighlight` | `#E6EFEC` | `#1D2A27` | Current trace line |

Contrast: every foreground/background pair above meets WCAG AA for its text size in both themes. Do not introduce a new pair without checking it.

### Typography (Padauk everywhere — single app font)

| Style | Size / line | Weight | Use |
| --- | --- | --- | --- |
| `display` | 34 / 42 | 700 | Readiness number |
| `h1` | 28 / 36 | 700 | Screen title |
| `h2` | 22 / 30 | 600 | Section title |
| `h3` | 18 / 26 | 600 | Card title, list group |
| `body` | 16 / 26 | 400 | Reading text |
| `bodySmall` | 14 / 22 | 400 | Meta, secondary |
| `label` | 13 / 18 | 600 | Buttons, chips (letterSpacing 0.2) |
| `caption` | 12 / 18 | 400 | Disclaimers, star notes |
| `code` | 15 / 24 | 400 | Pseudocode lines |

Pseudocode alignment: use line numbers plus `indent` levels from the content file. Never rely on column alignment — Padauk is proportional.

### Spacing, radius, elevation

- Spacing scale: `4, 8, 12, 16, 20, 24, 32, 40`. No arbitrary values.
- Radius: chip `999`, button `12`, card `14`, sheet `20`.
- Elevation: `0` by default with a `1dp` outline; `2` only for sticky bars. No drop shadows on cards.
- Screen padding: `16` horizontal, `12` vertical rhythm. Reading surfaces (card reader) use `20` horizontal.

### Touch and motion

- Minimum target: 48dp Android / 44pt iOS. Never a 24dp icon button without padding.
- Motion: 160ms for state change, 220ms for screen transition. Respect reduced-motion: cross-fade instead of slide.
- No decorative animation on the reading surface. The tracer is the only place with step animation.

## 3. Scaffold and insets — one owner per route

- `MainActivity` calls `enableEdgeToEdge()` once and owns system bar styling for the current theme.
- `MainTabsScreen` owns the **only** `Scaffold` for the tab shell, including the `NavigationBar`. Tab content receives inner padding and must **not** create a `Scaffold`.
- A pushed route (`TopicDetail`, `CardReader`, `TracerPlayer`, `Drill`, `Diagnostic`, `MockRunner`, `MockResult`, `Vault`, `FormulaSheet`, `Progress`, `MoreApps`, `About`, `SupportDiagnostics`) is a Decompose child outside the tab shell, so it owns its own top-level `Scaffold` with `TopAppBar`.
- If tab content needs a snackbar or FAB, hoist it to `MainTabsScreen`. A local `Scaffold(contentWindowInsets = WindowInsets(0, 0, 0, 0))` is acceptable only with a comment proving the outer owner.
- Keyboard: any screen with a text field follows `keyboard-ime.md`. Reading surfaces never resize under the keyboard because they have no input.

Verify by screenshot on all four tabs: content bottom edge sits directly above the navigation bar with no gap and no overlap.

## 4. Navigation

Decompose 3.x, serializable configs, one root component.

```kotlin
@Serializable
sealed interface RootConfig {
    @Serializable data object Tabs : RootConfig
    @Serializable data class TopicDetail(val topicId: String) : RootConfig
    @Serializable data class CardReader(val topicId: String, val startCardId: String? = null) : RootConfig
    @Serializable data class TracerPlayer(val tracerId: String) : RootConfig
    @Serializable data class Drill(
        val domainId: String? = null,
        val mode: DrillMode = DrillMode.Quick,
        val count: Int = 10,
    ) : RootConfig
    @Serializable data object Diagnostic : RootConfig
    @Serializable data class MockRunner(val mockId: String) : RootConfig
    @Serializable data class MockResult(val sessionId: String) : RootConfig
    @Serializable data object Vault : RootConfig
    @Serializable data object FormulaSheet : RootConfig
    @Serializable data object Progress : RootConfig
    @Serializable data object MoreApps : RootConfig
    @Serializable data object About : RootConfig
    @Serializable data object SupportDiagnostics : RootConfig
}

@Serializable
enum class DrillMode { Quick, Topic, Weak, Review }
```

```kotlin
@Serializable
sealed interface TabConfig {
    @Serializable data object Home : TabConfig
    @Serializable data object Learn : TabConfig
    @Serializable data object Practice : TabConfig
    @Serializable data object Settings : TabConfig
}
```

Rules:

- `RootComponent` holds `ChildStack<RootConfig, RootChild>`. Tab switching uses a nested `ChildStack<TabConfig, TabChild>` with `bringToFront`; it must not grow the root stack.
- Every pushed route must show a visible back affordance in its `TopAppBar`, and Android system back must pop exactly one level.
- iOS: every pushed route must support interactive leading-edge swipe-back that follows the finger and cancels correctly. Root must never pop.
- Android: back at the root tab shows an exit confirmation dialog. Back inside a tab pops that tab's stack. Cancel never closes the app.
- No string-based or boolean-based navigation. No navigation inside a ViewModel — emit a typed `Effect` and let the component navigate.
- State survives rotation, resize, and tab switching: selected tab, scroll position per tab, pager page, current drill question, and mock answers.

## 5. Feature contract

Every feature follows this shape. Names are fixed; do not rename `Action` to `Intent`.

```kotlin
data class DrillState(
    val phase: Phase = Phase.Loading,
    val question: QuestionUi? = null,
    val selectedChoiceId: String? = null,
    val revealed: Boolean = false,
    val index: Int = 0,
    val total: Int = 10,
    val correctCount: Int = 0,
    val remainingSeconds: Int = 60,
    val error: UiError? = null,
) {
    enum class Phase { Loading, Empty, Content, Error, Finished }
}

sealed interface DrillAction {
    data object Retry : DrillAction
    data class Choose(val choiceId: String) : DrillAction
    data object Next : DrillAction
    data object Tick : DrillAction
    data object Quit : DrillAction
}

sealed interface DrillEffect {
    data class OpenResult(val sessionId: String) : DrillEffect
    data object RequestQuitConfirmation : DrillEffect
}
```

- ViewModel exposes `StateFlow<State>` and `onAction(Action)`. One-shot results go through `SharedFlow<Effect>`, consumed lifecycle-aware in the component.
- Never put a consume-once boolean in `UiState`.
- No `HttpClient`, repository, or SDK instance constructed inside a `@Composable`.
- `UiError` is a closed set: `Offline`, `Timeout`, `NotFound`, `Corrupt`, `Unknown(code)`. No raw exception text ever reaches the UI.

```kotlin
sealed interface UiError {
    data object Offline : UiError
    data object Timeout : UiError
    data object NotFound : UiError
    data object Corrupt : UiError
    data class Unknown(val code: String) : UiError
}
```

## 6. Shared component inventory

Owner: A1. Feature agents consume these; they do not fork them.

| Component | Signature (essentials) |
| --- | --- |
| `ReadinessRing` | `(percent: Int, band: Band, label: String, modifier)` |
| `StarBadge` | `(stars: Int, modifier)` — 1–5 filled stars, always paired with a caption explaining frequency |
| `DomainTile` | `(title, blurb, stars, progressPercent, onClick)` |
| `RuleCard` | `(title, rule, body, trap, example, onOpen)` — the card reader unit |
| `TrapCallout` | `(text)` — accent-tinted, single line, no icon-only meaning |
| `ExampleBlock` | `(text)` — `surfaceVariant` background, code style when it contains operators |
| `ChoiceRow` | `(id, text, state: ChoiceState, onClick)` where `ChoiceState = Idle, Selected, Correct, Wrong, Dimmed` |
| `TimerRing` | `(remainingSeconds, totalSeconds, onExpire)` — pauses when the app is backgrounded |
| `CodePanel` | `(lines: List<CodeLine>, activeLine: Int?)` |
| `VarTable` | `(vars: List<VarRow>, changed: Set<String>)` |
| `StepControls` | `(step, totalSteps, playing, onPrev, onNext, onPlayPause, onReset)` |
| `SegmentedChips` | `(options, selected, onSelect)` |
| `StatBar` | `(label, value, total, tint)` |
| `EmptyState` | `(title, body, actionLabel?, onAction?)` |
| `ErrorState` | `(error: UiError, onRetry)` — localized copy per error |
| `LoadingState` | `()` — skeleton, no spinner-only screens |
| `StickyBottomBar` | `(content)` — respects navigation bar and keyboard insets |
| `SectionHeader` | `(title, trailing?)` |

## 7. Screen contracts

| Route | Purpose | Must contain | Primary actions | Effects | Required states |
| --- | --- | --- | --- | --- | --- |
| **Home** (tab) | Answer "am I ready, and what do I do for the next 15 minutes?" | Remote `news` banner (only when non-blank), `ReadinessRing` for Subject A and Subject B with band label, "Today 15 min" plan card with 3 concrete tasks, streak chip, "Continue" resume card, quick actions (`Drill 10`, `Cram sheet`) | `StartPlanItem`, `OpenResume`, `QuickDrill`, `OpenCram`, `Refresh` | `Navigate(RootConfig)` | Content, offline (cached), error with retry |
| **Learn** (tab) | Browse the high-yield map and start reading | Search field, filter chips (`All`, `A`, `B`, `Weakest`, `Due`), domain list with stars and per-domain progress | `Search`, `SelectFilter`, `OpenDomain` | `Navigate(TopicDetail)` | Content, empty search, error |
| **TopicDetail** | Read one topic's cards, then practise it | Topic title, stars, `examNote`, card list, "Drill this topic" bar, tracer list when the domain has tracers | `OpenCard`, `DrillTopic`, `OpenTracer`, `Back` | `Navigate(CardReader / Drill / TracerPlayer)` | Content, error |
| **CardReader** | Read cards one at a time with full attention | Horizontal pager of `RuleCard`, page indicator, "Got it" / "Review later" actions, bookmark | `Swipe`, `MarkKnown`, `MarkReview`, `Close` | `Close` | Content, error |
| **FormulaSheet** | 10-minute cram before the exam | Search, grouped formula list, large-text cram toggle | `Search`, `ToggleCram`, `Close` | `Close` | Content, empty search |
| **TracerPlayer** | Watch a program execute, one step at a time, then answer | `CodePanel` with active line, `VarTable` with changed highlight, optional array strip, `StepControls`, step note, "Answer" reveal | `Next`, `Prev`, `Play`, `Reset`, `Answer` | none (in-screen) | Content, error |
| **Drill** | Timed practice with instant feedback | `TimerRing`, stem, 4 `ChoiceRow`, reveal panel with rule-based explain, progress `index/total`, quit | `Choose`, `Next`, `Quit`, `Tick` | `RequestQuitConfirmation`, `OpenResult` | Loading, content, finished, error |
| **Diagnostic** | First-run placement: 15 mixed items in ~15 minutes, then seed the plan | Intro explaining what it does and that it can be skipped, then the drill surface, then a short result with the three weakest domains and the first today-plan | `Start`, `Skip`, `Choose`, `Next`, `Close` | `Close` | Intro, content, finished, error |
| **Practice** (tab) | Choose what to practise | Mock list (paper, duration, last score), "Quick drill", "Weak areas", "Review due", "Mistake vault" rows, attempt history | `StartMock`, `QuickDrill`, `WeakDrill`, `OpenVault`, `OpenHistory` | `Navigate(...)` | Content, empty (no attempts yet), error |
| **MockRunner** | Sit a full timed paper | Sticky timer, question, 4 choices, question grid sheet, flag toggle, submit with confirmation | `Choose`, `Flag`, `Jump`, `Submit` | `OpenResult`, `ConfirmSubmit` | Content, error, time-expired |
| **MockResult** | Show the score against the real 60/100 bar and what to fix | Score, pass/fail vs 60, per-domain bars, time used, missed item list, "Retest misses" | `RetestMisses`, `Close` | `Navigate(Drill / Vault)` | Content |
| **Vault** | Re-attempt everything answered wrong | Grouped by error tag (`K/T/C/R/M`), item preview, retry all, per-group retry | `RetryAll`, `RetryGroup`, `OpenItem` | `Navigate(Drill)` | Content, empty ("no mistakes yet") |
| **Progress** | Show trajectory and weak domains | Per-domain mastery bars, accuracy trend (last 14 days), error-tag breakdown, readiness history | `Close` | `Close` | Content, empty |
| **Settings** (tab) | Everything configurable, in the studio-required order | 1) iOS update notice (only when `donate == true` and remote > installed), 2) share/feedback card, 3) Light/Dark, 4) English/Burmese, 5) study settings (daily goal, strict timer, reset progress), 6) Share App, 7) More apps, 8) About App with installed version, 9) Support diagnostics with one `Copy error log` button, 10) Donation per platform policy, 11) Contact: Messenger + Telegram | `SetTheme`, `SetLanguage`, `ShareApp`, `OpenMoreApps`, `OpenAbout`, `CopyErrorLog`, `OpenDonation`, `OpenContact`, `ResetProgress` | `OpenUrl`, `ShareSheet`, `ShowSnack` | Content; donation hidden on iOS when policy says hide |
| **MoreApps** | Developer app catalog | Platform store links, cache, retry, empty/error states | `OpenApp`, `Retry` | `OpenUrl` | Content, empty, error |
| **About** | Name, purpose, installed version + build, copyright, AI notice link | Static content + installed artifact metadata | `Close`, `OpenAiNotice` | `Close` | Content |
| **SupportDiagnostics** | Explain and export the encrypted report | One-line explanation, single `Copy error log` button, no confirmation step | `CopyErrorLog` | `ShowSnack` | Content, error (encryption failure — never plaintext fallback) |

Cross-cutting rules:

- The Home `news` banner appears only when trimmed `news` is non-blank, and is never tied to `donate`.
- Stars are always accompanied by the caption "historical repeat frequency, not official weight".
- Every score screen states the pass bar explicitly: 60/100 per subject.
- Readiness is labelled an estimate, never a guarantee.
- No screen may show an error without a retry affordance, except the mock result screen.

## 8. Localization — two layers, two rules

This app has **two language layers**. Do not confuse them.

### 8.1 UI chrome — bilingual, mandatory

Buttons, tab labels, screen titles, dialogs, empty/error copy, settings rows, accessibility labels.

- One catalog, key naming `feature.element.role` — `home.readiness.title`, `drill.quit.confirmBody`, `settings.support.copyErrorLog`.
- English and Burmese keys must match exactly. A missing Burmese key fails the build check.
- The first-launch chooser is blocking: `English` / `မြန်မာ (Burmese)`, `onDismissRequest = {}`, preference written before the dialog closes, changeable later in Settings.
- Burmese UI strings expand 20–40% over English. Never fix a height; let text wrap. Never end a user-facing string with `...` as a final state — use an expand affordance.
- Numbers stay Western Arabic numerals in both locales; exam scores print as `60/100`.

### 8.2 Learning content — Burmese only

Rule cards, item stems, choices, explanations, tracer step notes, formula notes.

- Content is authored in Burmese and rendered in Burmese **regardless of UI locale**. A learner who selects English gets English buttons over Burmese teaching. That is intended and correct: the audience is Burmese.
- The renderer resolves content text as: `en` if the UI locale is English **and** `en` is present, otherwise `my`. In v1 no content has `en`, so `my` always wins.
- Never machine-translate content at runtime. Never fall back to English when a Burmese string is missing — a missing `my` is a content bug that must fail validation, not be papered over.
- Technical terms keep their English form inside the Burmese sentence (`normalization`, `deadlock`, `RAID 5`). Pseudocode and formulas stay as the exam prints them.
- Content layouts must be designed for Burmese: no fixed heights, no single-line assumptions, no `maxLines = 1` on a body field.

### 8.3 Required compliance strings (A7)

Language chooser actions (`English`, `မြန်မာ (Burmese)`), the share/feedback heading `Appက သုံးလို့ကောင်းရင် ဝေမျှပေးပါ။` plus its approved body copy from `remote-config-and-ui.md`, `Copy error log`, `Support diagnostics`, `More apps`, `Share App`, `About App`, `Messenger`, `Telegram`.

## 9. Accessibility

- Every interactive element has a label, a role, and its state. Icons never carry meaning alone.
- Reading order follows visual order. Decorative images are excluded from semantics.
- `TimerRing` announces the remaining time politely at 10, 5, 1 minutes and 30 seconds — never every tick.
- Correct/wrong feedback is not colour-only: it also changes the icon and appends text.
- Large text (200%) must not clip: verify Home, Learn, CardReader, Drill, Settings.
- All screens support screen reader navigation and 48dp/44dp targets.
- Reduced motion disables the tracer auto-play animation and uses instant step changes.

## 10. Platform boundary (`expect/actual`)

Thin declarations only. No business logic in platform code.

| Declaration | Android | iOS |
| --- | --- | --- |
| `KeyValueStore` | Atomic file write in `filesDir` (temp + rename) | Atomic file write in Application Support |
| `SecureStore` | Keystore-backed AES-GCM | Keychain-backed AES-GCM |
| `AppInfo` | `PackageInfo` versionName + versionCode | Bundle short version + build |
| `ShareLauncher` | `ACTION_SEND` chooser | `UIActivityViewController` |
| `UrlOpener` | `ACTION_VIEW` with validation | `UIApplication.open` with validation |
| `Clock` | `System.currentTimeMillis` | `NSDate` |
| `AppUpdater` | Play Core in-app update check | no-op |
| `TrackingGate` | no-op | ATT status check + request, awaited |
| `IntegritySignal` | typed local signals | typed local signals |
| `Haptics` | `HapticFeedback` | `UIImpactFeedbackGenerator` |

Startup ordering on iOS is fixed by `AGENTS.md` §9 (ATT first, then analytics, then ads). Android runs the local integrity gate before ads, analytics, or permission prompts.

## 11. Content loading

- `ContentRepository` reads `manifest.json` once at startup, then domain files lazily on first use, and caches in memory.
- Content text resolves through the §8.2 rule. The manifest declares `contentLanguage: "my"`; the renderer never substitutes English.
- A parse failure is `UiError.Corrupt` with a retry, never a crash. One bad shard must not blank the app: the domain shows an error state while the rest stays usable.
- `contentVersion` is displayed in About so a support report can identify the content build.
- Content is read-only. Learner state never writes back into bundled files.
