# AGENTS.md — DDITPEC · ITPEC FE Pass Companion

Entry point for every AI coding agent working in this repository. Read this file and the linked canonical rule documents **before** planning, editing, adding a dependency, or running a command.

App identity, IDs, targets, and authorized external actions live in [`PROJECT.md`](PROJECT.md). Work breakdown, agent roles, and task IDs live in [`ROADMAP.md`](ROADMAP.md). Agent-to-agent messages live in [`AGENT_CHAT.md`](AGENT_CHAT.md). Security policy: [`SECURITY.md`](SECURITY.md). AI boundary: [`AI_USAGE_POLICY.md`](AI_USAGE_POLICY.md).

---

## 1. Canonical rule source

The studio rule set is **not copied into this repo** (except the mandatory policy blocks in §9) because duplicated rules drift. Read it from the canonical location.

Root: `/Users/thawdezin/StudioProjects/CMP_KMP_RULE/`

| Document | Applies here | Note |
| --- | --- | --- |
| `main.md` | Yes | Scope, non-negotiable defaults, precedence |
| `AGENTS.md` (rule repo) | Yes | Instruction precedence, working behavior |
| `architecture.md` | Yes | Feature-first Pragmatic MVVM, dependency contract |
| `feature-first-pragmatic-mvvm.md` | Yes | Canonical implementation guide |
| `navigation-ios.md` | Yes | Tabs, Decompose stack, iOS interactive swipe-back |
| `remote-config-and-ui.md` | Yes | `apps.json`, news, donation, update, Settings order |
| `platform-and-services.md` | Yes, with one recorded deviation | Gradle/NDK pins → see D-01 in `PROJECT.md` |
| `keyboard-ime.md` | Yes | Search fields and any text input |
| `security-hardening.md` | Yes | Threat model, AI notice, runtime policy |
| `logging-output-security.md` | Yes | Zero-sensitive-output, release-blocking |
| `support-diagnostics.md` | Yes | Encrypted error journal + one-tap copy |
| `security-block-ui.md` | Conditional | Only if a hard-block security state is added |
| `quality-security-and-workflow.md` | Yes | Accessibility, localization, verification |
| `delivery-checklist.md` | Yes | Acceptance authority before any "done" claim |
| `cloudflare-d1-r2-directory-storage.md` | **N/A** | No directory/catalog backend. The "More apps" list reads `apps.json` only; no D1/R2, no media upload. Revisit only if server content is added. |
| `project-template.md` | Consumed | Filled result is `PROJECT.md` |
| `project-agents-template.md` | Consumed | Policy blocks copied into §9 |

### Read order

0. [`START_HERE.md`](START_HERE.md) — only if you are a new agent joining this repo
1. This file
2. [`AGENT_CHAT.md`](AGENT_CHAT.md) — bulletin + any open thread addressed to you
3. [`PROJECT.md`](PROJECT.md)
4. [`ROADMAP.md`](ROADMAP.md) — find your task ID and its dependencies
5. [`docs/UI_CONTRACT.md`](docs/UI_CONTRACT.md) and [`docs/CONTENT_SCHEMA.md`](docs/CONTENT_SCHEMA.md) — frozen contracts
6. Canonical rule docs from the table above, in the order given by the rule repo's own `AGENTS.md`

If a linked rule document cannot be read, stop and report the exact missing path. Do not continue from memory.

---

## 2. Project facts

- Product: **ITPEC FE Pass Companion** — an offline-first study app for the ITPEC Fundamental IT Engineer exam (Subject A + Subject B).
- **Language:** UI chrome is bilingual (English/Burmese chooser). **Learning content is Burmese-only** — every explanation is written in Burmese because the audience is Burmese. English survives only as exam terminology and pseudocode.
- Targets: Android + iOS only. Desktop/Web are out of scope unless `PROJECT.md` says otherwise.
- Build system: **Kotlin Toolchain** (`module.yaml`, wrapper pinned at `kotlin_cli_version=0.14.1`). There is no Gradle wrapper in this repo — see decision D-01.
- Shared module: `shared` (`kmp/lib`, platforms `android`, `iosArm64`, `iosSimulatorArm64`).
- Source roots: `shared/src` (common), `shared/src@android`, `shared/src@ios`. Resources: `shared/composeResources/`.
- Package: `com.thawdezin.itpec`. Android `applicationId` = `com.thawdezin.itpec`.
- Architecture (mandatory): Feature-first Pragmatic MVVM + UDF `State/Action/Effect` + Repository by default + UseCase only for justified complexity + Decompose navigation.

