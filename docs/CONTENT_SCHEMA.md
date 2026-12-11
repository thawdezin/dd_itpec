# CONTENT_SCHEMA.md — Content Contract

`contractVersion: 2` · **Frozen after W0.** Changes require a CCR posted in `AGENT_CHAT.md` (see `AGENTS.md` §4.2).

**v2 change:** content is Burmese-first. English is optional, secondary, and never the explanation. Budgets are character counts, not word counts.

This contract exists so ten content agents can write shards in parallel and have them load, validate, and render without integration work.

---

## 1. Where content lives

```
shared/composeResources/files/
├── content/
│   ├── manifest.json                  # index + declared counts (A0-owned)
│   ├── domains/<domainId>.json        # topics + cards      (one owner per domain)
│   ├── items/<domainId>.json          # MCQ bank            (one owner per domain)
│   ├── tracers/<domainId>/<id>.json   # one file per tracer (one owner per domain)
│   ├── formulas/<domainId>.json       # cram sheet groups   (one owner per domain)
│   └── mocks/<mockId>.json            # frozen item id list (A0-owned)
└── AI_SECURITY_NOTICE.txt             # packaged notice     (A1-owned)
```

Rules:

- One domain = one owner. Nobody edits another domain's files, including "just fixing a typo".
- `manifest.json` and `mocks/*.json` are A0-owned because they must stay globally consistent.
- Files are UTF-8, LF line endings, no BOM, 2-space indent. No trailing commas.
- Content is loaded at runtime via `Res.readBytes("files/content/...")`. Never compile content into Kotlin source.

## 2. Domain registry and quotas

| # | `domainId` | Paper | Topics | Cards | Items | Tracers | Stars | Exam role |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| 1 | `math` | A | 6 | 18 | 60 | 0 | ★★★★ | Base conversion, two's complement, prefix/postfix, probability, queue utilization, regex |
| 2 | `algo` | A | 7 | 21 | 60 | 12 | ★★★★★ | Complexity, search/sort, tree/stack/queue/hash, DFS/BFS, automata |
| 3 | `arch` | A | 8 | 24 | 60 | 0 | ★★★★★ | CPU performance, cache, RAID/reliability, scheduling, page replacement, linker/loader |
| 4 | `db` | A | 6 | 18 | 60 | 0 | ★★★★★ | SQL, normalization, keys/closure, ACID, locking, log |
| 5 | `net` | A | 6 | 18 | 60 | 0 | ★★★★★ | OSI/device, protocols/ports, IP/subnet/NAT, ARP/DNS, flow vs error control, QoS/MIME |
| 6 | `sec` | A | 6 | 18 | 60 | 0 | ★★★★★ | CIA, MFA, crypto/signature, malware, injection, IDS/IPS/WAF, CSIRT |
| 7 | `se` | A | 6 | 18 | 60 | 0 | ★★★★★ | OOP, UML, patterns, testing/V-model, maintenance, Scrum/CMMI |
| 8 | `mgmt` | A | 7 | 21 | 60 | 0 | ★★★★ | Critical path, FP/EVM, SLA, capacity, audit, BPR/KPI, ERP/SCM/CRM, break-even, TQM |
| 9 | `pcode` | B | 8 | 24 | 80 | 48 | ★★★★★ | Subject B Q1–Q16 pseudocode patterns |
| 10 | `secb` | B | 4 | 12 | 40 | 0 | ★★★★★ | Subject B Q17–Q20 security scenarios |
| | **Total** | | **64** | **192** | **600** | **60** | | |

Quotas are a contract, not a suggestion. A shard that ships 40 items when the table says 60 fails validation.

## 3. Language — Burmese is the teaching language

The learner is Burmese. Content teaches in Burmese. This is the single most important rule in this document.

### 3.1 The text object

```json
{ "my": "ဆဲလ်တိုင်းတွင် ခွဲလို့မရသော တန်ဖိုးတစ်ခုတည်းသာ ရှိရမည်။" }
```

- `my` is **required** on every learner-visible field, and is the authoritative text.
- `en` is **optional and must be left empty in v1.** It exists only so a future English edition does not need a schema migration. Do not author it.
- A renderer shows `my` unless the UI locale is English **and** `en` is present. Since `en` is empty, every learner reads Burmese explanations regardless of UI language. That is intended.

### 3.2 How to write it

