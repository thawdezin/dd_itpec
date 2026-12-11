# PROJECT.md — DDITPEC

Project-specific configuration and product identity. This file is the source of truth for identity, targets, and recorded deviations. Values marked `TBD — user input required` must not be guessed.

Rule source: `/Users/thawdezin/StudioProjects/CMP_KMP_RULE/` (see `AGENTS.md` §1 for the applicability map).
Work plan: `ROADMAP.md`. Contracts: `docs/UI_CONTRACT.md`, `docs/CONTENT_SCHEMA.md`.

---

## Product identity

- App name: `ITPEC Pass` — *proposed; confirm before store submission*
- Burmese display name: `ITPEC အောင်မြင်ရေး` — *proposed*
- Purpose / primary users: ITPEC FE (Fundamental Information Technology Engineer) candidates who need to reach 60/100 on both Subject A and Subject B, studying in short sessions on a phone, mostly offline. **The primary audience is Burmese learners.** The developer communicates in English or Burmese; the app teaches in Burmese.
- One-line promise: *the shortest path to a passing score — read 90-second cards, trace pseudocode step by step, drill 90-second questions, and watch your readiness move.*
- Remote `apps.json` stable record ID: `dditpec` — *record does not exist yet; adding it is an unauthorized external mutation (see § Authorized external actions)*
- Android application ID: `com.thawdezin.itpec` (discovered in `androidApp/module.yaml`)
- Android namespace: `com.thawdezin.itpec`
- iOS bundle ID: `com.thawdezin.itpec` (in `iosApp/module.xcodeproj/project.pbxproj`) — normalized from `com.thawdezin.itpec.DDITPEC` on 2026-12-11 by owner decision; matches the Android application ID exactly. No store record exists yet.
- Copyright/developer display name: `Thaw De Zin`

## Supported targets and versions

- Targets: `Android, iOS` (Desktop/Web out of scope; adding one requires an explicit decision here)
- Android minimum SDK: `26 — proposed` (TBD — user input required)
- Android target/compile SDK: `TBD — resolved by the Kotlin Toolchain; do not hand-pin`
- iOS deployment target: `18.2` currently set in the Xcode project. Rule floor is 15.0+. `TBD — user input required`: keep 18.2 (smaller reach) or lower to 16.0 (recommended for reach; requires re-verifying Compose/Decompose minimums)
- Supported orientations/form factors: portrait + landscape on phone and tablet; rotation and window resize must preserve state (see `delivery-checklist.md`)
- App version/version code policy: semantic `MAJOR.MINOR.PATCH` + monotonically increasing build number; version string displayed in Settings must come from installed artifact metadata, never hard-coded or remote

## Distribution links

- Google Play URL: `TBD — not published`
- Apple App Store URL / numeric app ID: `TBD — not published`
- Share App URL fallback before store publication: `TBD — user input required`
- Privacy policy URL: `TBD — user input required; required for both stores before submission`
- Terms/support URL if applicable: `TBD — optional`

## Remote services

- Remote metadata endpoint: `https://tdz-version.netlify.app/apps.json`
- Apps.json source checkout: `/Users/thawdezin/tdz/app_store_version` (default)
- Firebase project ID: `TBD — discover/reuse before creating; creation requires explicit authorization`
- Firebase Android app ID: `TBD`
- Firebase iOS app ID: `TBD`
- AdMob Android app ID source: `platform configuration (manifest/build config); never shared Kotlin source`
- AdMob iOS app ID source: `Info.plist/build configuration`
- Production ad unit IDs: `TBD — never invent, never use in debug`
- Backend / API owned by this app: **none in v1.** All study content ships in the artifact. The only network call is the read-only `apps.json` fetch.

## Product decisions