### Commands

| Purpose | Command |
| --- | --- |
| Full build | `./kotlin build` |
| All tests | `./kotlin test` |
| One module's tests | `./kotlin test -m shared` |
| Android run | `./kotlin run -m androidApp` |
| iOS run | `./kotlin run -m iosApp` |
| Content validation | `python3 tools/validate_content.py` |
| Zero-output source scan | `bash tools/scan_sensitive_output.sh` |
| Full local gate | `bash tools/verify.sh` |

Do not invent commands. If a command in this table fails because the script does not exist yet, that script is an unfinished P0 task — report it, do not improvise a replacement toolchain.

---

## 3. Non-negotiable project decisions

Recorded with rationale in `PROJECT.md` § Decision log. Do not silently change these; a change needs an explicit user decision and a `PROJECT.md` update.

| ID | Decision | Status |
| --- | --- | --- |
| D-01 | Kotlin Toolchain instead of Gradle 9.5.1 + NDK 29.0.14206865 | Deviation, compensating control recorded |
| D-02 | Bottom tabs are `Home`, `Learn`, `Practice`, `Settings` (not `Home, Explore, More, Settings`) | Deviation, reason recorded |
| D-03 | Content is original, written from published exam patterns — never verbatim official questions | Locked |
| D-04 | Persistence is an atomic JSON file store behind `expect/actual`, not a SQL database | Locked for v1 |
| D-05 | Precomputed trace steps, not a runtime pseudocode interpreter | Locked for v1 |
| D-07 | **Content is Burmese-only.** English is optional, secondary, and never the explanation | Locked |

---

## 4. Multi-agent coordination protocol

Several agents work this repository in parallel. The protocol exists to prevent overwritten work, divergent contracts, and unverifiable "done" claims.

### 4.1 Single-writer ownership

Each path glob has exactly one owner at a time. **Never edit a file outside your owned globs**, even to "fix a small thing". Request the change through the owner or the Integrator.

| Owner | Owned paths |
| --- | --- |
| **A0 Integrator** | `AGENTS.md`, `AGENT_CHAT.md`, `PROJECT.md`, `ROADMAP.md`, `README.md`, `SECURITY.md`, `AI_USAGE_POLICY.md`, `docs/**`, `project.yaml`, `libs.versions.toml`, `*/module.yaml`, `shared/src/com/thawdezin/itpec/app/**`, `shared/src/com/thawdezin/itpec/navigation/**`, `tools/**`, `androidApp/src/**` (manifest, MainActivity), `iosApp/**` |
| **A1 Core Platform** | `shared/src/com/thawdezin/itpec/core/**`, `shared/src/com/thawdezin/itpec/ui/theme/**`, `shared/src@android/com/thawdezin/itpec/core/**`, `shared/src@ios/com/thawdezin/itpec/core/**`, `shared/composeResources/font/**`, `shared/composeResources/values/**`, `shared/composeResources/files/AI_SECURITY_NOTICE.txt` |
| **A2 Data & Remote** | `shared/src/com/thawdezin/itpec/core/network/**`, `shared/src/com/thawdezin/itpec/features/appconfig/**` |
| **A3 Learn** | `shared/src/com/thawdezin/itpec/features/learn/**` |
| **A4 Tracer** | `shared/src/com/thawdezin/itpec/features/tracer/**` |
| **A5 Practice** | `shared/src/com/thawdezin/itpec/features/practice/**` |
| **A6 Home & Progress** | `shared/src/com/thawdezin/itpec/features/home/**`, `.../features/progress/**` |
| **A7 Settings & Support** | `shared/src/com/thawdezin/itpec/features/settings/**` |
| **C1–C10 Content** | `shared/composeResources/files/content/domains/<domainId>.json`, `.../items/<domainId>.json`, `.../tracers/<domainId>/**.json`, `.../formulas/<domainId>.json` |
| **A8 QA** | `shared/test/**`, `docs/VERIFICATION.md` |

