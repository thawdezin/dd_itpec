#!/usr/bin/env python3
"""Validate DDITPEC study content against docs/CONTENT_SCHEMA.md (contractVersion 2).

Usage:
    python3 tools/validate_content.py [--root PATH] [--verbose]

Exit codes: 0 = clean, 1 = errors found, 2 = content root missing.

No third-party dependencies. Stdlib only, so any agent can run it.
"""

from __future__ import annotations

import json
import os
import re
import sys
from collections import Counter

SCHEMA_VERSION = 1
CONTRACT_VERSION = 2

DEFAULT_ROOT = os.path.join("shared", "composeResources", "files", "content")

# domainId -> (paper, topics, cards, items, tracers)
QUOTAS = {
    "math": ("A", 6, 18, 60, 0),
    "algo": ("A", 7, 21, 60, 12),
    "arch": ("A", 8, 24, 60, 0),
    "db": ("A", 6, 18, 60, 0),
    "net": ("A", 6, 18, 60, 0),
    "sec": ("A", 6, 18, 60, 0),
    "se": ("A", 6, 18, 60, 0),
    "mgmt": ("A", 7, 21, 60, 0),
    "pcode": ("B", 8, 24, 80, 48),
    "secb": ("B", 4, 12, 40, 0),
}

# field -> (min, max) characters, None means unbounded on that side
BUDGETS = {
    "rule": (1, 100),
    "body": (180, 320),
    "trap": (1, 120),
    "example": (1, 140),
    "explain": (120, 280),
    "stem": (1, 220),
    "choice": (1, 50),
    "note": (1, 80),
    "examNote": (1, 120),
    "blurb": (1, 120),
    "title": (1, 80),
    "expr": (1, 80),
    "formulaNote": (1, 120),
}

# Fields that must be Burmese prose. Terms-only fields (title, choice, expr) are exempt.
PROSE_FIELDS = {"body", "explain", "trap", "example", "stem", "note", "examNote", "blurb", "formulaNote"}

MYANMAR = re.compile(r"[\u1000-\u109F\uA9E0-\uA9FF\uAA60-\uAA7F]")
LETTER = re.compile(r"[^\W\d_]", re.UNICODE)
BANNED = [
    (re.compile(r"<[A-Za-z/][^>]*>"), "contains an HTML/XML tag"),
    (re.compile(r"https?://"), "contains a URL"),
    (re.compile(r"\bTODO\b"), "contains TODO"),
    (re.compile(r"\bTBD\b"), "contains TBD"),
    (re.compile(r"\blorem\b", re.IGNORECASE), "contains lorem"),
    (re.compile(r"  +"), "contains a double space"),
    (re.compile(r"[\U0001F300-\U0001FAFF\u2600-\u27BF]"), "contains an emoji"),
]
ID_RE = re.compile(r"^[a-z0-9]+(\.[a-z0-9]+)+$")

errors: list[str] = []
warnings: list[str] = []
seen_ids: dict[str, str] = {}
counts: Counter = Counter()


def err(path: str, where: str, msg: str) -> None:
    errors.append(f"{path} :: {where} :: {msg}")


def warn(path: str, where: str, msg: str) -> None:
    warnings.append(f"{path} :: {where} :: {msg}")


def load(path: str):
    try:
        with open(path, encoding="utf-8") as fh:
            return json.load(fh)
    except FileNotFoundError:
        return None
    except json.JSONDecodeError as exc:
        err(path, "-", f"invalid JSON: {exc}")
        return None


def check_l10n(path: str, where: str, value, field: str) -> str | None:
    """Validate a { "my": ... } object. Returns the Burmese text when usable."""
    if not isinstance(value, dict):
        err(path, where, "expected an object like {\"my\": \"...\"}")
        return None
    my = value.get("my")
    if not isinstance(my, str) or not my.strip():
        err(path, where, "missing or blank `my`")
        return None
    en = value.get("en")
    if en is not None and (not isinstance(en, str) or not en.strip()):
        err(path, where, "`en` is present but blank; omit it entirely in v1")
    text = my.strip()

    if text != my:
        err(path, where, "leading or trailing whitespace")
    for pattern, message in BANNED:
        if pattern.search(text):
            err(path, where, message)

    lo, hi = BUDGETS.get(field, (None, None))
    n = len(text)
    if lo is not None and n < lo:
        err(path, where, f"{n} chars, below the {lo} minimum for `{field}`")
    if hi is not None and n > hi:
        err(path, where, f"{n} chars, above the {hi} maximum for `{field}`")

    if field in PROSE_FIELDS:
        letters = LETTER.findall(text)
        if letters:
            myanmar = len(MYANMAR.findall(text))
            ratio = myanmar / len(letters)
            if ratio < 0.40:
                err(
                    path,
                    where,
                    f"language gate: only {ratio:.0%} Myanmar letters — this field must be Burmese prose, "
                    f"not English (D-07)",
                )
    return text


