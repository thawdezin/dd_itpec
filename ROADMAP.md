# ROADMAP.md — ITPEC FE Pass Companion

**Read first:** [`AGENTS.md`](AGENTS.md) · [`PROJECT.md`](PROJECT.md) · [`docs/UI_CONTRACT.md`](docs/UI_CONTRACT.md) · [`docs/CONTENT_SCHEMA.md`](docs/CONTENT_SCHEMA.md)

This document is the shared plan for multiple agents. It defines what is built, in what order, who owns it, and what "done" means. Task IDs are stable — cite them in handoffs.

---

## 1. The thesis

**The app is not a textbook. It is a passing machine.**

A learner who has 20 minutes on a bus should be able to open the app, be told exactly what to do, do it, and see their readiness move. Anything that does not shorten the path to 60/100 on both papers does not ship in v1.

Three rules protect that thesis:

1. **Every screen must pay rent.** If a screen does not teach a rule, drill a rule, or report readiness, it is out.
2. **The content budget is a hard cap, not a target.** A card that needs 4 minutes is two cards. A topic that needs 30 minutes is a chapter this app refuses to have.
3. **Passing is the only metric that matters.** Streaks and scores exist to serve readiness, not to entertain.

And one language rule:

4. **The app explains in Burmese.** The learner is Burmese. Every explanation is written in Burmese, not translated into it. English survives only as exam terminology and pseudocode. UI chrome stays bilingual so the app is navigable either way, but a learner who reads only Burmese must never hit a wall (D-07).

### Anti-scope (explicitly refused in v1)

No accounts, no login, no cloud sync, no leaderboards, no social feed, no chat, no AI tutor, no video, no audio lessons, no desktop or web target, no paid tier, no verbatim official questions, no gamification currency.

Each of these would double the build or dilute the promise. Revisit only after a release ships and real learners ask for it.

## 2. What the learner is actually facing

| | Subject A | Subject B |
| --- | --- | --- |
| Format | 60 multiple choice | 20 questions: 16 pseudocode, 4 security scenario |
| Time | 90 minutes | 100 minutes |
| Pace | 90 seconds per question | 5 minutes per question |
| Pass bar | 60/100 | 60/100 |
| Failure mode | Running out of time, weak topics skipped | Cannot trace code fast enough, misreads the scenario |

Both papers must pass. A learner who is strong on A and weak on B fails. This is why the app tracks **two readiness numbers**, not one, and why the tracer is a first-class feature rather than a bonus.

Topic flow in Subject A is stable: math/logic → hardware/OS → database → network → security → software engineering → management → strategy/business. Mocks follow that order so practice matches the real paper's fatigue curve.

*Confirm the Subject B duration against the current official outline before store submission — the study material in `~/StudioProjects/itpec/` says 100 minutes; the app must not state a wrong duration.*

## 3. Success criteria

**Learning outcomes (primary)**

- A learner can complete the full high-yield core in **under 4 hours** of reading.
- A learner can reach a first full mock attempt in **under 10 hours** of total study.
- Every wrong answer produces a recorded rule-level explanation and a scheduled retry.
- The app can state, per subject, an estimated readiness number and what would raise it most.
- **A learner who reads Burmese but no English can use the entire app** — every rule, explanation, and tracer note is in Burmese. English appears only as exam terminology.

**Product quality (secondary)**

- Cold start to usable Home in under 2 seconds on a mid-range Android device with no network.
- Zero network dependency for learning. Airplane mode changes nothing except the news banner and update check.
- Every screen readable at 200% text with no clipping, in both UI languages, with Burmese content.
- No crash in the 30-minute mock path: background, rotate, kill, resume, submit.

**Explicitly not claimed**

- No "guaranteed pass". The app shows an estimate with its method disclosed and the real 60/100 bar always visible.

## 4. The learning loop

Five loops, in order of value:

1. **Read a rule (90 seconds).** One card = one rule + the trap + a micro-example. Stars tell the learner what repeats most.
2. **Trace a program (3 minutes).** Step through pseudocode, watch variables change, then answer the question the trace proves. This is the single highest-leverage feature for Subject B.
3. **Drill a question (60–90 seconds).** Timed, instant feedback, rule-level explanation, one error tag recorded.
4. **Review mistakes (spaced).** Every miss returns at 10 minutes, 1 day, 3 days, 7 days, 21 days. The vault is generated, not hand-maintained.
5. **Sit a mock (90–100 minutes).** Full paper, real timer, score against 60, per-domain breakdown, misses routed into the vault.