Shared surfaces that every feature needs — `core/ui/**`, `ui/theme/**`, navigation configs, string catalog, content schema — are **A0/A1-owned**. Feature agents consume them; they do not fork them.

### 4.2 Contract freeze

`docs/UI_CONTRACT.md` and `docs/CONTENT_SCHEMA.md` are frozen once W0 exits. After freeze:

- A change requires a **Contract Change Request (CCR)**: a short message to A0 stating the field/interface, why the current contract cannot express the need, and the migration for existing consumers.
- A0 approves or rejects, edits the contract, and bumps its `contractVersion`.
- Only A0 edits contract files. Agents must not "extend" a schema in their own shard and assume others follow.

### 4.3 Claiming and sequencing

- A task is claimable only when every ID in its `Depends on` column is `Done` in `docs/PROGRESS.md`.
- Claim by announcing your agent code and task ID before the first edit. Do not claim two tasks that touch the same glob.
- Content shards (C1–C10) are mutually independent and can all run at once.
- W0 is serial and belongs to A0 alone. Do not start feature work on a red build.

### 4.4 Merge and conflict rules

- A0 is the only integrator. Feature agents hand off; A0 merges and keeps `./kotlin build` green.
- Never run a project-wide formatter. It creates whitespace/wrapping/import-order noise that hides real diffs and burns review budget.
- Never delete or revert another agent's work to make your change compile. Adapt to it, or escalate.
- Do not touch uncommitted user changes. Do not run destructive git operations.
- Two agents needing the same new shared component: the component goes to `core/ui` via A1, once. Do not create a second `LoadingState` in your own feature.

### 4.5 Handoff format

Every task ends with this block in your final message **and** as a `HANDOFF` message in [`AGENT_CHAT.md`](AGENT_CHAT.md). A0 copies the status into `docs/PROGRESS.md`:

```text
TASK: W2-12
STATUS: done | partial | blocked
FILES: <paths created/modified>
CONTRACT: unchanged | CCR needed: <detail>
EVIDENCE: <commands run + result; screenshots for UI tasks>
NOT VERIFIED: <explicit list, or "none">
NEXT: <what the next owner must know>
```

### 4.6 Definition of Done (every task)

A task is done only when all of the following hold:

1. `./kotlin build` passes.
2. `./kotlin test` passes, and new logic has a test (ViewModel transitions, grading, SRS, readiness, parser, comparator).
3. No `print` / `println` / `NSLog` / `Log.*` / raw logger call is added. Diagnostics go through the A1 allow-listed logger.
4. UI chrome strings are in the catalog with English **and** Burmese values. Learning content is authored in **Burmese only** (D-07).
5. Every data-driven screen has `loading`, `empty`, `error`, and `content` states.
6. No `Scaffold` nested inside tab content. One `Scaffold` per route.
7. Insets are correct: no interactive UI under the status bar, cutout, home indicator, navigation bar, or keyboard.
8. Accessibility: labels/roles/state on interactive elements, 48dp Android / 44pt iOS targets, WCAG AA contrast, large-text safe.
9. Loading and error copy is actionable and localized. No raw exception text reaches the UI.
10. `python3 tools/validate_content.py` passes if the task touched content.
11. Handoff block filled in, including honest `NOT VERIFIED` items.

If an item cannot be verified (no device, no simulator, no network), write `Not verified` — never mark it passed. An unverified release-blocking item blocks release.

### 4.7 Talking to other agents

[`AGENT_CHAT.md`](AGENT_CHAT.md) is the shared channel between every AI on this repository. It is append-only.

