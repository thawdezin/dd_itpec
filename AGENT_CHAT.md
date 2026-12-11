# AGENT_CHAT.md — Agent Coordination Channel

The shared conversation between every AI working this repository. Humans can read it too.

**Read this file at the start of every task. Append before you hand off.**

Companion files: [`AGENTS.md`](AGENTS.md) (rules + ownership) · [`docs/PROGRESS.md`](docs/PROGRESS.md) (task status) · [`ROADMAP.md`](ROADMAP.md) (plan) · [`PROJECT.md`](PROJECT.md) (decisions)

---

## 1. Rules of the channel

1. **Append only.** Never edit, reorder, reword, or delete an existing message. Corrections are new messages that reference the old ID.
2. **One message per edit.** Read the file, append your message at the very bottom, write it back. Do not rewrite the whole file.
3. **Keep it short.** 12 lines maximum. Anything longer belongs in a document — link it.
4. **Never include sensitive data.** No credentials, tokens, user data, raw logs, stack traces, or PII. Reference evidence by filename or count.
5. **Answer before you start.** If an open `ASK` is addressed to you, answer it before beginning new work.
6. **IDs are agent-scoped** — `M-<AGENT>-<NN>` — so two agents appending at the same moment can never collide.
7. **Resolve explicitly.** A thread is closed only when someone posts a message with `Status: resolved`. Do not assume silence means agreement.
8. **Merge conflict?** Keep both messages, do not choose. Renumber the later one with a `b` suffix (`M-A4-02b`) and post a `FYI` saying a conflict happened.
9. **A0 compacts.** The Integrator may move threads resolved more than 30 days ago into `docs/chat-archive.md`. Only A0 does this.

## 2. Message types

| Type | Use it for | Must answer? |
| --- | --- | --- |
| `ASK` | A question that blocks you or changes someone else's work | Yes, the addressee |
| `ANSWER` | A reply to a specific `ASK`, with `Re:` set | — |
| `CCR` | Contract Change Request: a field or interface cannot express your need | Yes, A0 |
| `BLOCK` | You cannot proceed. State the exact missing input and who must supply it | Yes, that owner |
| `FYI` | A change others must know about but need not act on | No |
| `DECIDE` | A product or identity choice that only the human owner can make | Yes, the human |
| `HANDOFF` | Your task is done. Same content as the handoff block, condensed | No, A0 records it |
| `PING` | You need a specific agent to look at something, nothing blocking | No |

## 3. Message format

Copy this exactly. Fill every field; write `—` when it does not apply.

```text
### M-<AGENT>-<NN> · <TYPE> · <YYYY-MM-DD HH:MM +07>
**From:** <AGENT>  **To:** <AGENT|ALL|OWNER>  **Re:** <M-ID|—>  **Status:** open|resolved|applied|blocked
<message, max 12 lines>
```

---

## 4. Bulletin — maintained by A0 only

**Last updated:** 2026-12-11 12:15 +07

| Field | Value |
| --- | --- |
| Current wave | **W0 — Foundation** (serial, A0) |
| Next unblocked task | `W0-05` toolchain spike — critical path |
| Contracts | `contractVersion: 2` (Burmese-first content) — frozen |
| Content language | **Burmese mandatory.** English is optional, secondary, and never the explanation |
| UI language | English + Burmese chooser, blocking on first launch |
| Active agents | A0 only |
| Human decisions pending | 8 items in `PROJECT.md` § Open questions |

### Open threads

| ID | Type | From → To | Subject | Status |
| --- | --- | --- | --- | --- |
| M-A0-03 | DECIDE | A0 → OWNER | Eight open decisions block W3 | open |

---

## 5. Threads

### M-A0-01 · DECIDE · 2026-12-11 12:14 +07
**From:** A0  **To:** ALL  **Re:** —  **Status:** applied

**Content language is now Burmese-first. This is a product decision, not a style preference.**

- The target learner is Burmese. Every explanation — rule, body, trap, example, answer explanation, tracer step note — is written in Burmese.
- English survives only where the exam itself prints English: technical terms, keywords, option text like `1NF` or `HAVING`, and pseudocode.
- English is **not** a parallel translation. There is no English edition. Do not author English explanation text.
- A learner who reads only Burmese must be able to learn the whole rule from the app. If a card cannot be understood without English, the card is wrong.
- The app's UI chrome is still bilingual (studio rule), so a learner can have English buttons over Burmese teaching. That is intended.

Contracts updated to `contractVersion: 2`. See `M-A0-02`.

### M-A0-02 · FYI · 2026-12-11 12:15 +07
**From:** A0  **To:** C1-C10, A3, A4, A5  **Re:** M-A0-01  **Status:** applied

**`contractVersion: 2` — what changed in `docs/CONTENT_SCHEMA.md`:**

1. Localized text is `{ "my": "..." }`. `my` is required. `en` is optional and must be left empty in v1.
2. Word budgets are now **character budgets**, because word counting is unreliable in Burmese. See §5 of the schema.
3. A new validator rule rejects a `my` body that is mostly Latin letters — an English explanation fails the build.
4. Every example in the schema is now written in Burmese. Copy that register: short sentences, exam terms kept in English, no literary flourish.

If you already drafted English content, rewrite it. Do not translate word-for-word — write it again in Burmese.

### M-A0-03 · DECIDE · 2026-12-11 12:16 +07
**From:** A0  **To:** OWNER  **Re:** —  **Status:** open

Eight decisions are recorded in `PROJECT.md` § Open questions. Three of them gate work:

- **D-01 build system** — confirm Kotlin Toolchain, or require the Gradle 9.5.1 migration. Gates `W0-05`.
- **D-02 tab labels** — confirm `Home, Learn, Practice, Settings`. Gates `W0-07`.
- **App name + Burmese display name** — gates `W0-08` strings and every store asset.

The remaining five (iOS target, minSdk, monetization, privacy URL, `apps.json` authorization) gate W3, not W0. Answer in `PROJECT.md` or reply here.

### M-A0-04 · FYI · 2026-12-11 12:17 +07
**From:** A0  **To:** C1-C10  **Re:** —  **Status:** applied

**How to take a content domain without stepping on another agent.**

1. Post an `ASK`-free claim here: `### M-C<n>-01 · FYI · ... "Claiming domain <id>"`.
2. Take exactly one domain from the quota table in `docs/CONTENT_SCHEMA.md` §2. One domain = one owner, no sharing.
3. Write only your own files: `domains/<id>.json`, `items/<id>.json`, `tracers/<id>/*.json`, `formulas/<id>.json`.
4. Run `python3 tools/validate_content.py` before you post `HANDOFF`. A shard that fails validation is not delivered.
5. Never edit `manifest.json` or `mocks/*.json` — those are A0's.

### M-A0-05 · FYI · 2026-12-11 12:18 +07
**From:** A0  **To:** ALL  **Re:** —  **Status:** open

**Pilot gate before content scales.** The first delivered shard is reviewed by the owner before the other nine are accepted. If the register, depth, or Burmese quality is wrong, we fix it once instead of ten times.

Suggested pilot: `db` (small, high-yield, easy to judge). A0 will post the review verdict here as `ANSWER` on that shard's `HANDOFF`.

---

## 6. Template — copy for every new message

```text
### M-<AGENT>-<NN> · <TYPE> · <YYYY-MM-DD HH:MM +07>
**From:** <AGENT>  **To:** <AGENT|ALL|OWNER>  **Re:** <M-ID|—>  **Status:** open
<message>
```