Home answers "what do I do for 15 minutes?" by composing loops 1, 3 and 4 into three concrete tasks.

## 5. Content budget

| Artifact | Count | Time each | Total |
| --- | --- | --- | --- |
| Topic cards | 192 across 64 topics | 60–90 s | ~4 h |
| Formula / trap sheet | ~120 entries in 10 groups | — | 10 min cram |
| Drill items | 600 | 60–90 s | ~13 h (spread over weeks) |
| Tracer exercises | 60 | 2–4 min | ~3 h |
| Mock papers | 3 × Subject A, 2 × Subject B | 90 / 100 min | ~7 h |

Per-domain quotas are fixed in [`docs/CONTENT_SCHEMA.md`](docs/CONTENT_SCHEMA.md) §2. A shard that misses its quota fails validation.

**All 192 cards and 600 items are authored in Burmese**, with English only for exam terms and pseudocode. Budgets are character counts (Burmese word counting is unreliable): a card is 440–680 characters, roughly 60–90 seconds of reading. That is why the budget is enforceable and why a card that overflows is split, not stretched.

## 6. Screen map

```
Tabs (single Scaffold, NavigationBar)
├── Home        readiness A + B · today's 15 min · streak · resume · news
├── Learn       search · filters · domain list → TopicDetail → CardReader
│                                            → FormulaSheet
│                                            → TracerPlayer
├── Practice    mocks · quick drill · weak areas · review due · vault · history
└── Settings    update notice · share card · theme · language · study prefs
                · Share App · More apps · About · Support diagnostics
                · Donation · Contact
```

Pushed routes: `TopicDetail`, `CardReader`, `TracerPlayer`, `Drill`, `Diagnostic`, `MockRunner`, `MockResult`, `Vault`, `FormulaSheet`, `Progress`, `MoreApps`, `About`, `SupportDiagnostics`.

**First run.** A new learner has no data, so readiness is 0 and the today plan has no weak topic to target. The Home empty state therefore offers a 15-item, ~15-minute **diagnostic** (or skip). The diagnostic seeds initial mastery, produces a first readiness estimate, and names the three weakest domains — which is what makes the very first Home visit useful instead of blank.

Tab naming is a recorded deviation from the studio default (`Home, Explore, More, Settings`) — see `PROJECT.md` D-02. The developer app catalog keeps its required behavior at Settings → More apps.

## 7. Architecture in one page

```
Compose Screen ──Action──▶ ViewModel ─────────────▶ Repository ──▶ DataSource
      ▲                      │                          │              │
      └── State / Effect ────┘        optional UseCase ─┘        (content JSON,
                                                              StudyStore, Ktor)
```

- **Feature-first.** `features/<feature>/{presentation, domain, data}`. Shared infrastructure only in `core/`.
- **Repository by default.** Content, study state, remote config, diagnostics all sit behind a repository. No screen touches a file, a Ktor client, or a JSON parser.
- **UseCase only where it is real:** `ComputeReadiness`, `GradeAnswer`, `BuildTodayPlan`, `AssembleMock`. Everything else is pass-through and does not get a class.
- **Decompose** owns the stack, lifecycle, and restoration. Navigation is a typed `Effect`, never a ViewModel side effect.
- **Manual DI** via a single `AppDependencies` object created at the root. No DI framework in v1 — it would add a dependency to an alpha build system for no benefit at this size.
- **Persistence** is an atomic JSON file store (`KeyValueStore` `expect/actual`) with `schemaVersion` and forward migration (D-04).
- **Content** is bundled JSON read through Compose Resources. No compile-time content, no runtime download.

### The four algorithms

**Readiness (per subject).** Shown as a percentage with its band, always labelled an estimate.

```
coverage = Σ(starWeight × topicMastery) / Σ(starWeight)      // starWeight = stars of the topic
accuracy = weighted correct ratio over the last 200 answers   // last 50 answers weighted ×2
speed    = share of answers answered within targetSeconds
readiness = round(100 × (0.50 × coverage + 0.35 × accuracy + 0.15 × speed))
```

Bands: `<50` Not ready · `50–64` Borderline · `65–79` Likely pass · `≥80` Safe. The band copy must repeat the real bar: 60/100.

`topicMastery` = share of the topic's cards marked known, adjusted down by the topic's recent wrong-answer rate.

**Spaced repetition.** Leitner boxes with fixed intervals: `0 → 10 min → 1 day → 3 days → 7 days → 21 days`. Correct advances one box (max 5). Wrong resets to box 1 and increments `lapses`. "Due" means `dueAt <= now`.