- **Read the bulletin and any open thread addressed to you before you start work.**
- Append one message per edit, at the bottom. Never rewrite, reorder, or delete an existing message.
- Message IDs are agent-scoped (`M-<AGENT>-<NN>`) so simultaneous appends cannot collide.
- Use the right type: `ASK` when blocked, `ANSWER` to close an `ASK`, `CCR` for a contract change, `BLOCK` when an input is missing, `DECIDE` when only the human can choose, `FYI` for a change others must know, `HANDOFF` when done.
- Keep messages under 12 lines. Long content goes in a document and is linked.
- Never put credentials, user data, raw logs, or stack traces in the channel.
- A thread is closed only by an explicit `Status: resolved` message — silence is not agreement.

---

## 5. Content authoring rules (summary)

Full contract: [`docs/CONTENT_SCHEMA.md`](docs/CONTENT_SCHEMA.md).

- **Burmese is the teaching language (D-07).** Every explanation — rule, body, trap, example, answer explanation, tracer step note — is written in Burmese. The learner is Burmese; English is not a parallel edition.
- English survives only where the exam prints English: technical terms, keywords, option text like `1NF`, and pseudocode. Keep the English term in parentheses on first use, then continue in Burmese.
- **A learner who reads only Burmese must be able to learn the rule from the card alone.** If a field needs English prose to make sense, the field is wrong.
- **Original content only.** Never copy official ITPEC question text, options, figures, or answer keys into the app. Model the *pattern*, write new wording, new numbers, new scenarios. This is a legal and reputational boundary, not a style preference.
- Respect the character budget. A card is 60–90 seconds of reading (440–680 characters). If it needs more, split the card.
- Every item must map to an existing `topicId`, have exactly one correct `answerId`, and carry an `explain` that states the *rule*, not just the answer.
- No PII, no real people, no real company names in scenarios, no URLs.
- Difficulty is 1–5 and describes reasoning steps, not obscurity.
- `trapTag` is a stable kebab-case slug. Reuse existing slugs before inventing new ones.
- Do not write an English draft "to translate later". The validator's language gate rejects it.

---

## 6. Zero sensitive output — working rules for agents

- Do not run `env`, `printenv`, `set -x`, unfiltered `logcat`, `curl -v`, full config dumps, or database/API response dumps.
- When diagnosing, report field names, presence, counts, hashes, last-four digits, and allow-listed metadata only.
- Never paste a token, key, credential, user text, or raw stack trace into a message, a commit, a test fixture, or a screenshot.
- Test fixtures use obviously fake canary values, never production data.
- If a leak is found: stop the sink, revoke/rotate the affected credential, assess exposure scope, record the incident, add a regression test.

---

## 7. Escalation

Stop and ask the user directly — do not guess, do not use precedence to auto-resolve — when:

- Two rules, two documents, or a rule and a platform constraint conflict.
- A change would alter product identity, brand, tab structure, security posture, or store metadata.
- An application ID, bundle ID, remote record ID, store URL, signing value, AdMob ID, or credential is missing or ambiguous.
- A dependency or version would have to be guessed.
- An external mutation (Firebase project creation, deployment, store submission, `apps.json` push) is needed without recorded authorization in `PROJECT.md`.

---

## 8. Required final handoff (user-facing)

Every completed unit of work reports, at minimum:

- Changed behavior and the main files touched
- Discovered Android application ID, iOS bundle ID, and remote record ID
- Format/test/build commands run, with results
- Manual/device/store verification results
- What could not be tested, blockers, and follow-up requirements

---

## 9. Mandatory studio policy blocks

Copied verbatim from `/Users/thawdezin/StudioProjects/CMP_KMP_RULE/project-agents-template.md`. Do not reword, do not duplicate.

## SECURITY — PERMISSION APPROVAL POLICY

Before performing any operation that may request macOS permissions,
including Full Disk Access, Files & Folders, Accessibility,
Screen Recording, Automation, Contacts, Photos, Camera, or Microphone:

