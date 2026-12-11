# START_HERE.md — paste this to any AI

One file to hand a new AI. It tells the agent what to read, what to do, and where to talk.

---

## Copy-paste prompt

> You are joining a multi-agent team working on the repo at `/Users/thawdezin/StudioProjects/DDITPEC`.
>
> **Read these files in this order before doing anything:**
> 1. `AGENTS.md` — rules, file ownership, multi-agent protocol, security policies
> 2. `AGENT_CHAT.md` — the bulletin and any open message addressed to you
> 3. `PROJECT.md` — product identity, IDs, decisions, open questions
> 4. `ROADMAP.md` — find your task ID, its owner, and its dependencies
> 5. `docs/UI_CONTRACT.md` and `docs/CONTENT_SCHEMA.md` — frozen contracts
>
> Then:
> - Claim your task by appending an `FYI` message to `AGENT_CHAT.md`. Use an agent-scoped ID (`M-<YOURCODE>-01`).
> - Work only inside the paths your role owns (`AGENTS.md` §4.1). Never edit another agent's files.
> - Run `python3 tools/validate_content.py` if you touched content.
> - Finish by appending a `HANDOFF` message to `AGENT_CHAT.md` with this block:
>   `TASK / STATUS / FILES / CONTRACT / EVIDENCE / NOT VERIFIED / NEXT`
>
> **Non-negotiable:**
> - Learning content is written in **Burmese**. English only for exam terms and pseudocode. Never write an English explanation.
> - Never copy an official ITPEC question, option, or answer key into the app. Write new items on the same pattern.
> - Never print, log, or paste secrets, tokens, user data, raw logs, or stack traces.
> - No `print` / `println` / `NSLog` / `Log.*` in app code.
> - If two rules conflict, or an ID/credential/version is missing, stop and ask. Do not guess.
> - `Not verified` is an honest result. "Done" without evidence is not.
>
> Report back to me in English or Burmese, whichever is shorter.

---

## What each file is for

| Question | File |
| --- | --- |
| **Where do the AIs talk to each other?** | `AGENT_CHAT.md` — append-only channel. Read the bulletin, post your claim, post your handoff. |
| **What are the rules?** | `AGENTS.md` — including who owns which paths. |
| **What is this product?** | `PROJECT.md` — identity, IDs, decisions D-01…D-07. |
| **What should be built, in what order?** | `ROADMAP.md` — 66 task IDs across waves W0–W4. |
| **What exactly should a screen look like?** | `docs/UI_CONTRACT.md` |
| **What exactly should content look like?** | `docs/CONTENT_SCHEMA.md` |
| **What is done and what is left?** | `docs/PROGRESS.md` |
| **What was actually verified?** | `docs/VERIFICATION.md` |

## The one-line version

Tell the AI: **"Read `START_HERE.md` and follow it."**

If it can read only one file, that file is `AGENTS.md`. If it can read two, add `AGENT_CHAT.md`.

## Do not paste into an AI

- Credentials, tokens, signing keys, AdMob production IDs
- Real user data or support reports
- Contents of `all_old_question/` PDFs (copyright — point the AI at `docs/CONTENT_SCHEMA.md` §12 instead)