**Mock blueprint.** Subject A (60): math 8 · algo 6 · arch 8 · db 7 · net 7 · sec 7 · se 7 · mgmt 10, ordered by the exam's topic flow. Subject B (20): 16 `pcode` + 4 `secb`.

**Today plan.** Three slots, chosen in this order: (1) due reviews, capped at 8 items; (2) the weakest topic by mastery×star; (3) one uncovered high-star card set or one tracer. If nothing is due and everything is covered, the plan degrades to a 10-item mixed drill. The plan is deterministic for a given day so the card does not reshuffle on every recomposition.

## 8. Agents and waves

| Code | Role | Owns (see `AGENTS.md` §4.1 for exact globs) | Active in |
| --- | --- | --- | --- |
| **A0** | Integrator / Architect | Contracts, build config, `app/`, `navigation/`, `tools/`, root docs, all merges | W0, W3, W4 |
| **A1** | Core Platform | theme, storage, logging, security, `core/ui`, fonts, resources, platform actuals | W1, W2 |
| **A2** | Data & Remote | Ktor, `apps.json`, remote config policy, `features/appconfig` | W1, W3 |
| **A3** | Learn | content repository, Learn tab, TopicDetail, CardReader, FormulaSheet | W2 |
| **A4** | Tracer | tracer model, player, step engine, answer flow | W2 |
| **A5** | Practice | drill, mock, results, vault, SRS | W2 |
| **A6** | Home & Progress | readiness, today plan, streak, stats | W2 |
| **A7** | Settings & Support | settings, language, donation, more apps, diagnostics UI | W2, W3 |
| **A8** | QA | tests, a11y audit, device matrix, verification doc | W3, W4 |
| **C1–C10** | Content | one domain each: cards, items, formulas, tracers — **authored in Burmese** | W1, W2 |

Coordination between agents happens in [`AGENT_CHAT.md`](AGENT_CHAT.md): one bulletin maintained by A0, plus an append-only message log with agent-scoped IDs. Claims, contract change requests, blockers, and handoffs all go there. Status stays in `docs/PROGRESS.md`; decisions stay in `PROJECT.md`. Three files, three jobs — do not mix them.

```
W0  foundation ──▶ W1  infrastructure + content (cards) ──▶ W2  features + content (items)
                                                                    │
                                                          W3  compliance ──▶ W4  verification
```

**Serial gates.** W0 is A0-only. No feature work starts on a red build. W4 does not start until W3 compliance items are either done or explicitly recorded as `Not verified` with a blocker.

**Parallelism.** W1 runs A1, A2 and all ten content agents at once. W2 runs A3–A7 at once because they only share the frozen contracts. Content agents never touch Kotlin; feature agents never touch content JSON.

**Critical path.** `W0-05 toolchain spike → W0-07 navigation → W1-01 storage → W2-11 drill engine → W2-13 mock runner → W3-02 ATT ordering → W4-02 device matrix`. If any of these slips, the release slips.

## 9. W0 — Foundation (A0, serial)

Exit gate: `./kotlin build` green, four tabs navigate with correct insets, language chooser blocks first launch, validator runs, contracts frozen.

| ID | Task | Depends | Output | Done when |
| --- | --- | --- | --- | --- |
| W0-01 | Project decisions recorded | — | `PROJECT.md` | ✅ done — decisions D-01…D-06 and open questions listed |
| W0-02 | Studio policy blocks merged | — | `AGENTS.md` | ✅ done — five blocks copied verbatim, no duplication |
| W0-03 | AI notice + security policy | — | `AI_USAGE_POLICY.md`, `SECURITY.md` | ✅ done — canonical English text, links present |
| W0-04 | Contracts frozen | — | `docs/CONTENT_SCHEMA.md`, `docs/UI_CONTRACT.md` | ✅ done — `contractVersion: 2` |
| W0-05 | **Toolchain spike** | — | `shared/module.yaml`, `libs.versions.toml` | `$kotlin.serialization.json` + `settings.kotlin.serialization: enabled` + Decompose dependency resolve; a bundled file is read at runtime on Android emulator **and** iOS simulator; `./kotlin build` green |
| W0-06 | Package restructure + DI | W0-05 | `app/AppDependencies.kt`, `app/AppRoot.kt` | Demo `Greeting`/`Platform` removed; `AppDependencies` created once at root; no composable constructs a dependency |
| W0-07 | Navigation skeleton | W0-06 | `navigation/**` | `RootComponent`, `ChildStack`, `TabsComponent` with 4 placeholders; visible back on pushed routes; iOS edge-swipe-back works; Android root back shows exit confirmation |
| W0-08 | Theme + font + i18n + language chooser | W0-06 | `ui/theme/**`, `composeResources/font/padauk.ttf`, string catalog | Padauk SHA-256 matches the canonical asset; light/dark verified by screenshot; blocking EN/MY chooser persists and is changeable in Settings |
| W0-09 | Tooling scripts | — | `tools/validate_content.py`, `tools/scan_sensitive_output.sh`, `tools/verify.sh` | Validator catches a deliberately broken shard; scanner flags a planted `println`; `verify.sh` runs build + test + both |
| W0-10 | Progress + verification docs | — | `docs/PROGRESS.md`, `docs/VERIFICATION.md` | Templates in place, A0 is the only writer |