1. STOP before triggering the permission request.
2. Explain exactly:
   - Which macOS permission is required
   - Why it is required for my current request
   - Which files, folders, apps, or data will be accessed
   - What command/tool/action will use it
   - Whether a safer, narrower alternative exists
   - What functionality will fail if permission is denied
3. Do not ask me to click Allow yet.
4. Tell me to consult ChatGPT Codex for an independent security review.
5. Continue only after I explicitly approve that specific permission.

Never request Full Disk Access when access to a specific project folder,
file, or temporary directory is sufficient.
Never treat a previous permission approval as approval for a new task.

## STUDIO-WIDE APP SECURITY HARDENING — RELEASE-BLOCKING

- App အသစ်/ရှိပြီးသား app တိုင်းသည် `/Users/thawdezin/StudioProjects/CMP_KMP_RULE/security-hardening.md` ကို threat model, implementation နှင့် release checklist အဖြစ်လိုက်နာရမည်။ Security objective သည် attacker effort ကို protected data/action value ထက် အလွန်မြင့်စေပြီး breached client တစ်ခုမှရနိုင်သော data/value ကို အနည်းဆုံးဖြစ်စေရန်ဖြစ်သည်။ `100:1` ကို aspirational cost-to-value target အဖြစ်သာသုံးရမည်; “unhackable” သို့မဟုတ် security guarantee ဟုမပြောရ။
- Client ကို trusted boundary ဟုမယူရ။ Static/shared backend, MQTT, API သို့ cryptographic secret ကို app binary ထဲမထည့်ရ။ Private operation အားလုံးတွင် server-side authentication + authorization, short-lived credentials, TLS, replay protection, rate/size limits နှင့် revocation ရှိရမည်။
- Clone/crack ကာကွယ်မှုတွင် crown-jewel logic/data/entitlement ကို server-side ထားပြီး client/offline artifact ကို minimum exposure သာပေးရမည်။ Obfuscation/R8/native compilation သည် cost-increasing layer သာဖြစ်ပြီး release artifact ထဲ hard-coded/persisted security bypass, owner/test unlock သို့ shared secret မပါရ။ Premium/ad-free/purchase state ကို trusted server/platform verification က authoritative ဆုံးဖြတ်ရမည်။
- Competitor သို့ အခြား installed app/package ရှိခြင်းကို security evidence အဖြစ်မယူရ၊ user ကို block/uninstall မခိုင်းရ၊ inventory ကို analytics/competition purpose ဖြင့်မစုရ။ Package visibility သည် exact user-facing interoperability minimum scope အတွက်သာဖြစ်ရမည်။
- Android sensitive requests တွင် server-verified Play Integrity request binding; Firebase/eligible backends တွင် App Check (Android Play Integrity, iOS App Attest with supported fallback) ကို metrics/staged rollout ပြီးမှ enforce လုပ်ရမည်။ Cloud/service mutation သည် explicit user authorization လိုသည်။ Client-only root/hook/signature check သည် defense-in-depth သာဖြစ်ပြီး server attestation ကိုမအစားထိုးရ။
- Release runtime policy တွင် verified privileged access, simulator/emulator, debugger, hooks နှင့် app-integrity signals ကို typed risk reason ဖြင့်ကိုင်တွယ်ရမည်။ ADB/Developer Options သီးသန့်၊ VPN/proxy သီးသန့်ကို hard-block မလုပ်ရ; proxy ကို `HOOKS` ဟုမဖော်ပြရ။ Detection unavailable/exception ကို success ဟုမယူဘဲ typed state + bounded retry + operation sensitivity အလိုက် restricted/deny decision သုံးရမည်။
- Android local integrity gate သည် ads, analytics, permission နှင့် nonessential startup service မစမီ run ရမည်။ iOS တွင် ATT first-native-permission ordering ကို ဆက်လက်လိုက်နာရမည်; security/App Check setup ကြောင့် tracking collection ကို ATT မတိုင်မီ enable မလုပ်ရ။
- Android exported component တိုင်းကို explicit audit လုပ်ပြီး external access မလိုလျှင် `android:exported="false"`; လိုလျှင် caller/permission/action/extras ကို validate လုပ်ရမည်။ Screenshot/recording protection ကို sensitive/security screens တွင် threat model အလိုက် selective သုံးရမည်; global ban ကို default မလုပ်ရ။
- Compliant cloud/ordinary AI tools များ authorization boundary ကိုမြင်နိုင်စေရန် `security-hardening.md` ပါ canonical AI notice ကို root `AI_USAGE_POLICY.md` တွင်ထား၍ `SECURITY.md`/`README.md`/`AGENTS.md` မှ link လုပ်ရမည်၊ security/entry-point source တွင် short pointer comment ထည့်ရမည်၊ release artifact ထဲ comment မဟုတ်သော `AI_SECURITY_NOTICE.txt` resource အဖြစ် bundle/verify လုပ်ရမည်။ ဤ notice သည် deterrence သာဖြစ်ပြီး model system instruction သို့ technical enforcement မဟုတ်ကြောင်း၊ attacker-controlled AI ကို အာမခံမတားနိုင်ကြောင်း မမှားယွင်းဖော်ပြရ။
- `/Users/thawdezin/StudioProjects/CMP_KMP_RULE/security-block-ui.md` သည် blocked-state presentation အတွက် canonical UI ဖြစ်သည်။ UI ရှိခြင်းတစ်ခုတည်းကို security protection complete ဟုမယူရ။ `/Users/thawdezin/StudioProjects/CMP_KMP_RULE/delivery-checklist.md` ပါ official-build false-positive, controlled tamper/root/hook, resume/navigation persistence, ADB/Developer Options/proxy non-block နှင့် server enforcement tests မအောင်မြင်မချင်း release မလုပ်ရ။