- Architecture: `Feature-first Pragmatic MVVM + UDF State/Action/Effect + Repository by default + complexity-justified UseCase + Decompose navigation` (mandatory)
- Build system: **Kotlin Toolchain** (`module.yaml`, wrapper `kotlin_cli_version=0.14.1`) — see D-01
- Required tabs: `Home, Learn, Practice, Settings` — **deviation from the studio default `Home, Explore, More, Settings`**; see D-02. The developer app catalog lives at Settings → More apps.
- First-launch language chooser: `Required — English / မြန်မာ blocking dialog, no dismiss, persisted, changeable in Settings`
- Language layers: **UI chrome is bilingual (EN + MY, key parity required). Learning content is Burmese-only (D-07).** A learner who picks English gets English buttons over Burmese teaching. This is deliberate, not a gap.
- Standard color/theme: defined and frozen in `docs/UI_CONTRACT.md` § Theme tokens — warm paper light theme, true-dark theme, deep-teal primary, amber for traps and high-yield marks; Padauk as the single app font
- UI/UX autonomy: agents implement the contract; new visual patterns require a contract update from A0
- Authentication/account behavior: `None`
- Local database/cache technology and retention: atomic JSON file store behind `expect/actual` `KeyValueStore` (D-04). Answer log bounded to 2,000 entries; error journal capped per `support-diagnostics.md`
- Analytics/ads consent regions and policy: `TBD — Firebase Analytics required by studio policy; ATT-first ordering mandatory on iOS; UMP consent before ads init`
- Crash reporting: `TBD — sanitized, allow-listed codes only; no raw traces`
- Data collected/stored/shared: local study progress, answers, mock results, app preferences, encrypted support report on explicit tap. Nothing uploaded in v1.
- Accessibility/localization exceptions: `None`. UI chrome has EN/MY parity on every string. Content is Burmese by design.

## Content policy

- **Burmese is the teaching language (D-07).** Every explanation — rule, body, trap, example, answer explanation, tracer step note — is written in Burmese. The audience is Burmese; this is not negotiable and not a translation layer.
- English appears only where the exam prints English: technical terms (`normalization`, `deadlock`, `RAID 5`), keywords, option text, pseudocode, and formulas. Terms are kept in parentheses on first use, then the sentence continues in Burmese.
- **Test for every field:** a learner who reads Burmese but no English must be able to learn the rule from that field alone. English *terms* are fine; English *explanation* is not.
- **Original content only (D-03).** No verbatim official ITPEC question, option, figure, or answer key is copied into this app. Items are newly written against published exam patterns, using new wording, numbers, and scenarios. The app may *link* to where official papers can be practised; it does not reproduce them.
- Source material for authoring: `~/StudioProjects/itpec/` — `ITPEC_FE_2024_2026_STUDY_GUIDE_MM.md` (high-yield map, Subject A core sheet, Subject B solving system, time strategy, error tags), `ITPEC_FE_Notes/*.md` (star-rated theory), `ITPEC_FE_Exam_Hacks_MM/*.md` (speed patterns).
- Stars (`★`–`★★★★★`) from the notes are *historical repeat frequency*, not official weight. The app must say so wherever stars are shown.
- Content budget and per-domain quotas: `ROADMAP.md` § Content budget. Format: `docs/CONTENT_SCHEMA.md`.

## Build and verification

- Full build: `./kotlin build`
- Tests: `./kotlin test` (single module: `./kotlin test -m shared`)
- Android run: `./kotlin run -m androidApp`
- iOS run: `./kotlin run -m iosApp`
- Content validation: `python3 tools/validate_content.py`
- Zero-output source scan: `bash tools/scan_sensitive_output.sh`
- Local gate: `bash tools/verify.sh`
- iOS scheme/configuration/simulator destination: `iosApp` scheme, Debug/Release, iPhone + iPad simulators; physical device required for ATT and safe-area verification
- Required physical-device checks: Android 3-button and gesture navigation; iPhone safe areas; iPad rotation; launcher icon Light/Dark; notification small icon on stock Android and a Redmi/Xiaomi device
- CI workflow: `TBD — not configured`

## Security posture and threat model