## 10. W1 — Infrastructure and content (parallel)

### A1 · Core Platform

| ID | Task | Depends | Output | Done when |
| --- | --- | --- | --- | --- |
| W1-01 | `KeyValueStore` + atomic file store | W0-06 | `core/storage/**`, `src@android`, `src@ios` | Temp-write + rename; corruption returns defaults; unit tests for round-trip, missing file, truncated file, concurrent write |
| W1-02 | `StudyStore` repository | W1-01 | `core/storage/StudyStore.kt` | `schemaVersion` + forward migration; answer log bounded to 2,000; write debounced; single-writer mutex; migration test |
| W1-03 | Debug logger + error journal core | W1-01 | `core/logging/**` | Allow-listed typed events only; no `Any`/`Throwable` parameter; release sink is a compile-time no-op; journal groups by fingerprint, sorts `severity → count → lastSeen → code`, caps groups/bytes/age |
| W1-04 | AEAD + export envelope | W1-03 | `core/security/**` | Per-install key in Keystore/Keychain; AES-GCM with unique nonce and AAD; versioned envelope with key ID; tamper/wrong-key/rotation tests; no shared passphrase anywhere |
| W1-05 | Shared UI batch 1 | W0-08 | `core/ui/**` | `EmptyState`, `ErrorState`, `LoadingState`, `StarBadge`, `SectionHeader`, `SegmentedChips`, `StatBar`; all use tokens; large-text screenshot checked |
| W1-06 | Insets, system bars, dark mode | W0-08 | `core/ui/Insets.kt`, `MainActivity` | `enableEdgeToEdge` single owner with explicit light/dark bar styles; no content under status bar, cutout, nav bar, home indicator; four-tab screenshot proves no gap above the nav bar |
| W1-07 | AI notice resource + pointers | W0-03 | `composeResources/files/AI_SECURITY_NOTICE.txt`, entry-point comments | UTF-8 plain text, canonical wording, pointer comment in app entry and security module |

### A2 · Data & Remote

| ID | Task | Depends | Output | Done when |
| --- | --- | --- | --- | --- |
| W1-08 | Ktor client | W0-05 | `core/network/**` | One shared client for app lifetime; `ContentNegotiation` + `ignoreUnknownKeys`; engine deps in the correct source sets; typed timeout/connectivity/non-2xx errors |
| W1-09 | `apps.json` DTO + policy | W1-08 | `features/appconfig/data/**` | Forward-compatible nullable DTO; semantic version comparator (`1.10.0 > 1.9.0`, uneven segments, malformed); donation visibility policy (Android always, iOS true-only, string `"true"` is not true); news visibility `!isNullOrBlank()`; all tested |
| W1-10 | Remote config repository | W1-09 | `features/appconfig/data/**` | Last-known-good cache with fetch time; fresh valid response authoritative (a fresh `false`/blank hides, it does not merge back); retry with backoff; no request per recomposition; safe defaults when no cache |
| W1-11 | App config wiring | W1-10 | `features/appconfig/presentation/**` | Home banner and Settings update notice consume one state; fetch happens at app start / lifecycle point, not per screen |

### C1–C10 · Content, milestone 1 (cards)

One task per domain, all independent, all depending only on `W0-04` and `W0-09`.

| ID | Domain | Output | Done when |
| --- | --- | --- | --- |
| W1-C1 | `math` | `domains/math.json` | 6 topics / 18 cards, validator clean |
| W1-C2 | `algo` | `domains/algo.json` | 7 / 21 |
| W1-C3 | `arch` | `domains/arch.json` | 8 / 24 |
| W1-C4 | `db` | `domains/db.json` | 6 / 18 |
| W1-C5 | `net` | `domains/net.json` | 6 / 18 |
| W1-C6 | `sec` | `domains/sec.json` | 6 / 18 |
| W1-C7 | `se` | `domains/se.json` | 6 / 18 |
| W1-C8 | `mgmt` | `domains/mgmt.json` | 7 / 21 |
| W1-C9 | `pcode` | `domains/pcode.json` | 8 / 24 |
| W1-C10 | `secb` | `domains/secb.json` | 4 / 12 |