- Write Burmese sentences, not English sentences with Burmese words swapped in.
- Keep the exam's English term on first use, in parentheses: `ပုံမှန်ဖြစ်စေခြင်း (normalization)`. After that, Burmese is fine.
- Short sentences. One idea per sentence. A learner is reading this on a phone, standing in a bus.
- No literary register, no honorific padding, no textbook formality. Talk like a good tutor: `ဒီလိုမှတ်ပါ`, `ဒီနေရာမှာ မလွဲပါစေနဲ့`.
- Numbers, formulas, and pseudocode stay in their original form. Do not transliterate `O(n log n)` or `RAID 5`.
- Never write an explanation in English "for now" and plan to translate later. The validator rejects it.

### 3.3 What must be understandable without English

A learner who reads Burmese but no English must be able to:

1. Understand the rule from `rule` + `body`.
2. Recognise the trap from `trap`.
3. Follow the example from `example`.
4. Learn why the answer is right from `explain`.
5. Follow a trace from the step notes.

If any of those needs English prose, the field is wrong. English *terms* are fine; English *explanation* is not.

## 4. `manifest.json` (A0-owned)

```json
{
  "schemaVersion": 1,
  "contractVersion": 2,
  "contentVersion": "2026.12.1",
  "contentLanguage": "my",
  "domains": [
    {
      "id": "db",
      "paper": "A",
      "order": 4,
      "title": { "my": "ဒေတာဘေ့စ် (Database)" },
      "blurb": { "my": "SQL၊ key၊ normalization၊ transaction။" },
      "stars": 5,
      "topicCount": 6,
      "cardCount": 18,
      "itemCount": 60,
      "tracerCount": 0
    }
  ],
  "mocks": [
    { "id": "mockA1", "paper": "A", "durationMinutes": 90, "itemCount": 60 },
    { "id": "mockB1", "paper": "B", "durationMinutes": 100, "itemCount": 20 }
  ]
}
```

Declared counts are checked against the actual files. They are the cheapest way to catch a truncated shard.

## 5. Character budgets

Word counting is unreliable in Burmese, so every budget is a character count on `my`. The validator enforces these as errors.

| Field | Characters | Reading intent |
| --- | --- | --- |
| `rule` | ≤ 100 | The one sentence to recall |
| `body` | 180–320 | The explanation. 2–4 sentences |
| `trap` | ≤ 120 | The specific mistake the exam rewards |
| `example` | ≤ 140 | A concrete micro-example |
| `explain` | 120–280 | The rule, then why the answer follows |
| `stem` | ≤ 220 | Self-contained question |
| `choice` | ≤ 50 | One option |
| tracer step `note` | ≤ 80 | One clause, only where it helps |
| `formula.expr` | ≤ 80 | Must fit one line at 200% text |
| `formula.note` | ≤ 120 | When to use it |

A full card (`title` + `rule` + `body` + `trap` + `example`) should land between **440 and 680 characters** — that is 60–90 seconds of reading. If it does not fit, split the card. Do not grow the body.

## 6. `domains/<domainId>.json`

```json
{
  "schemaVersion": 1,
  "domainId": "db",
  "paper": "A",
  "topics": [
    {
      "id": "db.norm",
      "order": 1,
      "title": { "my": "ပုံမှန်ဖြစ်စေခြင်း (Normalization)" },
      "stars": 5,
      "estMinutes": 9,
      "examNote": { "my": "Subject A မှာ များသောအားဖြင့် နှစ်ခုမှ သုံးခုအထိ မေးတယ်။" },
      "cards": [
        {
          "id": "db.norm.c1",
          "order": 1,
          "title": { "my": "1NF — ဆဲလ်တစ်ခုလျှင် တန်ဖိုးတစ်ခုတည်း" },
          "rule": { "my": "ဆဲလ်တိုင်းမှာ ခွဲလို့မရတဲ့ တန်ဖိုးတစ်ခုတည်း ရှိရမယ်။" },
          "body": {
            "my": "ဆဲလ်တစ်ခုထဲမှာ ဖုန်းနံပါတ်နှစ်ခု ဒါမှမဟုတ် စာရင်းတစ်ခု ထည့်ထားရင် 1NF မပြည့်ဘူး။ 2NF၊ 3NF ကို မစဉ်းစားခင် အရင်ဆုံး row ခွဲပြီး တန်ဖိုးတစ်ခုစီ သီးသန့်ဖြစ်အောင် လုပ်ရမယ်။"
          },
          "trap": {
            "my": "ဇယားက သပ်ရပ်နေပုံရပေမယ့် ကော်လံတစ်ခုထဲမှာ \"09…, 09…\" ဆိုပြီး နှစ်ခုပါနေရင် 1NF မပြည့်ပါဘူး။"
          },
          "example": { "my": "Phone = \"09…, 09…\" ဖြစ်နေရင် ဖုန်းတစ်လုံးစီအတွက် row သီးသန့် ခွဲပါ။" },
          "tags": ["normalization", "1nf"]
        }
      ]
    }
  ]
}
```