- Protected data/assets and high-value actions: learner progress and answers (private, local), support report contents (may reveal device/OS state), authored content (extractable by design). No credentials, no payments, no accounts.
- Attacker-cost:data-value objective: `100:1 aspirational target; evidence = no secret in artifact, no user data leaving device without an explicit tap, encrypted export, zero release output. Never claim hack-proof.`
- Supported distribution channels and attestation fallback: `Google Play + Apple App Store only`
- Clone/crack protected assets: study content is *client-extractable but cost-increased* (bundled JSON, no DRM promise). Nothing in v1 is server-only protected.
- Server-only crown jewels and client/offline minimum-data boundary: `None in v1. If a paid tier, entitlement, or synced progress is added, that data and its entitlement check move server-side before release.`
- Revenue/entitlement authority and receipt/token verification owner: `N/A v1 — no purchases. A local boolean is never authoritative.`
- Release bypass policy: `No hard-coded owner/debug unlock, persisted security bypass, or test hook in production. Internal verification uses a separate signed build.`
- Installed-app/package visibility purpose: `None. No competitor detection, no inventory collection.`
- Offline dataset/model/media extraction plan, signed package/expiry/canary/watermark policy: `N/A — content is not a paid asset and is not watermarked`
- Clone/impersonation monitoring, quota, revocation, evidence-preservation and store/legal takedown owner: `Developer (Thaw De Zin); monitored via store listings`
- Android Play Integrity client/server/requestHash/enforcement status: `N/A v1 — no server. Revisit if a backend is added.`
- Firebase App Check providers, metrics rollout and enforcement status: `N/A v1 — no backend to protect. Revisit with any backend.`
- iOS App Attest custom-backend challenge/assertion/replay status: `N/A v1`
- Local runtime signals and policy: `Typed risk reasons owned by one central policy module. ADB/Developer Options/VPN/proxy are risk-only, never hard-blocks. Detection failure is a typed state, never "secure".`
- Private backend authentication/authorization/replay/rate-limit controls: `N/A v1`
- MQTT/WebSocket/API TLS and short-lived credential model: `TLS only for the apps.json fetch; no credentials, no WebSocket, no MQTT`
- Security-channel unavailable/offline/outage behavior by operation sensitivity: `App is fully usable offline. Remote metadata failure falls back to last-known-good cache, then safe defaults (news = null, donate = false, update unknown).`
- Sensitive-screen screenshot/recording/app-switcher policy: `No global ban. No designated sensitive screen in v1; support-report screen hides content on background.`
- Android exported-component/IPC policy and audit command: `Only the launcher activity is exported. Audit the merged manifest in every release.`
- Credential/key rotation, revocation, incident-response owner and kill-switch audit policy: `Developer. Support-export key pair: private key never in the repo or the artifact.`
- Required security lab/device/server verification commands: `tools/verify.sh` + physical-device matrix in `docs/VERIFICATION.md`
- AI authorization notice policy/disclosure URL and public security contact: `AI_USAGE_POLICY.md`; public contact = Settings → Contact (Messenger / Telegram); no personal email in the notice
- AI notice placement/artifact verification: root policy file + links from `SECURITY.md`/`README.md`/`AGENTS.md` + source pointer comments + packaged `AI_SECURITY_NOTICE.txt` verified by artifact inspection
- Debug allowed diagnostic schema and logger owner: `A1 — typed allow-list only; no raw values, no arbitrary Any/Throwable parameters`
- Support diagnostics entry point and retention: `Settings → Support diagnostics → one-tap Copy error log`; one encrypted report containing system info + grouped errors; default caps 100 groups / 64 KiB / 30 days
- Diagnostic encryption/key policy: `Per-install Keystore/Keychain-backed AEAD at rest; support public-key hybrid envelope for export; versioned, nonce-unique, AAD-bound; key ID + rotation documented; never a shared passphrase`
- System-info allow-list/platform limits: `app/build/OS/model/coarse environment + permission states + Wi-Fi/cellular/offline/VPN/proxy typed states. Forbidden: device/account identifiers, SSID/BSSID/IP/SIM/operator/location/installed apps.`
- Installed version display source: `Android PackageInfo + iOS bundle metadata; actual version + build number; never hard-coded or remote`
- Owner diagnostics/decryption: `Absent from production release. If ever needed, separate signed internal build or access-controlled server-side tool with authentication, key owner, rotation and audit.`
- Release zero-output verification commands/device capture evidence: `bash tools/scan_sensitive_output.sh` + Android Logcat / iOS console capture across launch, drill, mock, offline, resume, error paths
- CI/test/crash/analytics log retention and access policy: `Local only; no CI artifacts containing payloads; minimum retention`
- Sensitive-output incident response and credential rotation owner: `Developer`