Card quality is judged against `CONTENT_SCHEMA.md` §5, §6 and §13 — character budgets, one rule per card, a real trap, a concrete example, and Burmese that reads like a tutor talking.

**Pilot gate `W1-G1`.** The first delivered shard (`db`, small and high-yield) is reviewed by the owner before the other nine are accepted. If the register, depth, or Burmese quality is wrong, we fix it once instead of ten times. A0 posts the verdict in `AGENT_CHAT.md` as an `ANSWER` on that shard's `HANDOFF`. Do not start `W2-C*` items until the pilot verdict is in.

## 11. W2 — Features and content (parallel)

### A3 · Learn

| ID | Task | Depends | Output | Done when |
| --- | --- | --- | --- | --- |
| W2-01 | Content repository | W1-05, W1-C1…C8 | `features/learn/data/**` | Manifest parsed once; domains loaded lazily and cached; one corrupt shard shows `Corrupt` for that domain only; no crash; loading time measured |
| W2-02 | Learn tab | W2-01 | `features/learn/presentation/LearnScreen.kt` | Search, filters (`All/A/B/Weakest/Due`), domain list with stars and progress; empty-search and error states; scroll position survives tab switch |
| W2-03 | TopicDetail | W2-02 | `.../TopicDetailScreen.kt` | Title, stars with the frequency caption, `examNote`, card list, drill bar, tracer list; back pops one level |
| W2-04 | CardReader | W2-03 | `.../CardReaderScreen.kt` | Horizontal pager, page indicator, known/review actions persisted, bookmark; large text does not clip; swipe-back does not fight the pager |
| W2-05 | Formula sheet | W2-01 | `features/learn/**` | Grouped list, search, cram toggle (larger text, no chrome); empty search state |
| W2-06 | Card progress + due filter | W2-04, W1-02 | `features/learn/domain/**` | `topicMastery` computed and consumed by Learn filters and Home readiness; unit tested |

### A4 · Tracer

| ID | Task | Depends | Output | Done when |
| --- | --- | --- | --- | --- |
| W2-07 | Tracer model + loader | W1-C9, W2-01 | `features/tracer/data/**` | Tracer files parsed and validated at load; a malformed tracer is skipped with a recorded error, not a crash |
| W2-08 | TracerPlayer UI | W2-07, W1-05 | `features/tracer/presentation/**` | `CodePanel` with active line, `VarTable` with changed highlight, array strip, `StepControls` (prev/next/play/reset); playback speed control; reduced-motion path |
| W2-09 | Answer flow | W2-08 | `.../**` | Answer reveal after the last step (or on demand), explain shown, result recorded with error tag; cannot answer before at least one step |
| W2-10 | Tracer entry points | W2-09, W2-03 | `features/tracer/**` | Tracer list appears on `pcode`/`algo` topics and in Practice → weak areas |

### A5 · Practice

| ID | Task | Depends | Output | Done when |
| --- | --- | --- | --- | --- |
| W2-11 | Drill engine + grading + SRS | W1-02, W1-C*, W2-01 | `features/practice/domain/**` | `GradeAnswer` updates SRS box, mastery, streak, bounded log; `AssembleMock` respects blueprint; both unit tested with fixtures |
| W2-12 | Drill UI | W2-11 | `features/practice/presentation/Drill*` | Timer ring pauses on background, instant feedback, rule-level explain, progress, quit confirmation, finished state → result |
| W2-13 | Mock runner | W2-11 | `.../MockRunner*` | 90/100 minute timer, question grid with flag/jump, answers survive process death and rotation, submit confirmation, auto-submit on expiry |
| W2-14 | Mock result | W2-13 | `.../MockResult*` | Score vs 60/100, pass/fail, per-domain bars, time used, missed list, "retest misses" routes into drill |
| W2-15 | Mistake vault | W2-11 | `features/practice/**` | Grouped by `K/T/C/R/M`, retry all and per-group, empty state when nothing is wrong |
| W2-16 | Practice tab + history | W2-12…15 | `.../PracticeScreen.kt` | Mock list with last score, quick/weak/due entries, attempt history; empty state for a new learner |