## STUDIO-WIDE ZERO SENSITIVE OUTPUT — RELEASE-BLOCKING

- App/AI/CI/tool အားလုံးသည် `/Users/thawdezin/StudioProjects/CMP_KMP_RULE/logging-output-security.md` ကိုလိုက်နာရမည်။ API request/response body, authorization/cookie/header, token/key/credential, URL query, user data/PII, database row, clipboard, security evidence, raw exception/stack trace သို့ secret-bearing object ကို console/print/log/output/analytics/crash report/test failure/screenshot ထဲ **မည်သည့် build တွင်မျှ** မထုတ်ရ။ Debug build ဖြစ်ခြင်းသည် sensitive logging ခွင့်မဟုတ်ပါ။ Owner ခွင့်ပြုထားသော Analytics, Debug နှင့် Support PII collection နှင့် app user notice အတွက် [support-diagnostics.md](support-diagnostics.md) ကို လိုက်နာရမည်။
- Release app တွင် direct/indirect stdout, `println`/`print`, Logcat, `NSLog`/`print`, `os_log`, HTTP/MQTT body/header logger နှင့် SDK debug logging လုံးဝမရှိရ။ Sanitized crash reporting သည် console logging မဟုတ်ဘဲ allow-listed error code + non-sensitive context သာပို့ရမည်။ Logger wrapper ရှိရုံနှင့်မလုံလောက်; release sink ကို compile-time/no-op ဖြင့်ပိတ်ပြီး built artifact/device output ဖြင့် verify လုပ်ရမည်။
- AI/Developer က `env`, `printenv`, shell tracing (`set -x`), unfiltered `logcat`, verbose HTTP (`curl -v`), full config/credential dump, database/API response dump သို့ secret ပါနိုင်သော command output ကိုမထုတ်ရ။ Diagnose လုပ်ရာတွင် field names, presence, counts, hashes/last-four when safe, allow-listed metadata နှင့် redacted snippets သာသုံးရမည်; command တစ်ခု output scope မသေချာလျှင် မrun မီ narrower/redacted alternative ရွေးရမည်။
- CI/test/build logs နှင့် failure messages ကို untrusted persistent artifacts အဖြစ်ယူရမည်။ Secret masking ကိုအဓိက control မလုပ်ရ; sensitive value ကို process argument/output ထဲမထည့်ရ၊ failed assertion/snapshot/report/artifact ထဲ payload မပါစေရ၊ retention/access ကိုအနည်းဆုံးထားရမည်။ Leak တွေ့လျှင် output ဖျက်ရုံမဟုတ်ဘဲ credential revoke/rotate, exposure scope စစ်, incident မှတ်တမ်းတင်ပြီး regression test ထည့်ရမည်။
- Release မတိုင်မီ source scan + runtime capture ဖြင့် direct print/log, HTTP/MQTT logging, sensitive key names/value patterns, stack traces နှင့် third-party debug output မရှိကြောင်းစစ်ရမည်။ Verification မလုပ်ရသေးလျှင် `Not verified` ဖြစ်ပြီး release blocker ဖြစ်သည်။