def register_id(path: str, where: str, ident, domain_id: str) -> None:
    if not isinstance(ident, str) or not ident:
        err(path, where, "missing id")
        return
    if not ID_RE.match(ident):
        err(path, where, f"id `{ident}` must be lowercase dot-separated [a-z0-9.]")
    if not ident.startswith(domain_id + "."):
        err(path, where, f"id `{ident}` must start with `{domain_id}.`")
    if ident in seen_ids:
        err(path, where, f"duplicate id `{ident}` (already used in {seen_ids[ident]})")
    else:
        seen_ids[ident] = path


def check_domain_file(path: str, data: dict) -> None:
    domain_id = data.get("domainId")
    if domain_id not in QUOTAS:
        err(path, "domainId", f"unknown domain `{domain_id}`")
        return
    paper, _, _, _, _ = QUOTAS[domain_id]
    if data.get("paper") != paper:
        err(path, "paper", f"expected `{paper}` for domain `{domain_id}`")

    topics = data.get("topics")
    if not isinstance(topics, list) or not topics:
        err(path, "topics", "expected a non-empty list")
        return

    for ti, topic in enumerate(topics):
        tw = f"topics[{ti}]"
        register_id(path, tw, topic.get("id"), domain_id)
        check_l10n(path, f"{tw}.title", topic.get("title"), "title")
        if not isinstance(topic.get("order"), int):
            err(path, f"{tw}.order", "expected an integer")
        if topic.get("stars") not in (1, 2, 3, 4, 5):
            err(path, f"{tw}.stars", "expected 1-5")
        est = topic.get("estMinutes")
        if not isinstance(est, int) or not (3 <= est <= 15):
            err(path, f"{tw}.estMinutes", "expected an integer 3-15")
        if "examNote" in topic:
            check_l10n(path, f"{tw}.examNote", topic["examNote"], "examNote")

        cards = topic.get("cards")
        if not isinstance(cards, list) or not cards:
            err(path, f"{tw}.cards", "expected a non-empty list")
            continue
        counts["cards"] += len(cards)
        for ci, card in enumerate(cards):
            cw = f"{tw}.cards[{ci}]"
            register_id(path, cw, card.get("id"), domain_id)
            for field in ("title", "rule", "body", "trap", "example"):
                if field not in card:
                    err(path, f"{cw}.{field}", "missing required field")
                else:
                    check_l10n(path, f"{cw}.{field}", card[field], field)


def check_items_file(path: str, data: dict) -> None:
    domain_id = data.get("domainId")
    if domain_id not in QUOTAS:
        err(path, "domainId", f"unknown domain `{domain_id}`")
        return
    paper = QUOTAS[domain_id][0]
    if data.get("paper") is not None and data.get("paper") != paper:
        err(path, "paper", f"expected `{paper}`")

    items = data.get("items")
    if not isinstance(items, list):
        err(path, "items", "expected a list")
        return
    counts["items"] += len(items)

    for ii, item in enumerate(items):
        iw = f"items[{ii}]"
        register_id(path, iw, item.get("id"), domain_id)
        topic_id = item.get("topicId")
        if not isinstance(topic_id, str) or not topic_id:
            err(path, f"{iw}.topicId", "missing topicId")
        if item.get("paper") != paper:
            err(path, f"{iw}.paper", f"expected `{paper}`")
        difficulty = item.get("difficulty")
        if not isinstance(difficulty, int) or not (1 <= difficulty <= 5):
            err(path, f"{iw}.difficulty", "expected an integer 1-5")
        target = item.get("targetSeconds")
        if not isinstance(target, int) or not (45 <= target <= 90):
            err(path, f"{iw}.targetSeconds", "expected an integer 45-90")
        check_l10n(path, f"{iw}.stem", item.get("stem"), "stem")
        check_l10n(path, f"{iw}.explain", item.get("explain"), "explain")

        choices = item.get("choices")
        expected = (4, 4) if paper == "A" else (4, 5)
        if not isinstance(choices, list) or not (expected[0] <= len(choices) <= expected[1]):
            err(path, f"{iw}.choices", f"expected {expected[0]}-{expected[1]} choices for paper {paper}")
            continue
        choice_ids = []
        for ci, choice in enumerate(choices):
            cid = choice.get("id")
            if not isinstance(cid, str) or not cid:
                err(path, f"{iw}.choices[{ci}].id", "missing id")
            else:
                choice_ids.append(cid)
            check_l10n(path, f"{iw}.choices[{ci}].text", choice.get("text"), "choice")
        if len(set(choice_ids)) != len(choice_ids):
            err(path, f"{iw}.choices", "duplicate choice ids")
        if item.get("answerId") not in choice_ids:
            err(path, f"{iw}.answerId", f"`{item.get('answerId')}` is not one of {choice_ids}")
        if not isinstance(item.get("trapTag"), str) or not item.get("trapTag"):
            err(path, f"{iw}.trapTag", "missing trapTag")
        if item.get("errorTag") not in ("K", "T", "C", "R", "M"):
            err(path, f"{iw}.errorTag", "expected one of K, T, C, R, M")