### A6 · Home and Progress

| ID | Task | Depends | Output | Done when |
| --- | --- | --- | --- | --- |
| W2-17 | `ComputeReadiness` | W2-06, W2-11 | `features/home/domain/**` | Formula from §7 implemented and unit tested with boundary cases (no data, all correct, all wrong, mixed, stale data) |
| W2-18 | `BuildTodayPlan` | W2-17 | `features/home/domain/**` | Deterministic per day; three slots; degrades gracefully when nothing is due; tested |
| W2-19 | Home screen | W2-17, W2-18, W1-11 | `features/home/presentation/**` | Two readiness rings with bands and the estimate disclaimer, news banner only when non-blank, today plan card, streak, resume, quick actions; first-run empty state offers the diagnostic or skip; offline path works from cache |
| W2-20 | Progress screen | W2-17 | `features/progress/**` | Per-domain mastery, 14-day accuracy trend, error-tag breakdown, readiness history; empty state |
| W2-21 | Streak + stats | W2-11 | `features/progress/**` | Streak advances once per local day, survives timezone change and clock skew, resets correctly; tested |
| W2-28 | First-run diagnostic | W2-11, W2-17 | `features/practice/**` | 15 items across the highest-star topics, skippable, resumable, produces initial mastery + readiness + three weakest domains; result copy states it is an estimate; no item repeats within the diagnostic |

### A7 · Settings and Support

| ID | Task | Depends | Output | Done when |
| --- | --- | --- | --- | --- |
| W2-22 | Settings skeleton + order | W0-07, W1-05 | `features/settings/presentation/**` | Required order from `UI_CONTRACT.md` §7; no item missing, none reordered |
| W2-23 | Theme + language wiring | W2-22, W0-08 | `features/settings/**` | Preference persists and applies before first frame; language change re-renders without restart |
| W2-24 | Share, About, Contact, Donation | W2-22, W1-11 | `features/settings/**` | Native share sheet; About shows installed version + build + `contentVersion`; Messenger/Telegram actions open without showing the URL; donation visibility per platform policy with the full section hidden on iOS when false |
| W2-25 | More apps | W2-22, W1-11 | `features/settings/**` | Developer catalog with store links, cache, retry, empty and error states |
| W2-26 | Support diagnostics | W2-22, W1-03, W1-04 | `features/settings/**` | One visible `Copy error log` button, one tap copies the encrypted envelope, no confirmation, no preview, no plaintext fallback on encryption failure; system info is allow-listed only |
| W2-27 | Reset progress | W2-22, W1-02 | `features/settings/**` | Destructive confirmation with specific verb; clears study state only, never content or preferences; app usable immediately after |

### C1–C10 · Content, milestone 2 (items, formulas, tracers)

| ID | Domain | Output | Done when |
| --- | --- | --- | --- |
| W2-C1 | `math` | `items/math.json`, `formulas/math.json` | 60 items, quotas met, validator clean |
| W2-C2 | `algo` | `items/algo.json`, `formulas/algo.json`, `tracers/algo/*` | 60 items + 12 tracers |
| W2-C3 | `arch` | `items/arch.json`, `formulas/arch.json` | 60 items |
| W2-C4 | `db` | `items/db.json`, `formulas/db.json` | 60 items |
| W2-C5 | `net` | `items/net.json`, `formulas/net.json` | 60 items |
| W2-C6 | `sec` | `items/sec.json`, `formulas/sec.json` | 60 items |
| W2-C7 | `se` | `items/se.json`, `formulas/se.json` | 60 items |
| W2-C8 | `mgmt` | `items/mgmt.json`, `formulas/mgmt.json` | 60 items |
| W2-C9 | `pcode` | `items/pcode.json`, `tracers/pcode/*` | 80 items + 48 tracers |
| W2-C10 | `secb` | `items/secb.json`, `formulas/secb.json` | 40 items, scenario chain style |

After all ten land, A0 composes `mocks/mockA1..A3` and `mocks/mockB1..B2` with frozen `itemIds`, then re-runs validation.

## 12. W3 — Compliance and release readiness