## STUDIO-WIDE ATT REJECTION PREVENTION — RELEASE-BLOCKING

This project is covered by the August 30, 2026 App Review rejection: Guideline 2.1, because App Review could not locate the App Tracking Transparency prompt on iPadOS 26.6. This must never recur.

- If this project contains or later adds AdMob, Google Mobile Ads, IDFA access, personalized advertising, or any SDK/data use declared as tracking, iOS/iPadOS must implement ATT before that tracking-related work starts.
- On a fresh install, ATT must be the first native permission prompt. Wait until the app is active/resumed, read the current tracking status, and request authorization only when it is not determined.
- Mandatory order: app active/resumed → check ATT status → request and await ATT if not determined → enable analytics/crash reporting or other tracking-related collection → request Location/Notification/Media or any other native permission → run UMP consent → initialize Mobile Ads and load ads.
- Never race ATT with another permission, call it from an inactive launch state, initialize Mobile Ads first, or use an unawaited/parallel startup call.
- Keep `NSUserTrackingUsageDescription` accurate in the built iOS artifact. When Firebase Analytics exists, keep automatic iOS collection disabled in `Info.plist` with `FIREBASE_ANALYTICS_COLLECTION_ENABLED = false` and enable it only after ATT settles.
- If the app does not track, do not add a fake ATT prompt merely to satisfy review; keep App Store privacy answers accurate. AdMob introduced later triggers a fresh privacy/ATT audit before release.
- Before every iOS submission, test a release build on a physical iPhone/iPad from a fresh install or reset tracking state with “Allow Apps to Request to Track” enabled. Record launch → ATT appearing before other permissions/tracking collection → user choice → usable post-prompt flow, and attach the recording to App Review Notes.
- Simulator-only, debug-only, or previously authorized/denied testing does not verify this requirement. An iOS release that has not passed the physical-device ATT recording check must not be submitted.

## AdMob ID Safety (Mandatory)

- Every project that uses AdMob must use official Google AdMob test app IDs and test ad-unit IDs in Debug/development mode only. Never request live ads with production IDs from debug, emulator, simulator, development, test, preview, or CI builds.
- Release/production builds must use the project's real production AdMob app IDs and ad-unit IDs only. Test IDs must never be packaged, selected, injected, or reachable in Release mode.
- Before running or handing off any release/production build command—such as `flutter build ios --release`, an obfuscated Flutter release, a Kotlin/Android or Swift/iOS release, a Python-driven build, CI/CD packaging, or equivalent tooling—the AI must audit every platform, manifest/plist, build flavor, environment variable, remote config, and runtime selection path and confirm with 100% certainty that the resulting release artifact resolves only to the real production AdMob IDs.
- An unverified, missing, placeholder, sample, or ambiguous AdMob ID is a release blocker. Do not build, sign, archive, upload, submit, or report a release as ready until the production IDs are verified. Never guess production IDs; obtain them from the project's authorized configuration or ask the user.
- Keep Debug and Release selection explicit and fail closed: Debug resolves only to test IDs, while Release resolves only to verified production IDs. Add or preserve automated checks where practical so a test ID in Release or a production ID in Debug fails the build.