def check_tracer_file(path: str, data: dict) -> None:
    domain_id = data.get("domainId")
    if domain_id not in QUOTAS:
        err(path, "domainId", f"unknown domain `{domain_id}`")
        return
    register_id(path, "id", data.get("id"), domain_id)
    check_l10n(path, "title", data.get("title"), "title")

    code = data.get("code")
    if not isinstance(code, list) or not (3 <= len(code) <= 20):
        err(path, "code", "expected 3-20 lines")
        return
    lines = []
    for li, line in enumerate(code):
        lw = f"code[{li}]"
        if line.get("line") != li + 1:
            err(path, f"{lw}.line", f"expected {li + 1} (contiguous from 1)")
        if not isinstance(line.get("indent"), int) or not (0 <= line["indent"] <= 4):
            err(path, f"{lw}.indent", "expected an integer 0-4")
        text = line.get("text")
        if not isinstance(text, str) or not text.strip():
            err(path, f"{lw}.text", "missing text")
        lines.append(li + 1)

    inputs = data.get("inputs")
    if not isinstance(inputs, list) or len(inputs) > 4:
        err(path, "inputs", "expected a list of 0-4 entries")

    steps = data.get("steps")
    if not isinstance(steps, list) or not steps:
        err(path, "steps", "expected a non-empty list")
        return
    counts["steps"] += len(steps)
    names = set()
    for si, step in enumerate(steps):
        sw = f"steps[{si}]"
        if step.get("step") != si + 1:
            err(path, f"{sw}.step", f"expected {si + 1} (contiguous from 1)")
        if step.get("line") not in lines:
            err(path, f"{sw}.line", f"`{step.get('line')}` is not a code line")
        for var in step.get("vars") or []:
            if not isinstance(var.get("name"), str) or not var.get("name"):
                err(path, f"{sw}.vars", "entry without a name")
            else:
                names.add(var["name"])
            if not isinstance(var.get("value"), str):
                err(path, f"{sw}.vars", "value must be a display string")
        for arr in step.get("arrays") or []:
            if isinstance(arr.get("name"), str):
                names.add(arr["name"])
            cells = arr.get("cells")
            if not isinstance(cells, list) or not all(isinstance(c, str) for c in cells):
                err(path, f"{sw}.arrays", "cells must be a list of display strings")
            if not isinstance(arr.get("changedIndex"), int):
                err(path, f"{sw}.arrays", "changedIndex must be an integer")
        changed = step.get("changed")
        if not isinstance(changed, list):
            err(path, f"{sw}.changed", "expected a list")
        elif si > 0 and not changed:
            warn(path, f"{sw}.changed", "no changed names after the first step")
        if "note" in step:
            check_l10n(path, f"{sw}.note", step["note"], "note")

    for si, step in enumerate(steps):
        for name in step.get("changed") or []:
            if name not in names:
                err(path, f"steps[{si}].changed", f"`{name}` is not a known variable or array")

    out = data.get("finalOutput")
    if not isinstance(out, str) or not out.strip():
        err(path, "finalOutput", "missing finalOutput")

    question = data.get("question")
    if not isinstance(question, dict):
        err(path, "question", "missing question block")
        return
    check_l10n(path, "question.stem", question.get("stem"), "stem")
    check_l10n(path, "question.explain", question.get("explain"), "explain")
    choices = question.get("choices")
    if not isinstance(choices, list) or len(choices) != 4:
        err(path, "question.choices", "expected exactly 4 choices")
        return
    ids = [c.get("id") for c in choices]
    for ci, choice in enumerate(choices):
        check_l10n(path, f"question.choices[{ci}].text", choice.get("text"), "choice")
    if question.get("answerId") not in ids:
        err(path, "question.answerId", f"`{question.get('answerId')}` is not one of {ids}")