| ID | Task | Owner | Depends | Done when |
| --- | --- | --- | --- | --- |
| W3-01 | Android Play Core in-app update | A2 | W0-06 | Lifecycle-aware check at a session point, flexible/immediate flow, resume on `DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS`, no crash on devices without Play; verified on Play internal testing |
| W3-02 | Firebase Analytics + iOS ATT ordering | A2 | Authorization in `PROJECT.md` | ATT is the first native prompt on a fresh install, awaited while app is active; analytics enabled only after it settles; `FIREBASE_ANALYTICS_COLLECTION_ENABLED = false` in `Info.plist`; `Package.resolved` committed; physical-device recording captured |
| W3-03 | AdMob-ready + UMP | A2 | W3-02, production IDs | Test IDs only in debug, production only in release, fail-closed selection, consent before init, frequency caps, no ad on screen from a connectivity event; `Package.resolved` committed |
| W3-04 | Android manifest hardening | A0 | W0-07 | Only the launcher activity exported; backup rules reviewed; cleartext disabled; merged-manifest audit recorded; release shrinking enabled with narrow keep rules only |
| W3-05 | Launcher icons light/dark | A1 | W0-08 | Transparent foreground, no seam, adaptive + API 26+ night qualifier, physical launcher Light→Dark→Light verified |
| W3-06 | `apps.json` record | A0 | Authorization | `dditpec` record added with all required fields, JSON valid, unique ID, deployed endpoint re-fetched and verified; local change and deployment reported separately |
| W3-07 | Store preparation | A0 | — | Privacy policy URL, screenshots for phone + tablet in both languages, descriptions, privacy answers consistent with actual data use |
| W3-08 | Security + zero-output verification | A8 | W3-04 | Source scan clean; device console capture zero app output across launch, drill, mock, offline, resume, error; artifact inspection finds `AI_SECURITY_NOTICE.txt` |
| W3-09 | Accessibility + Burmese overflow audit | A8 | W2-* | Every screen at 200% text, screen reader pass, 48dp/44dp targets, no `...`-truncated final state, contrast checked in both themes |
| W3-10 | State preservation matrix | A8 | W2-13 | Tab, scroll, pager page, drill question, mock answers survive rotate, resize, background, process death |
| W3-11 | Performance pass | A8 | W2-* | Cold start < 2 s offline; drill question swap < 100 ms; tracer step < 50 ms; content memory measured and recorded |

### Explicitly not applicable in v1

Recorded so no agent reports these as "missing". Each becomes a task only if the triggering feature is added.

| Rule item | Status | Reason |
| --- | --- | --- |
| Gradle 9.5.1 + NDK `29.0.14206865` pins | `N/A — D-01` | Kotlin Toolchain build; no native code |
| `cloudflare-d1-r2-directory-storage.md` | `N/A` | No directory/catalog backend, no media upload |
| Android notification small icon | `N/A` | No notifications in v1 — no reminders, no foreground service, no FCM |
| Multi-endpoint internet reachability service | `N/A` | No user-facing "check internet" feature; the single `apps.json` fetch reports its own typed failure |
| Play Integrity / App Check / App Attest enforcement | `N/A` | No server and no protected remote operation in v1 |
| `security-block-ui.md` hard-block screen | `N/A` | No hard-block security state in v1; typed risk reasons exist but do not gate the app |
| Screenshot/recording protection | `N/A` | No sensitive screen; support-report content hides on background instead |

## 13. W4 — Verification and handoff

| ID | Task | Owner | Done when |
| --- | --- | --- | --- |
| W4-01 | Test suite completion | A8 | Parser, comparator, donation policy, news visibility, readiness, SRS, grading, mock assembly, migration, corruption recovery, ViewModel transitions, Decompose push/pop |
| W4-02 | Device matrix | A8 | Android 3-button + gesture, iPhone safe areas, iPad rotation, one Redmi/Xiaomi device; results recorded with model, OS, and screenshot |
| W4-03 | Delivery checklist walkthrough | A0 | Every item in `delivery-checklist.md` marked pass, `Not verified`, or `N/A — reason`; nothing silently skipped |
| W4-04 | Release report | A0 | Changed files, discovered IDs, commands run with results, verification evidence, blockers, follow-ups |

## 14. Verification matrix

| Area | Method | Owner | Blocking |
| --- | --- | --- | --- |
| Build | `./kotlin build` | A0 | yes |
| Unit tests | `./kotlin test` | A8 | yes |
| Content integrity | `python3 tools/validate_content.py` | A0 | yes |
| Zero sensitive output | `bash tools/scan_sensitive_output.sh` + device capture | A8 | yes |
| Insets / scaffold | four-tab screenshot, keyboard screen screenshot | A1 | yes |
| Navigation | push/pop, iOS swipe-back, Android back + exit confirm | A0 | yes |
| State preservation | rotate / resize / background / process death | A8 | yes |
| Localization | EN + MY on every screen, large text, no truncation | A8 | yes |
| Accessibility | screen reader, targets, contrast, reduced motion | A8 | yes |
| Remote config | valid, unknown fields, missing record, offline, stale cache | A2 | yes |
| Security | manifest audit, artifact inspection, AEAD tamper tests | A8 | yes |
| ATT ordering | physical iPhone/iPad fresh install, recording | A2 | yes |
| Ads | debug test IDs only, release fail-closed, UMP order | A2 | yes |
| Performance | cold start, drill latency, tracer step | A8 | no (recorded) |