| Field | Required | Rule |
| --- | --- | --- |
| `id` | yes | `"<domainId>.<topicSlug>"` / `"<domainId>.<topicSlug>.c<n>"`. Lowercase, dot-separated, `[a-z0-9.]` only. Globally unique. |
| `order` | yes | 1-based, contiguous inside the parent. |
| `stars` | yes | 1–5. Historical repeat frequency from `ITPEC_FE_Notes`, not difficulty. |
| `estMinutes` | yes | Whole minutes for the topic's cards, 3–15. |
| `examNote` | no | One sentence on how the topic appears in the paper. ≤ 120 chars. |
| `rule` | yes | The single sentence a learner must be able to recall. |
| `body` | yes | The explanation. Burmese. |
| `trap` | yes | The specific mistake the exam rewards. |
| `example` | yes | A concrete micro-example, not a second explanation. |
| `tags` | no | Lowercase slugs for search. Reuse existing tags. |

## 7. `items/<domainId>.json`

```json
{
  "schemaVersion": 1,
  "domainId": "db",
  "items": [
    {
      "id": "db.norm.q01",
      "topicId": "db.norm",
      "paper": "A",
      "difficulty": 2,
      "targetSeconds": 60,
      "stem": {
        "my": "Relation တစ်ခုမှာ ဖုန်းနံပါတ်များကို ကော်လံတစ်ခုတည်းမှာ သိမ်းထားတယ်။ ပထမဆုံး ချိုးဖောက်တဲ့ normal form က ဘယ်ဟာလဲ။"
      },
      "choices": [
        { "id": "A", "text": { "my": "1NF" } },
        { "id": "B", "text": { "my": "2NF" } },
        { "id": "C", "text": { "my": "3NF" } },
        { "id": "D", "text": { "my": "BCNF" } }
      ],
      "answerId": "A",
      "explain": {
        "my": "1NF က ဆဲလ်တစ်ခုလျှင် ခွဲလို့မရတဲ့ တန်ဖိုးတစ်ခု လိုတယ်။ ဒါကြောင့် ကော်လံတစ်ခုထဲမှာ စာရင်းရှိနေရင် key အခြေခံစည်းမျဉ်းတွေ မစဉ်းစားခင် 1NF ကို အရင်ချိုးဖောက်တယ်။"
      },
      "trapTag": "list-in-one-cell",
      "errorTag": "K"
    }
  ]
}
```

| Field | Required | Rule |
| --- | --- | --- |
| `id` | yes | `"<domainId>.<topicSlug>.q<nn>"`, globally unique. |
| `topicId` | yes | Must exist in the same domain's `domains` file. |
| `paper` | yes | `"A"` or `"B"`, must match the domain's paper. |
| `difficulty` | yes | 1–5. 1 = recall, 2 = one step, 3 = two steps or a small calculation, 4 = multi-step, 5 = multi-step plus a trap. |
| `targetSeconds` | yes | 45–90. Subject A default 60, Subject B default 120. |
| `stem` | yes | Burmese. Self-contained; no "see above". |
| `choices` | yes | Exactly 4 for paper A, 4–5 for paper B. IDs `A`, `B`, `C`, `D` (`E` for the 5th). |
| `answerId` | yes | Must equal one of the choice IDs. Exactly one correct answer. |
| `explain` | yes | Burmese. States the rule, then why the answer follows. Never a bare `အဖြေမှန်တယ်` with no reason. |
| `trapTag` | yes | Kebab-case slug for the mistake this item catches. Reuse before inventing. |
| `errorTag` | yes | `K` knowledge, `T` tracing, `C` calculation, `R` reading, `M` time management. Drives the learner's weak-area report. |

Item quality bar:

- Distractors must be *plausible* — a common wrong rule, not a nonsense option.
- No "all of the above" / "none of the above".
- No negative stems unless the exam genuinely uses them, and then make the negation unmistakable in Burmese too.
- No item may be answerable from the option lengths alone. Keep choices similar in shape and length.
- Calculations must be solvable in the target time on paper. Show the arithmetic in `explain`.
- The `explain` must teach the rule, not just confirm the letter.

## 8. `tracers/<domainId>/<id>.json`

```json
{
  "schemaVersion": 1,
  "id": "pcode.loop.sum01",
  "domainId": "pcode",
  "topicId": "pcode.loop",
  "paper": "B",
  "difficulty": 2,
  "targetSeconds": 120,
  "title": { "my": "Array တစ်ခုရဲ့ ပေါင်းလဒ်" },
  "code": [
    { "line": 1, "indent": 0, "text": "sum = 0" },
    { "line": 2, "indent": 0, "text": "FOR i = 1 TO n" },
    { "line": 3, "indent": 1, "text": "sum = sum + A[i]" },
    { "line": 4, "indent": 0, "text": "NEXT i" },
    { "line": 5, "indent": 0, "text": "PRINT sum" }
  ],
  "inputs": [
    { "name": "n", "value": "4" },
    { "name": "A", "value": "[3, 1, 4, 2]" }
  ],
  "steps": [
    { "step": 1, "line": 1, "vars": [{ "name": "sum", "value": "0" }], "changed": ["sum"] },
    {
      "step": 2,
      "line": 2,
      "vars": [{ "name": "sum", "value": "0" }, { "name": "i", "value": "1" }],
      "changed": ["i"],
      "note": { "my": "ပထမအကြိမ် လည်ပတ်တယ်။" }
    },
    {
      "step": 3,
      "line": 3,
      "vars": [{ "name": "sum", "value": "3" }, { "name": "i", "value": "1" }],
      "arrays": [{ "name": "A", "cells": ["3", "1", "4", "2"], "changedIndex": 0 }],
      "changed": ["sum"]
    }
  ],
  "finalOutput": "10",
  "question": {
    "stem": { "my": "ဘယ်တန်ဖိုး ထွက်မလဲ။" },
    "choices": [
      { "id": "A", "text": { "my": "7" } },
      { "id": "B", "text": { "my": "10" } },
      { "id": "C", "text": { "my": "11" } },
      { "id": "D", "text": { "my": "Array error" } }
    ],
    "answerId": "B",
    "explain": {
      "my": "Loop က ဒြပ်စင်တစ်ခုစီကို တစ်ကြိမ်စီ ပေါင်းတယ် — 3 + 1 + 4 + 2 = 10။ sum ကို 0 ကနေ စထားလို့ မလိုအပ်တဲ့ တန်ဖိုး မပါဝင်ဘူး။"
    }
  }
}
```

| Field | Required | Rule |
| --- | --- | --- |
| `id` | yes | `"<domainId>.<topicSlug>.<slug><nn>"`, globally unique across all tracer files. |
| `code` | yes | 3–20 lines. `line` is 1..n contiguous. `indent` is 0–4. `text` uses exam pseudocode style (`FOR`, `WHILE`, `IF`, `ENDIF`, `NEXT`, `PRINT`, `RETURN`), not any real language. |
| `inputs` | yes | 0–4 named inputs. Values are display strings, arrays as `[a, b, c]`. |
| `steps` | yes | One entry per executed line, including repeated loop bodies. `step` is 1..n contiguous. `line` must exist in `code`. |
| `vars` | yes | Full variable snapshot at that step, in display order. Value is a display string (`"-"` for not yet assigned). |
| `arrays` | no | Present only when an array is read or mutated. `changedIndex` is 0-based or `-1`. |
| `changed` | yes | Names of variables/arrays that changed at this step. Drives the highlight animation. May be empty only on step 1. |
| `note` | no | One Burmese clause, ≤ 80 chars. Use it at the loop boundary and the final step, not on every step. |
| `finalOutput` | yes | Exactly what the program prints or returns. Must match the last step's state. |
| `question` | yes | Same shape and rules as an item, with 4 choices. `answerId` must be consistent with `finalOutput`. |

Tracer authoring rules:

- Trace **every** executed line, including the loop test line, so the learner can see why the loop stops.
- The first step is the first executed statement, not the declaration block.
- Never hide a step to shorten the file. A 20-line program with 40 steps is normal.
- The `question` must be answerable *from the trace*. If it needs a fact not in the program, it is an item, not a tracer.
- Variable names stay as the exam writes them (`sum`, `i`, `A`). Do not rename them to Burmese — the exam will not.