## Authorized external actions

- Firebase project/app creation: `Not authorized`
- Cloud/service configuration: `Not authorized`
- `apps.json` record creation / commit / deploy: `Not authorized`
- Deployment/store submission: `Not authorized`
- Billing/paid resource changes: `Not authorized`

---

## Decision log

| ID | Decision | Rationale | Compensating control / follow-up |
| --- | --- | --- | --- |
| D-01 | Use the **Kotlin Toolchain** already scaffolded in this repo instead of the rule set's Gradle 9.5.1 + NDK `29.0.14206865` pins | The repository was generated by the Kotlin Toolchain (`project.yaml`, `module.yaml`, `kotlin` wrapper). Introducing a parallel Gradle build would duplicate the build definition and break the run/test workflow the project already ships with. | Recorded as an explicit `N/A — reason + compensating control` per the rule set's cross-stack clause. Controls: wrapper pins `kotlin_cli_version` and verifies a distribution checksum; no Android NDK usage in this app (pure Kotlin + Compose, no native code). **Requires user confirmation** — if the studio Gradle pin is non-negotiable, migrating the build is a P0 task, not a feature task. |
| D-02 | Bottom tabs `Home, Learn, Practice, Settings` | The studio default (`Explore`, `More`) is tuned for content-catalog apps. This app's loop is read → trace → drill, so `Practice` must be a first-class destination; burying it under `More` would cost the app its main action. | Recorded opt-out per `project-template.md`. The developer app catalog keeps its required behavior at Settings → More apps (store link, cache, retry, empty/error states). Fallback if rejected: relabel only — `Learn → Explore`, `Practice → More` — no structural change. |
| D-03 | Original content only; never verbatim official questions | Copying official papers is an IP problem and would make the app a pirated question dump rather than a teaching tool. | Authoring rules in `docs/CONTENT_SCHEMA.md` § Originality; the app may link out to official papers instead of embedding them. |
| D-04 | Atomic JSON file store behind `expect/actual` `KeyValueStore`, not SQL | Study state is small (progress, bounded answer log, mock results). A database adds dependency and migration risk inside an alpha-stage build system for no benefit. | Atomic write (temp file + rename), single-writer mutex, `schemaVersion` + forward migration, corruption recovery to defaults, bounded log size. Revisit if a queryable history is needed. |
| D-05 | Precomputed trace steps instead of a runtime pseudocode interpreter | The exam pseudocode is loose and inconsistent across papers. An interpreter would be a large, fragile surface; precomputed steps are exact, testable, and authorable by content agents in parallel. | Tracer content is validated by `tools/validate_content.py` (line indices, variable snapshots, answer consistency). Free-form practice is out of scope for v1. |
| D-06 | Single app font (Padauk) for all typography, including pseudocode | Studio rule requires the app font across root theme typography. | Pseudocode is laid out with line numbers + explicit indent levels, not column alignment, so proportional glyph widths never break readability. |
| D-07 | **Content is Burmese-only.** English is optional, secondary, and never the explanation | The audience is Burmese learners. A parallel English edition doubles authoring cost for an audience that does not exist yet, and a half-maintained translation is worse than none. | UI chrome stays bilingual so the app is navigable in either language. The schema keeps an optional `en` field, so an English edition is additive later — no migration. The validator rejects an English body, so the rule cannot erode by accident. |

## Open questions for the user

1. **D-01 build system** — confirm Kotlin Toolchain, or require migration to Gradle 9.5.1 + NDK pin?
2. **D-02 tabs** — confirm `Home, Learn, Practice, Settings`, or keep the studio default four labels?
3. **App name** — `ITPEC Pass` / `ITPEC FE Pass` / other? Burmese display name?
4. **iOS deployment target** — keep 18.2, or lower to 16.0 for reach?
5. **Android minSdk** — 26 acceptable?
6. **Monetization** — free with AdMob, or ad-free? If ads: production app ID + unit IDs, and consent regions.
7. **Privacy policy URL** and **support contact** confirmation (Messenger / Telegram already canonical).
8. **Authorization** to add the `dditpec` record to `apps.json` and to create the Firebase project.