## 15. Risk register

| # | Risk | Impact | Mitigation |
| --- | --- | --- | --- |
| R1 | Kotlin Toolchain is alpha; Decompose + serialization may not resolve cleanly | Blocks everything | W0-05 spike is the first task and has a defined fallback: migrate the build to Gradle 9.5.1 per the studio pin. Decide before any feature work. |
| R2 | Content volume (192 cards, 600 items, 60 tracers, bilingual) is the real long pole | Slips the release | Ten parallel owners, hard quotas, validator in CI, cards first so a usable app exists before the bank is full |
| R3 | Burmese quality degrades under volume — the risk that decides whether this product is usable at all | The app becomes unreadable for its only audience | Native-level authoring, the `W1-G1` pilot gate before scale, a per-shard read-aloud test, and a validator language gate that rejects English bodies. A shard that reads like a translation is rejected, not accepted with a note. |
| R4 | Tab deviation rejected | Rework of shell + docs | Fallback is relabel-only (`Learn → Explore`, `Practice → More`), no structural change |
| R5 | ATT / AdMob compliance gaps | App Review rejection | W3-02 and W3-03 are gated on physical-device verification, not simulator |
| R6 | No authorization for `apps.json` / Firebase | Release blocked | Recorded as unauthorized in `PROJECT.md`; tasks stay pending with an explicit blocker note |
| R7 | Scope creep toward "ultimate" features | Dilutes the promise, delays release | Anti-scope list in §1 is a contract; adding a feature requires removing one |
| R8 | Single-font typography hurts pseudocode readability | Tracer becomes harder to read | Line numbers + indent levels instead of column alignment; verify at 200% text before W2-09 is closed |
| R9 | Mock reuses items across papers, learner memorises | Inflated readiness | Mocks are frozen and numbered; readiness weights accuracy over the last 200 answers, not the best score |

## 16. Global definition of done

Every task, without exception, satisfies `AGENTS.md` §4.6. A task that cannot verify an item reports `Not verified` with the reason — never a pass.

## 17. How to start

**If you are A0 (single agent, serial path):** run W0-05 first. Do not touch a feature until `./kotlin build` is green with serialization, Decompose, and a resource read working on both platforms. Then W0-06 → W0-07 → W0-08 → W0-09, then hand off.

**If you are a content agent:** read `docs/CONTENT_SCHEMA.md` and the source material in `~/StudioProjects/itpec/` (`ITPEC_FE_2024_2026_STUDY_GUIDE_MM.md` for the high-yield map, `ITPEC_FE_Notes/<domain>.md` for stars and theory, `ITPEC_FE_Exam_Hacks_MM/` for speed patterns). Take exactly one domain, claim it in `AGENT_CHAT.md`, and **write in Burmese** — English terms only where the exam prints them. Run the validator before handoff.

**If you are a feature agent:** read `docs/UI_CONTRACT.md`, confirm your task's dependencies are done, and stay inside your owned globs. If a shared component is missing, request it from A1 in `AGENT_CHAT.md` — do not fork it.

**Everyone:** read the `AGENT_CHAT.md` bulletin and any open thread addressed to you before starting, and append your handoff before you stop. Silence is not agreement; resolve threads explicitly.

**If you are QA:** `docs/VERIFICATION.md` is yours. Report pass, fail, or `Not verified` with evidence for every row of §14.

## 18. Parked for v2

Ideas that are genuinely good but would delay the first release. Do not build them now; keep the list honest so they are not lost.

- **Fixed 14-day pass plan** (the schedule in `ITPEC_FE_2024_2026_STUDY_GUIDE_MM.md` §6) as an alternative to the adaptive today plan, for learners who want a calendar.
- **Free-form pseudocode practice** with a real interpreter, instead of precomputed traces.
- **Daily study reminder** — pulls in notifications, permission ordering, and the small-icon acceptance checklist.
- **Optional cloud backup of progress** — pulls in a backend, accounts, and the server-side entitlement boundary.
- **Tablet two-pane reading layout.**
- **Export of the mistake vault** as a printable one-page revision sheet.