## 9. `formulas/<domainId>.json`

```json
{
  "schemaVersion": 1,
  "domainId": "arch",
  "groups": [
    {
      "id": "arch.cpu",
      "order": 1,
      "title": { "my": "CPU စွမ်းဆောင်ရည်" },
      "entries": [
        {
          "id": "arch.cpu.cpi",
          "expr": "CPU time = instruction count x CPI / clock frequency",
          "note": { "my": "မခွဲမီ MHz ကို Hz ပြောင်းပါ။" },
          "tags": ["cpi", "performance"]
        }
      ]
    }
  ]
}
```

`expr` is plain text, ASCII operators only (`x`, `/`, `-`, `^`, `sqrt`). No LaTeX, no Unicode math. It renders in the app font, so keep it short enough to fit one line at 200% text.

## 10. `mocks/<mockId>.json` (A0-owned)

```json
{
  "schemaVersion": 1,
  "id": "mockA1",
  "paper": "A",
  "durationMinutes": 90,
  "title": { "my": "Mock A · ၁" },
  "blueprint": { "math": 8, "algo": 6, "arch": 8, "db": 7, "net": 7, "sec": 7, "se": 7, "mgmt": 10 },
  "itemIds": ["math.base.q03", "math.base.q11"]
}
```

- `itemIds` is frozen at authoring time. No runtime randomisation for a numbered mock — a mock must be reproducible so a learner can compare attempts.
- Count must equal the declared `itemCount` in `manifest.json`, with no duplicates inside a mock.
- Paper A mocks follow the blueprint above (60 items). Paper B mocks are 16 `pcode` + 4 `secb` (20 items).
- Item order follows the exam's topic flow: math → arch → db → net → sec → se → mgmt.

## 11. Validation

`python3 tools/validate_content.py` must pass before any content handoff. It enforces:

1. Valid JSON, `schemaVersion == 1`, `contractVersion == 2`, expected top-level keys.
2. Globally unique IDs; every ID starts with its `domainId`.
3. Every `topicId` resolves in the same domain.
4. `answerId` exists in `choices`; choice count 4 (paper A) or 4–5 (paper B).
5. `my` present and non-blank on every learner-visible field. `en`, if present, must be non-blank.
6. **Language gate:** in every `my` field, Myanmar-script characters (U+1000–U+109F) must be at least 40% of all letters. An English explanation fails here.
7. Character budgets from §5.
8. `manifest.json` counts match reality.
9. Tracer structural rules: contiguous `line`/`step`, `changed` ⊆ known names, `finalOutput` non-empty, `question.answerId` consistent.
10. Mock `itemIds` exist, count matches, no duplicates, paper mix correct.
11. Banned patterns: HTML tags, URLs, emoji, `TBD`, `TODO`, `lorem`, double spaces, trailing whitespace.

A shard that fails validation is not delivered. Do not ask for a validation exception; fix the shard.

## 12. Originality rules (non-negotiable)

- Never copy question text, option text, figures, tables, or answer keys from `all_old_question/` or any published paper.
- Do not paraphrase a specific official question so closely that it is recognisable. Write a *new* question that tests the same rule.
- Change every number, name, and scenario. Use generic actors (`ဝန်ထမ်းတစ်ဦး`, `ကုမ္ပဏီ X`, `host H1`).
- No real company, product, or person names. No real URLs, IPs, or domains in scenarios.
- No claim that an item appeared in a real exam. The app must not imply official endorsement.
- Where the learner needs real practice, the app links out to the official papers rather than embedding them.

## 13. Content Definition of Done

1. `python3 tools/validate_content.py` passes with zero warnings.
2. Counts match the quota table in §2 exactly.
3. Every card is 60–90 seconds of reading when read aloud once, in Burmese.
4. A learner who reads only Burmese can learn the rule from the card alone.
5. Every item has a plausible distractor set and an `explain` that names the rule.
6. Every tracer plays from step 1 to `finalOutput` without a gap or contradiction.
7. Stars match the historical frequency table in `ITPEC_FE_Notes/README.md`.
8. The Burmese sounds like a tutor talking, not a translation. No sentence a native reader would flag as unnatural.
9. No content is recognisable as a copied official question.
10. Handoff block reports counts per file and any topic intentionally left at fewer cards, with the reason.