def check_formula_file(path: str, data: dict) -> None:
    domain_id = data.get("domainId")
    if domain_id not in QUOTAS:
        err(path, "domainId", f"unknown domain `{domain_id}`")
        return
    groups = data.get("groups")
    if not isinstance(groups, list) or not groups:
        err(path, "groups", "expected a non-empty list")
        return
    for gi, group in enumerate(groups):
        gw = f"groups[{gi}]"
        check_l10n(path, f"{gw}.title", group.get("title"), "title")
        entries = group.get("entries")
        if not isinstance(entries, list) or not entries:
            err(path, f"{gw}.entries", "expected a non-empty list")
            continue
        for ei, entry in enumerate(entries):
            ew = f"{gw}.entries[{ei}]"
            register_id(path, ew, entry.get("id"), domain_id)
            expr = entry.get("expr")
            if not isinstance(expr, str) or not expr.strip():
                err(path, f"{ew}.expr", "missing expr")
            else:
                lo, hi = BUDGETS["expr"]
                if not (lo <= len(expr) <= hi):
                    err(path, f"{ew}.expr", f"{len(expr)} chars, expected {lo}-{hi}")
            check_l10n(path, f"{ew}.note", entry.get("note"), "formulaNote")


def main() -> int:
    root = DEFAULT_ROOT
    args = sys.argv[1:]
    if "--root" in args:
        root = args[args.index("--root") + 1]
    verbose = "--verbose" in args

    content = os.path.join(root)
    if not os.path.isdir(content):
        print(f"ERROR content root not found: {content}", file=sys.stderr)
        return 2

    manifest_path = os.path.join(content, "manifest.json")
    manifest = load(manifest_path)
    if manifest is None:
        err(manifest_path, "-", "manifest.json is missing or unreadable")
        manifest = {}

    if manifest.get("schemaVersion") != SCHEMA_VERSION:
        err(manifest_path, "schemaVersion", f"expected {SCHEMA_VERSION}")
    if manifest.get("contractVersion") != CONTRACT_VERSION:
        err(manifest_path, "contractVersion", f"expected {CONTRACT_VERSION} (Burmese-first content)")
    if manifest.get("contentLanguage") != "my":
        err(manifest_path, "contentLanguage", "expected `my`")

    domains_dir = os.path.join(content, "domains")
    items_dir = os.path.join(content, "items")
    tracers_dir = os.path.join(content, "tracers")
    formulas_dir = os.path.join(content, "formulas")
    mocks_dir = os.path.join(content, "mocks")

    domain_files = sorted(f for f in os.listdir(domains_dir)) if os.path.isdir(domains_dir) else []
    item_files = sorted(f for f in os.listdir(items_dir)) if os.path.isdir(items_dir) else []

    for name in domain_files:
        if not name.endswith(".json"):
            continue
        path = os.path.join(domains_dir, name)
        data = load(path)
        if isinstance(data, dict):
            if data.get("schemaVersion") != SCHEMA_VERSION:
                err(path, "schemaVersion", f"expected {SCHEMA_VERSION}")
            check_domain_file(path, data)

    for name in item_files:
        if not name.endswith(".json"):
            continue
        path = os.path.join(items_dir, name)
        data = load(path)
        if isinstance(data, dict):
            if data.get("schemaVersion") != SCHEMA_VERSION:
                err(path, "schemaVersion", f"expected {SCHEMA_VERSION}")
            check_items_file(path, data)

    if os.path.isdir(tracers_dir):
        for domain in sorted(os.listdir(tracers_dir)):
            domain_path = os.path.join(tracers_dir, domain)
            if not os.path.isdir(domain_path):
                continue
            for name in sorted(os.listdir(domain_path)):
                if not name.endswith(".json"):
                    continue
                path = os.path.join(domain_path, name)
                data = load(path)
                if isinstance(data, dict):
                    counts["tracers"] += 1
                    if data.get("schemaVersion") != SCHEMA_VERSION:
                        err(path, "schemaVersion", f"expected {SCHEMA_VERSION}")
                    check_tracer_file(path, data)

    if os.path.isdir(formulas_dir):
        for name in sorted(os.listdir(formulas_dir)):
            if not name.endswith(".json"):
                continue
            path = os.path.join(formulas_dir, name)
            data = load(path)
            if isinstance(data, dict):
                check_formula_file(path, data)

    # Referential integrity: topicId -> topic id
    topic_ids = set()
    for name in domain_files:
        if not name.endswith(".json"):
            continue
        data = load(os.path.join(domains_dir, name))
        if isinstance(data, dict):
            for topic in data.get("topics") or []:
                if isinstance(topic, dict) and isinstance(topic.get("id"), str):
                    topic_ids.add(topic["id"])
    for name in item_files:
        if not name.endswith(".json"):
            continue
        path = os.path.join(items_dir, name)
        data = load(path)
        if isinstance(data, dict):
            for item in data.get("items") or []:
                tid = item.get("topicId")
                if tid and tid not in topic_ids:
                    err(path, f"items[{item.get('id')}].topicId", f"`{tid}` has no matching topic")

    # Mock assembly
    if os.path.isdir(mocks_dir):
        for name in sorted(os.listdir(mocks_dir)):
            if not name.endswith(".json"):
                continue
            path = os.path.join(mocks_dir, name)
            data = load(path)
            if not isinstance(data, dict):
                continue
            ids = data.get("itemIds") or []
            counts["mocks"] += 1
            if len(set(ids)) != len(ids):
                err(path, "itemIds", "duplicate item ids inside the mock")
            missing = [i for i in ids if i not in seen_ids]
            if missing:
                err(path, "itemIds", f"{len(missing)} ids do not exist, e.g. `{missing[0]}`")
            paper = data.get("paper")
            expected = 60 if paper == "A" else 20
            if len(ids) != expected:
                err(path, "itemIds", f"{len(ids)} items, expected {expected} for paper {paper}")

    # Manifest counts
    declared = {d.get("id"): d for d in manifest.get("domains") or [] if isinstance(d, dict)}
    actual_topics: Counter = Counter()
    actual_cards: Counter = Counter()
    actual_items: Counter = Counter()
    actual_tracers: Counter = Counter()
    for name in domain_files:
        if not name.endswith(".json"):
            continue
        data = load(os.path.join(domains_dir, name))
        if not isinstance(data, dict):
            continue
        did = data.get("domainId")
        topics = data.get("topics") or []
        actual_topics[did] += len(topics)
        actual_cards[did] += sum(len(t.get("cards") or []) for t in topics if isinstance(t, dict))
    for name in item_files:
        if not name.endswith(".json"):
            continue
        data = load(os.path.join(items_dir, name))
        if isinstance(data, dict):
            actual_items[data.get("domainId")] += len(data.get("items") or [])
    if os.path.isdir(tracers_dir):
        for domain in sorted(os.listdir(tracers_dir)):
            domain_path = os.path.join(tracers_dir, domain)
            if os.path.isdir(domain_path):
                actual_tracers[domain] += sum(1 for n in os.listdir(domain_path) if n.endswith(".json"))

    for did, entry in declared.items():
        pairs = [
            ("topicCount", actual_topics[did]),
            ("cardCount", actual_cards[did]),
            ("itemCount", actual_items[did]),
            ("tracerCount", actual_tracers[did]),
        ]
        for field, actual in pairs:
            if entry.get(field) != actual:
                err(manifest_path, f"domains[{did}].{field}", f"declared {entry.get(field)}, actual {actual}")

    for did, (_, topics, cards, items, tracers) in QUOTAS.items():
        if actual_topics[did] and actual_topics[did] != topics:
            err(f"domains/{did}.json", "topics", f"{actual_topics[did]} topics, quota is {topics}")
        if actual_cards[did] and actual_cards[did] != cards:
            err(f"domains/{did}.json", "cards", f"{actual_cards[did]} cards, quota is {cards}")
        if actual_items[did] and actual_items[did] != items:
            err(f"items/{did}.json", "items", f"{actual_items[did]} items, quota is {items}")
        if actual_tracers[did] and actual_tracers[did] != tracers:
            err(f"tracers/{did}", "-", f"{actual_tracers[did]} tracers, quota is {tracers}")

    for message in warnings:
        print(f"WARN  {message}")
    for message in errors:
        print(f"ERROR {message}")

    print()
    print(
        f"checked: {len(domain_files)} domain files, {counts['cards']} cards, "
        f"{counts['items']} items, {counts['tracers']} tracers, {counts['mocks']} mocks"
    )
    if errors:
        print(f"FAILED with {len(errors)} error(s) and {len(warnings)} warning(s)")
        return 1
    print(f"OK — 0 errors, {len(warnings)} warning(s)")
    return 0


if __name__ == "__main__":
    sys.exit(main())
