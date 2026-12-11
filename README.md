# ITPEC FE Pass Companion (DDITPEC)

An offline-first study companion for the **ITPEC Fundamental Information Technology Engineer (FE)** exam — built to get a candidate to 60/100 on **both** Subject A and Subject B in the shortest possible time.

Read 90-second rule cards, trace pseudocode step by step, drill 90-second questions, review mistakes on a schedule, and watch a per-subject readiness number move.

**The app teaches in Burmese.** UI chrome is bilingual (English / မြန်မာ chooser); every explanation is written in Burmese, because the audience is Burmese. English appears only as exam terminology and pseudocode.

## Start here

| Document | What it is |
| --- | --- |
| [`START_HERE.md`](START_HERE.md) | One file to hand a new AI — paste-block prompt, read order, do-not list |
| [`AGENTS.md`](AGENTS.md) | Entry point for every agent: rules, ownership, multi-agent protocol, mandatory security policies |
| [`AGENT_CHAT.md`](AGENT_CHAT.md) | Shared channel between agents — bulletin, claims, questions, blockers, handoffs |
| [`PROJECT.md`](PROJECT.md) | Product identity, targets, IDs, threat model, decision log, open questions |
| [`ROADMAP.md`](ROADMAP.md) | Product thesis, content budget, agent roster, task tables, verification matrix |
| [`docs/UI_CONTRACT.md`](docs/UI_CONTRACT.md) | Frozen design tokens, navigation graph, screen and state contracts |
| [`docs/CONTENT_SCHEMA.md`](docs/CONTENT_SCHEMA.md) | Frozen content format, quotas, Burmese authoring and originality rules |
| [`SECURITY.md`](SECURITY.md) | Security policy, protected assets, release gate |
| [`AI_USAGE_POLICY.md`](AI_USAGE_POLICY.md) | Authorization boundary for AI and automated tools |
| [`docs/PROGRESS.md`](docs/PROGRESS.md) | Task status board (single writer: integrator) |
| [`docs/VERIFICATION.md`](docs/VERIFICATION.md) | Verification evidence log |

Canonical studio rule set (read it, do not copy it): `/Users/thawdezin/StudioProjects/CMP_KMP_RULE/`.

## Scope

- **In:** Android + iOS, bilingual UI, Burmese content, offline study loop, 192 rule cards, 600 practice items, 60 pseudocode tracers, 3 Subject A mocks, 2 Subject B mocks.
- **Out:** accounts, cloud sync, social features, AI tutor, video, desktop/web, paid tiers, verbatim official questions, an English content edition.

Content is **original**, written against published exam patterns. Official past papers are linked, never reproduced.

## Project layout

```
androidApp/          Android application module
iosApp/              iOS application module (Xcode project, SPM only)
shared/              Compose UI + business logic + platform actuals
  src/                 common source root
  src@android/         Android-only source
  src@ios/             iOS-only source
  composeResources/    fonts, strings, bundled study content
docs/                contracts, progress, verification
tools/               content validator, output scanner, local gate
```

This project uses the [Kotlin Toolchain](https://kotlin-toolchain.org/dev/) (`project.yaml`, `module.yaml`). The `kotlin` / `kotlin.bat` wrappers self-bootstrap the pinned toolchain, so no separate installation is required.

```bash
./kotlin build              # build everything
./kotlin test               # run tests
./kotlin run -m androidApp
./kotlin run -m iosApp
```

## Contributing rules (short version)

1. Read `AGENTS.md` and the `AGENT_CHAT.md` bulletin before touching anything.
2. Stay inside your owned paths. The integrator is the only merger.
3. Never copy an official exam question into the app.
4. Content explains in **Burmese**. English terms only, no English explanations.
5. No `print` / `println` / `NSLog` / `Log.*` in app code — diagnostics go through the allow-listed logger.
6. UI strings need English **and** Burmese; content needs Burmese only.
7. `Not verified` is an honest answer. "Done" without evidence is not.

---

Learn more about [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html), [Kotlin Toolchain](https://kotlin-toolchain.org/dev/), [Compose Multiplatform](https://kotlinlang.org/compose-multiplatform/).
