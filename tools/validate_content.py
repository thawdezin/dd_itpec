#!/usr/bin/env python3
"""Content contract validator for DDITPEC.

Implements `docs/CONTENT_SCHEMA.md` §11. Run it before every content handoff:

    python3 tools/validate_content.py                 # working mode (default)
    python3 tools/validate_content.py --domain db     # one shard only
    python3 tools/validate_content.py --stage w1      # cards milestone gate
    python3 tools/validate_content.py --stage w2      # items/formulas/tracers gate
    python3 tools/validate_content.py --stage final   # release gate
    python3 tools/validate_content.py --self-test     # prove every rule can fire

Exit codes: 0 clean, 1 content violations, 2 usage or contract-file problem.

Design notes
------------
* The domain quota table is **parsed from `docs/CONTENT_SCHEMA.md` §2** instead of
  being copied into this script. A duplicated quota table drifts; the doc is the
  single source of truth. If the table cannot be parsed the validator refuses to
  run (exit 2) rather than silently skipping quotas.
* Stages exist because the contract is delivered in milestones. In `auto` a
  missing artifact is INFO, so one shard can be handed off before A0 edits
  `manifest.json`; in `w2`/`final` the same absence is an error.
* Nothing here echoes a content body. Output is limited to field paths, rule
  ids, counts, and a short excerpt for the one field a human must look at.
"""

from __future__ import annotations

import argparse
import json
import re
import shutil
import sys
import tempfile
import unicodedata
from dataclasses import dataclass
from pathlib import Path
from typing import Any, Iterable

REPO_ROOT = Path(__file__).resolve().parent.parent
CONTENT_ROOT = REPO_ROOT / "shared" / "composeResources" / "files" / "content"
SCHEMA_DOC = REPO_ROOT / "docs" / "CONTENT_SCHEMA.md"

ERROR, WARN, INFO = "ERROR", "WARN", "INFO"

# ---------------------------------------------------------------------------
# Rules. One id per check so a failure is greppable and a self-test can assert
# that the exact rule fired.
# ---------------------------------------------------------------------------
RULES: dict[str, str] = {
    "schema": "JSON shape: valid JSON, expected keys, no unknown-only object",
    "version": "schemaVersion == 1 and contractVersion == 2",
    "id-format": "IDs are lowercase, dot-separated, [a-z0-9.] and start with the domain",
    "id-unique": "IDs are globally unique",
    "order": "order/line/step are 1..n contiguous",
    "quota": "topic/card/item/tracer counts equal the quota table in §2",
    "topic-ref": "every item and tracer topicId resolves in the same domain",
    "answer": "answerId names exactly one existing choice",
    "choices": "4 choices on paper A, 4-5 on paper B, similar in shape",
    "my-missing": "every learner-visible text has a non-blank `my`",
    "en-blank": "`en` is absent or empty in v1",
    "language": "Myanmar script is >= 40% of letters in every `my` field",
    "budget": "character budgets from §5",
    "cards-total": "a full card reads 440-680 characters",
    "banned": "no HTML, URL, emoji, TBD/TODO/lorem, double space, trailing space",
    "manifest": "manifest declares the domain registry and real counts",
    "tracer-structure": "tracer line/step/var/changed consistency",
    "tracer-output": "finalOutput agrees with the last step",
    "tracer-answer": "tracer question.answerId agrees with finalOutput",
    "mock": "mock itemIds exist, count matches, no duplicates, paper mix correct",
}

# §5 budgets. Value is (min, max); max None means "no floor".
BUDGET = {
    "rule": (None, 100),
    "body": (180, 320),
    "trap": (None, 120),
    "example": (None, 140),
    "explain": (120, 280),
    "stem": (None, 220),
    "choice": (None, 50),
    "note": (None, 80),        # tracer step note
    "examNote": (None, 120),
    "blurb": (None, 80),
    "formula.expr": (None, 80),
    "formula.note": (None, 120),
    "title": (1, 60),
}
CARD_TOTAL = (440, 680)
CARD_TOTAL_MIN_READY = 300   # below this the card cannot teach the rule; always a warning

MYANMAR_RANGES = ((0x1000, 0x109F), (0xAA60, 0xAA7F), (0xA9E0, 0xA9FF))
EMOJI_RANGES = (
    (0x1F000, 0x1FAFF), (0x2600, 0x27BF), (0x2B00, 0x2BFF),
    (0xFE0F, 0xFE0F), (0x2190, 0x21FF), (0x2700, 0x27BF),
)
BANNED_SUBSTRINGS = ("TBD", "TODO", "FIXME", "lorem ipsum", "&#", "&amp;", "&lt;", "&gt;")
HTML_TAG = re.compile(r"<\s*/?\s*[A-Za-z][A-Za-z0-9]*(\s[^<>]*)?/?\s*>")
URL = re.compile(r"(https?://|www\.|\b[a-z0-9-]+\.(com|net|org|io|mm|dev|app)\b)", re.I)
VERSION_OK = 1
CONTRACT_OK = 2
PAPERS = {"A", "B"}
ERROR_TAGS = {"K", "T", "C", "R", "M"}


@dataclass
class Issue:
    level: str
    rule: str
    where: str
    detail: str

    def render(self) -> str:
        return f"{self.level:5} [{self.rule}] {self.where}: {self.detail}"


class Report:
    def __init__(self) -> None:
        self.issues: list[Issue] = []

    def add(self, level: str, rule: str, where: str, detail: str) -> None:
        self.issues.append(Issue(level, rule, where, detail))

    def error(self, rule: str, where: str, detail: str) -> None:
        self.add(ERROR, rule, where, detail)

    def warn(self, rule: str, where: str, detail: str) -> None:
        self.add(WARN, rule, where, detail)

    def info(self, rule: str, where: str, detail: str) -> None:
        self.add(INFO, rule, where, detail)

    @property
    def errors(self) -> list[Issue]:
        return [i for i in self.issues if i.level == ERROR]

    @property
    def warnings(self) -> list[Issue]:
        return [i for i in self.issues if i.level == WARN]

    @property
    def infos(self) -> list[Issue]:
        return [i for i in self.issues if i.level == INFO]

    def count(self, rule: str) -> int:
        return sum(1 for i in self.issues if i.rule == rule and i.level == ERROR)

    def render(self, show_info: bool = False) -> str:
        order = {ERROR: 0, WARN: 1, INFO: 2}
        shown = [i for i in self.issues if show_info or i.level != INFO]
        shown.sort(key=lambda i: (order[i.level], i.where, i.rule))
        return "\n".join(i.render() for i in shown)

    def render_capped(self, limit: int = 6) -> str:
        """Rendered issues, capped. A self-test case should not flood the log."""
        order = {ERROR: 0, WARN: 1, INFO: 2}
        shown = sorted(self.issues, key=lambda i: (order[i.level], i.where, i.rule))
        lines = [i.render() for i in shown[:limit]]
        if len(shown) > limit:
            lines.append(f"… and {len(shown) - limit} more")
        return "\n    ".join(lines)


@dataclass
class Quota:
    order: int
    domain_id: str
    paper: str
    topics: int
    cards: int
    items: int
    tracers: int
    stars: int


# ---------------------------------------------------------------------------
# Quota table, parsed from the contract document.
# ---------------------------------------------------------------------------
QUOTA_ROW = re.compile(r"^\|\s*(\d+)\s*\|\s*`([a-z0-9]+)`\s*\|")


def load_quotas(path: Path = SCHEMA_DOC) -> dict[str, Quota]:
    """Parse §2 of CONTENT_SCHEMA.md. A parse failure is fatal (exit 2)."""
    if not path.is_file():
        fail(f"contract document not found: {path}", code=2)
    quotas: dict[str, Quota] = {}
    for raw in path.read_text(encoding="utf-8").splitlines():
        line = raw.rstrip()
        m = QUOTA_ROW.match(line)
        if not m:
            continue
        cells = [c.strip().strip("*` ") for c in line.strip().strip("|").split("|")]
        # 0 index, 1 domainId, 2 paper, 3 topics, 4 cards, 5 items, 6 tracers, 7 stars
        try:
            quotas[m.group(2)] = Quota(
                order=int(cells[0]),
                domain_id=m.group(2),
                paper=cells[2],
                topics=int(cells[3]),
                cards=int(cells[4]),
                items=int(cells[5]),
                tracers=int(cells[6]),
                stars=len(cells[7]),
            )
        except (IndexError, ValueError) as exc:
            fail(f"quota table row is malformed ({m.group(2)}): {exc}", code=2)
    if len(quotas) != 10:
        fail(f"expected 10 domains in CONTENT_SCHEMA.md §2, parsed {len(quotas)}", code=2)
    for q in quotas.values():
        if q.paper not in PAPERS:
            fail(f"quota row for {q.domain_id} has paper {q.paper!r}", code=2)
    return quotas


def fail(message: str, code: int) -> None:
    print(f"validate_content: {message}", file=sys.stderr)
    raise SystemExit(code)


# ---------------------------------------------------------------------------
# Text checks
# ---------------------------------------------------------------------------
def is_myanmar(ch: str) -> bool:
    cp = ord(ch)
    return any(lo <= cp <= hi for lo, hi in MYANMAR_RANGES)


def is_emoji(ch: str) -> bool:
    cp = ord(ch)
    return any(lo <= cp <= hi for lo, hi in EMOJI_RANGES)


def letters(text: str) -> list[str]:
    """Letters only. Digits, punctuation and Myanmar combining marks excluded."""
    out = []
    for ch in text:
        cat = unicodedata.category(ch)
        if cat.startswith("M"):
            # Combining marks are part of the syllable, not an independent letter.
            continue
        if cat.startswith("L"):
            out.append(ch)
    return out


def myanmar_ratio(text: str) -> float:
    ls = letters(text)
    if not ls:
        return 1.0  # numbers/formulas only: nothing to gate
    return sum(1 for ch in ls if is_myanmar(ch)) / len(ls)


ENGLISH_STOPWORDS = {
    "the", "is", "are", "was", "were", "which", "what", "when", "that", "this",
    "these", "those", "and", "or", "not", "from", "with", "for", "because",
    "should", "would", "could", "does", "did", "has", "have", "been", "will",
    "there", "their", "than", "then", "into", "about", "after", "before",
}


def looks_like_english_sentence(text: str) -> bool:
    """True when a short field is English prose rather than a term or a number.

    Choice text, formula notes and similar short fields legitimately carry
    English exam terms (`1NF`, `RAID 5`, `O(n log n)`) and pure numbers. A field
    is treated as prose only when it has no Myanmar text at all and contains at
    least two English function words, which a bare term never does.
    """
    if any(is_myanmar(ch) for ch in text):
        return False
    words = re.findall(r"[A-Za-z]+", text.lower())
    if len(words) < 3:
        return False
    return sum(1 for w in words if w in ENGLISH_STOPWORDS) >= 2


def excerpt(text: str, limit: int = 48) -> str:
    flat = " ".join(text.split())
    return flat if len(flat) <= limit else flat[:limit] + "…"


class TextChecker:
    """Validates one localized text object `{ "my": "..." }` at a time."""

    def __init__(self, report: Report) -> None:
        self.report = report

    def text_field(
        self,
        value: Any,
        where: str,
        budget_key: str,
        required: bool = True,
        language: bool = True,
    ) -> str | None:
        """Check one text object. Returns the `my` string when usable."""
        if value is None:
            if required:
                self.report.error("my-missing", where, "field is required but absent")
            return None
        if not isinstance(value, dict):
            self.report.error("schema", where, f"expected a text object, found {type(value).__name__}")
            return None
        unknown = set(value) - {"my", "en"}
        if unknown:
            self.report.error("schema", where, f"unknown key(s) in text object: {sorted(unknown)}")
        my = value.get("my")
        if not isinstance(my, str) or not my.strip():
            self.report.error("my-missing", where, "`my` is absent, empty, or not a string")
            return None
        self._content(my, where, budget_key, language)
        if "en" in value:
            en = value["en"]
            if not isinstance(en, str):
                self.report.error("en-blank", where, "`en` must be a string when present")
            elif en.strip():
                self.report.error(
                    "en-blank",
                    where,
                    "`en` must be empty in v1 — content is Burmese-only (D-07); "
                    "an English edition is additive later",
                )
        return my

    def plain_field(
        self,
        value: Any,
        where: str,
        budget_key: str,
        required: bool = True,
        language: bool = False,
    ) -> str | None:
        """Check a bare string (tracer code text, formula expr, ids in titles)."""
        if value is None:
            if required:
                self.report.error("my-missing", where, "field is required but absent")
            return None
        if not isinstance(value, str) or not value.strip():
            self.report.error("schema", where, f"expected a non-blank string, found {value!r}")
            return None
        self._content(value, where, budget_key, language)
        return value

    def _content(self, text: str, where: str, budget_key: str, language: bool) -> None:
        lo, hi = BUDGET[budget_key]
        n = len(text)
        if hi is not None and n > hi:
            self.report.error("budget", where, f"{n} chars, budget ≤ {hi} ({budget_key})")
        if lo is not None and n < lo:
            self.report.error("budget", where, f"{n} chars, budget ≥ {lo} ({budget_key})")
        self._banned(text, where)
        if language:
            ratio = myanmar_ratio(text)
            if ratio < 0.40:
                self.report.error(
                    "language",
                    where,
                    f"Myanmar script is {ratio:.0%} of letters, gate is ≥ 40% — "
                    f"looks like an English explanation: {excerpt(text)!r}",
                )
            elif ratio < 0.60:
                self.report.warn(
                    "language",
                    where,
                    f"Myanmar script is {ratio:.0%} of letters; check that this is exam terms, "
                    "not English prose",
                )
        elif budget_key == "title" and not any(is_myanmar(ch) for ch in text):
            # Titles are labels, not prose, so the 40% ratio is wrong for them: §3.2 requires the
            # exam's English term in the title ("ဒေတာဘေ့စ် (Database)") and a short glossed title
            # can never clear 40%. A title must still *be* Burmese, not an English-only label.
            self.report.error(
                "language",
                where,
                f"title has no Myanmar script: {excerpt(text)!r}",
            )

    def _banned(self, text: str, where: str) -> None:
        if HTML_TAG.search(text):
            self.report.error("banned", where, "HTML tag present")
        if URL.search(text):
            self.report.error("banned", where, "URL or domain present")
        if any(is_emoji(ch) for ch in text):
            self.report.error("banned", where, "emoji or pictograph present")
        for token in BANNED_SUBSTRINGS:
            if token.lower() in text.lower():
                self.report.error("banned", where, f"placeholder token present: {token}")
        if "  " in text:
            self.report.error("banned", where, "double space present")
        if text != text.strip():
            self.report.error("banned", where, "leading or trailing whitespace")
        if "\t" in text:
            self.report.error("banned", where, "tab character present")


ID_RE = re.compile(r"^[a-z0-9]+(\.[a-z0-9]+)*$")


def check_id(value: Any, where: str, report: Report, prefix: str | None = None) -> str | None:
    if not isinstance(value, str) or not value.strip():
        report.error("schema", where, f"`id` must be a non-blank string, found {value!r}")
        return None
    if not ID_RE.match(value):
        report.error(
            "id-format",
            where,
            f"`{value}` must be lowercase dot-separated [a-z0-9.]",
        )
        return value
    if prefix and not value.startswith(prefix + "."):
        report.error("id-format", where, f"`{value}` must start with `{prefix}.`")
    return value


def check_orders(items: Iterable[dict], where: str, report: Report, key: str = "order") -> None:
    got = [it.get(key) for it in items]
    expected = list(range(1, len(got) + 1))
    if got != expected:
        report.error(
            "order",
            where,
            f"`{key}` must be contiguous 1..{len(got)}, found {got}",
        )


def require_keys(obj: Any, required: set[str], where: str, report: Report) -> bool:
    if not isinstance(obj, dict):
        report.error("schema", where, f"expected an object, found {type(obj).__name__}")
        return False
    missing = sorted(required - set(obj))
    if missing:
        report.error("schema", where, f"missing key(s): {missing}")
        return False
    return True


# ---------------------------------------------------------------------------
# File loading
# ---------------------------------------------------------------------------
def load_json(path: Path, report: Report, where: str | None = None) -> Any | None:
    label = where or rel(path)
    try:
        raw = path.read_bytes()
    except FileNotFoundError:
        return None
    if raw.startswith(b"\xef\xbb\xbf"):
        report.error("schema", label, "file starts with a UTF-8 BOM")
        raw = raw[3:]
    if b"\r\n" in raw:
        report.error("schema", label, "file uses CRLF; content files are LF")
    try:
        text = raw.decode("utf-8")
    except UnicodeDecodeError as exc:
        report.error("schema", label, f"file is not valid UTF-8: {exc.reason}")
        return None
    try:
        return json.loads(text)
    except json.JSONDecodeError as exc:
        report.error("schema", label, f"invalid JSON at line {exc.lineno} col {exc.colno}: {exc.msg}")
        return None


def rel(path: Path) -> str:
    try:
        return str(path.relative_to(REPO_ROOT))
    except ValueError:
        return str(path)


def check_versions(doc: Any, where: str, report: Report, needs_contract: bool = False) -> bool:
    if not isinstance(doc, dict):
        report.error("schema", where, "top level must be a JSON object")
        return False
    ok = True
    if doc.get("schemaVersion") != VERSION_OK:
        report.error("version", where, f"schemaVersion must be {VERSION_OK}, found {doc.get('schemaVersion')!r}")
        ok = False
    if needs_contract and doc.get("contractVersion") != CONTRACT_OK:
        report.error(
            "version",
            where,
            f"contractVersion must be {CONTRACT_OK}, found {doc.get('contractVersion')!r}",
        )
        ok = False
    return ok


# ---------------------------------------------------------------------------
# domains/<domainId>.json
# ---------------------------------------------------------------------------
TOPIC_KEYS = {"id", "order", "title", "stars", "estMinutes", "cards"}
CARD_KEYS = {"id", "order", "title", "rule", "body", "trap", "example"}


def validate_domain(path: Path, domain_id: str, quota: Quota, report: Report) -> dict | None:
    where = rel(path)
    doc = load_json(path, report, where)
    if doc is None:
        return None
    if not check_versions(doc, where, report):
        return doc
    if not require_keys(doc, {"domainId", "paper", "topics"}, where, report):
        return doc
    if doc.get("domainId") != domain_id:
        report.error("id-format", where, f"domainId is {doc.get('domainId')!r}, filename says {domain_id!r}")
    if doc.get("paper") != quota.paper:
        report.error("schema", where, f"paper is {doc.get('paper')!r}, quota table says {quota.paper!r}")

    topics = doc.get("topics")
    if not isinstance(topics, list) or not topics:
        report.error("quota", where, "`topics` must be a non-empty array")
        return doc

    checker = TextChecker(report)
    seen: set[str] = set()
    card_total = 0
    for t_idx, topic in enumerate(topics, start=1):
        t_where = f"{where}#topics[{t_idx}]"
        if not require_keys(topic, TOPIC_KEYS, t_where, report):
            continue
        topic_id = check_id(topic.get("id"), t_where, report, prefix=domain_id)
        if topic_id:
            if topic_id in seen:
                report.error("id-unique", t_where, f"duplicate id {topic_id}")
            seen.add(topic_id)
        checker.text_field(topic.get("title"), f"{t_where}.title", "title", language=False)
        stars = topic.get("stars")
        if not isinstance(stars, int) or not 1 <= stars <= 5:
            report.error("schema", f"{t_where}.stars", f"must be an int 1-5, found {stars!r}")
        em = topic.get("estMinutes")
        if not isinstance(em, int) or not 3 <= em <= 15:
            report.error("schema", f"{t_where}.estMinutes", f"must be int 3-15, found {em!r}")
        if "examNote" in topic:
            checker.text_field(topic["examNote"], f"{t_where}.examNote", "examNote", required=False)
        if "tags" in topic:
            check_tags(topic["tags"], f"{t_where}.tags", report)

        cards = topic.get("cards")
        if not isinstance(cards, list) or not cards:
            report.error("quota", f"{t_where}.cards", "a topic needs at least one card")
            continue
        check_orders_cards(cards, f"{t_where}.cards", report)
        for c_idx, card in enumerate(cards, start=1):
            c_where = f"{t_where}.cards[{c_idx}]"
            validate_card(card, c_where, domain_id, checker, seen, report)
            card_total += 1

    if len(topics) != quota.topics:
        report.error("quota", where, f"{len(topics)} topics, quota is {quota.topics}")
    if card_total != quota.cards:
        report.error("quota", where, f"{card_total} cards, quota is {quota.cards}")
    return doc


def check_orders_cards(cards: list, where: str, report: Report) -> None:
    orders = [c.get("order") if isinstance(c, dict) else None for c in cards]
    expected = list(range(1, len(cards) + 1))
    if orders != expected:
        report.error("order", where, f"card order must be 1..{len(cards)}, found {orders}")


def validate_card(card: Any, where: str, domain_id: str, checker: TextChecker,
                  seen: set[str], report: Report) -> None:
    if not require_keys(card, CARD_KEYS, where, report):
        return
    card_id = check_id(card.get("id"), where, report, prefix=domain_id)
    if card_id:
        if card_id in seen:
            report.error("id-unique", where, f"duplicate id {card_id}")
        seen.add(card_id)
        parts = card_id.split(".")
        if len(parts) < 3 or not re.match(r"^c[1-9][0-9]?$", parts[-1]):
            report.warn("id-format", where, f"card id `{card_id}` should end with `.c<n>`")

    texts = {}
    for key in ("title", "rule", "body", "trap", "example"):
        texts[key] = checker.text_field(card.get(key), f"{where}.{key}", key)
    if "tags" in card:
        check_tags(card["tags"], f"{where}.tags", report)

    # A card that is too short cannot teach the rule to a Burmese-only reader.
    if all(texts.get(k) for k in ("title", "rule", "body", "trap", "example")):
        total = sum(len(texts[k]) for k in ("title", "rule", "body", "trap", "example"))
        lo, hi = CARD_TOTAL
        if total > hi:
            report.error("cards-total", where, f"full card is {total} chars, budget is {lo}-{hi}; split the card")
        elif total < lo:
            # The 440-680 band is a reading target (CONTENT_SCHEMA §5), so being under it is a
            # warning, not a blocker — but it must never be silent. Anything between
            # CARD_TOTAL_MIN_READY and `lo` used to pass with no message at all, which hid cards
            # that were a few characters short of the band.
            if total < CARD_TOTAL_MIN_READY:
                report.warn(
                    "cards-total",
                    where,
                    f"full card is {total} chars, expected {lo}-{hi}; it may be too thin to teach the rule",
                )
            else:
                report.warn(
                    "cards-total",
                    where,
                    f"full card is {total} chars, under the {lo}-{hi} reading band; add one concrete detail",
                )


def check_tags(tags: Any, where: str, report: Report) -> None:
    if not isinstance(tags, list):
        report.error("schema", where, "`tags` must be an array of slugs")
        return
    for tag in tags:
        if not isinstance(tag, str) or not re.match(r"^[a-z0-9]+(-[a-z0-9]+)*$", tag):
            report.error("id-format", where, f"`{tag!r}` is not a kebab-case slug")


# ---------------------------------------------------------------------------
# items/<domainId>.json
# ---------------------------------------------------------------------------
ITEM_KEYS = {"id", "topicId", "paper", "difficulty", "targetSeconds",
             "stem", "choices", "answerId", "explain", "trapTag", "errorTag"}


def validate_items(path: Path, domain_id: str, quota: Quota, topic_ids: set[str],
                   report: Report) -> dict | None:
    where = rel(path)
    doc = load_json(path, report, where)
    if doc is None:
        return None
    if not check_versions(doc, where, report):
        return doc
    if not require_keys(doc, {"domainId", "items"}, where, report):
        return doc
    if doc.get("domainId") != domain_id:
        report.error("id-format", where, f"domainId is {doc.get('domainId')!r}, filename says {domain_id!r}")
    items = doc.get("items")
    if not isinstance(items, list) or not items:
        report.error("quota", where, "`items` must be a non-empty array")
        return doc

    checker = TextChecker(report)
    seen: set[str] = set()
    for idx, item in enumerate(items, start=1):
        validate_item(item, f"{where}#items[{idx}]", domain_id, quota.paper,
                      topic_ids, checker, seen, report)

    if len(items) != quota.items:
        report.error("quota", where, f"{len(items)} items, quota is {quota.items}")
    return doc


def validate_item(item: Any, where: str, domain_id: str, paper: str, topic_ids: set[str],
                  checker: TextChecker, seen: set[str], report: Report) -> None:
    if not require_keys(item, ITEM_KEYS, where, report):
        return
    item_id = check_id(item.get("id"), where, report, prefix=domain_id)
    if item_id:
        if item_id in seen:
            report.error("id-unique", where, f"duplicate id {item_id}")
        seen.add(item_id)

    topic_id = item.get("topicId")
    if not isinstance(topic_id, str) or topic_id not in topic_ids:
        report.error("topic-ref", where, f"topicId {topic_id!r} is not in this domain's topics")

    if item.get("paper") != paper:
        report.error("schema", where, f"paper is {item.get('paper')!r}, domain paper is {paper!r}")
    diff = item.get("difficulty")
    if not isinstance(diff, int) or not 1 <= diff <= 5:
        report.error("schema", f"{where}.difficulty", f"must be int 1-5, found {diff!r}")
    ts = item.get("targetSeconds")
    # CONTENT_SCHEMA.md §7 states the range as 45-90 *and* says "Subject B default
    # 120". Both cannot hold. Implemented reading: A 45-90, B 45-180. Flagged to
    # A0 as a contract contradiction (M-W0-T-ASK-01) rather than guessed silently.
    ts_max = 90 if paper == "A" else 180
    if not isinstance(ts, int) or not 45 <= ts <= ts_max:
        report.error("schema", f"{where}.targetSeconds",
                     f"must be an int 45-{ts_max} on paper {paper}, found {ts!r}")
    tag = item.get("errorTag")
    if tag not in ERROR_TAGS:
        report.error("schema", f"{where}.errorTag", f"must be one of {sorted(ERROR_TAGS)}, found {tag!r}")
    trap = item.get("trapTag")
    if not isinstance(trap, str) or not re.match(r"^[a-z0-9]+(-[a-z0-9]+)*$", trap):
        report.error("id-format", f"{where}.trapTag", f"`{trap!r}` is not a kebab-case slug")

    checker.text_field(item.get("stem"), f"{where}.stem", "stem")
    checker.text_field(item.get("explain"), f"{where}.explain", "explain")
    validate_choices(item.get("choices"), item.get("answerId"), paper, f"{where}.choices",
                     f"{where}.answerId", checker, report)


def validate_choices(choices: Any, answer_id: Any, paper: str, where: str,
                     answer_where: str, checker: TextChecker, report: Report) -> None:
    if not isinstance(choices, list):
        report.error("choices", where, "`choices` must be an array")
        return
    ids = []
    texts = []
    for idx, choice in enumerate(choices, start=1):
        c_where = f"{where}[{idx}]"
        if not require_keys(choice, {"id", "text"}, c_where, report):
            continue
        cid = choice.get("id")
        if not isinstance(cid, str) or not re.match(r"^[A-E]$", cid):
            report.error("choices", c_where, f"choice id must be A-E, found {cid!r}")
        else:
            ids.append(cid)
        # Choice text is exam terminology by design (`1NF`, `O(n log n)`, `RAID 5`),
        # so the Myanmar-ratio language gate does NOT apply here — see
        # CONTENT_SCHEMA.md §3.3 and the §7 example. What must not appear is an
        # English sentence masquerading as an option.
        t = checker.text_field(choice.get("text"), f"{c_where}.text", "choice", language=False)
        if t:
            texts.append(t)
            if looks_like_english_sentence(t):
                report.error(
                    "language",
                    f"{c_where}.text",
                    f"a choice must be an exam term or Burmese, not an English sentence: "
                    f"{excerpt(t)!r}",
                )

    wanted = 4 if paper == "A" else None
    if wanted is not None and len(choices) != wanted:
        report.error("choices", where, f"paper {paper} needs exactly {wanted} choices, found {len(choices)}")
    elif paper == "B" and not 4 <= len(choices) <= 5:
        report.error("choices", where, f"paper B needs 4-5 choices, found {len(choices)}")
    if len(set(ids)) != len(ids):
        report.error("choices", where, f"choice ids are not unique: {ids}")
    if ids and ids != sorted(ids):
        report.warn("choices", where, f"choice ids should be in order, found {ids}")
    if answer_id not in ids:
        report.error("answer", answer_where, f"{answer_id!r} is not one of {ids}")
    if len(texts) >= 2:
        lens = [len(t) for t in texts]
        if max(lens) - min(lens) == 0 and len(set(texts)) == 1:
            report.error("choices", where, "all choices are identical")
        elif min(lens) and max(lens) / max(min(lens), 1) >= 4:
            report.warn("choices", where, "choice lengths differ enough to guess from shape")


# ---------------------------------------------------------------------------
# tracers/<domainId>/<id>.json
# ---------------------------------------------------------------------------
TRACER_KEYS = {"id", "domainId", "topicId", "paper", "difficulty", "targetSeconds",
               "title", "code", "inputs", "steps", "finalOutput", "question"}


def validate_tracer(path: Path, domain_id: str, topic_ids: set[str], report: Report) -> dict | None:
    where = rel(path)
    doc = load_json(path, report, where)
    if doc is None:
        return None
    if not check_versions(doc, where, report):
        return doc
    if not require_keys(doc, TRACER_KEYS, where, report):
        return doc
    if doc.get("domainId") != domain_id:
        report.error("id-format", where, f"domainId is {doc.get('domainId')!r}, folder says {domain_id!r}")
    check_id(doc.get("id"), where, report, prefix=domain_id)
    topic_id = doc.get("topicId")
    if not isinstance(topic_id, str) or topic_id not in topic_ids:
        report.error("topic-ref", where, f"topicId {topic_id!r} is not in this domain's topics")
    if doc.get("paper") != "B":
        report.error("schema", where, f"tracers are paper B, found paper {doc.get('paper')!r}")
    diff = doc.get("difficulty")
    if not isinstance(diff, int) or not 1 <= diff <= 5:
        report.error("schema", f"{where}.difficulty", f"must be int 1-5, found {diff!r}")
    ts = doc.get("targetSeconds")
    if not isinstance(ts, int) or not 45 <= ts <= 180:
        report.error("schema", f"{where}.targetSeconds", f"must be an int 45-180, found {ts!r}")

    checker = TextChecker(report)
    checker.text_field(doc.get("title"), f"{where}.title", "title", language=False)

    code = doc.get("code")
    if not isinstance(code, list) or not 3 <= len(code) <= 20:
        report.error("schema", f"{where}.code", f"`code` must have 3-20 lines, found "
                     f"{len(code) if isinstance(code, list) else 'n/a'}")
        code = []
    line_nums = []
    for idx, line in enumerate(code, start=1):
        l_where = f"{where}.code[{idx}]"
        if not require_keys(line, {"line", "indent", "text"}, l_where, report):
            continue
        line_nums.append(line.get("line"))
        if line.get("indent") not in range(0, 5):
            report.error("schema", f"{l_where}.indent", f"indent must be 0-4, found {line.get('indent')!r}")
        checker.plain_field(line.get("text"), f"{l_where}.text", "choice", language=False)
    if line_nums != list(range(1, len(line_nums) + 1)):
        report.error("tracer-structure", f"{where}.code", f"line numbers must be 1..n, found {line_nums}")

    inputs = doc.get("inputs")
    if not isinstance(inputs, list) or len(inputs) > 4:
        report.error("schema", f"{where}.inputs", "`inputs` must be an array of 0-4 entries")
    else:
        for idx, inp in enumerate(inputs, start=1):
            i_where = f"{where}.inputs[{idx}]"
            if require_keys(inp, {"name", "value"}, i_where, report):
                checker.plain_field(inp.get("name"), f"{i_where}.name", "choice", language=False)
                checker.plain_field(str(inp.get("value")), f"{i_where}.value", "choice", language=False)

    steps = doc.get("steps")
    if not isinstance(steps, list) or not steps:
        report.error("tracer-structure", f"{where}.steps", "`steps` must be a non-empty array")
        return doc
    step_nums = [s.get("step") if isinstance(s, dict) else None for s in steps]
    if step_nums != list(range(1, len(steps) + 1)):
        report.error("tracer-structure", f"{where}.steps", f"step numbers must be 1..n, found {step_nums}")

    known: set[str] = {i.get("name") for i in inputs or [] if isinstance(i, dict)}
    array_names: set[str] = set()
    first = steps[0] if isinstance(steps[0], dict) else {}
    for s in steps:
        if not isinstance(s, dict):
            continue
        for v in s.get("vars") or []:
            if isinstance(v, dict) and isinstance(v.get("name"), str):
                known.add(v["name"])
        for a in s.get("arrays") or []:
            if isinstance(a, dict) and isinstance(a.get("name"), str):
                known.add(a["name"])
                array_names.add(a["name"])

    for idx, step in enumerate(steps, start=1):
        s_where = f"{where}.steps[{idx}]"
        if not require_keys(step, {"step", "line", "vars", "changed"}, s_where, report):
            continue
        if step.get("line") not in line_nums:
            report.error("tracer-structure", f"{s_where}.line", f"line {step.get('line')!r} is not in `code`")
        vars_ = step.get("vars")
        if not isinstance(vars_, list) or not vars_:
            report.error("tracer-structure", f"{s_where}.vars", "`vars` must be a non-empty snapshot")
        else:
            for v_idx, v in enumerate(vars_, start=1):
                if require_keys(v, {"name", "value"}, f"{s_where}.vars[{v_idx}]", report):
                    checker.plain_field(str(v.get("value")), f"{s_where}.vars[{v_idx}].value",
                                        "choice", language=False)
        changed = step.get("changed")
        if not isinstance(changed, list):
            report.error("tracer-structure", f"{s_where}.changed", "`changed` must be an array")
        else:
            for name in changed:
                if name not in known:
                    report.error("tracer-structure", f"{s_where}.changed",
                                 f"{name!r} is not a variable or array in this trace")
            if not changed and idx != 1:
                report.warn("tracer-structure", f"{s_where}.changed",
                            "empty `changed` after step 1 — nothing will highlight")
        arrays = step.get("arrays")
        if arrays is not None:
            if not isinstance(arrays, list):
                report.error("tracer-structure", f"{s_where}.arrays", "`arrays` must be an array")
            else:
                for a_idx, a in enumerate(arrays, start=1):
                    a_where = f"{s_where}.arrays[{a_idx}]"
                    if not require_keys(a, {"name", "cells"}, a_where, report):
                        continue
                    cells = a.get("cells")
                    if not isinstance(cells, list) or not cells:
                        report.error("tracer-structure", f"{a_where}.cells", "must be a non-empty array")
                    ci = a.get("changedIndex", -1)
                    if not isinstance(ci, int) or (isinstance(cells, list)
                                                   and ci != -1 and not 0 <= ci < len(cells)):
                        report.error("tracer-structure", f"{a_where}.changedIndex",
                                     f"must be -1 or a 0-based index into cells, found {ci!r}")
        if "note" in step and step["note"] is not None:
            checker.text_field(step["note"], f"{s_where}.note", "note", required=False)

    final = doc.get("finalOutput")
    if not isinstance(final, str) or not final.strip():
        report.error("tracer-output", f"{where}.finalOutput", "must be a non-empty display string")
        return doc

    # finalOutput must be reproducible from the published trace.
    last = steps[-1] if isinstance(steps[-1], dict) else {}
    render = step_value_for_output(last, final)
    if render is None:
        report.error(
            "tracer-output",
            f"{where}.finalOutput",
            f"`{final}` matches no variable state at the last step "
            f"({[v.get('name') for v in last.get('vars') or [] if isinstance(v, dict)]})",
        )

    question = doc.get("question")
    if not require_keys(question, {"stem", "choices", "answerId", "explain"},
                        f"{where}.question", report):
        return doc
    checker.text_field(question.get("stem"), f"{where}.question.stem", "stem")
    checker.text_field(question.get("explain"), f"{where}.question.explain", "explain")
    validate_choices(question.get("choices"), question.get("answerId"), "B",
                     f"{where}.question.choices", f"{where}.question.answerId", checker, report)
    if not answer_matches_output(question, final):
        report.error(
            "tracer-answer",
            f"{where}.question.answerId",
            f"the chosen choice does not carry `finalOutput` ({final}); "
            "the answer key and the trace disagree",
        )
    return doc


def normalise_display(value: str) -> str:
    return re.sub(r"\s+", "", value).replace("\u2013", "-").replace("\u2212", "-")


def step_value_for_output(last: dict, final: str) -> str | None:
    """Return the matching display value, or None if no state carries `final`."""
    target = normalise_display(final)
    for v in last.get("vars") or []:
        if isinstance(v, dict) and normalise_display(str(v.get("value", ""))) == target:
            return str(v.get("value"))
    for a in last.get("arrays") or []:
        if isinstance(a, dict) and normalise_display("[" + ",".join(str(c) for c in a.get("cells") or []) + "]") == target:
            return str(a.get("name"))
    return None


def answer_matches_output(question: Any, final: str) -> bool:
    if not isinstance(question, dict):
        return False
    answer_id = question.get("answerId")
    target = normalise_display(final)
    for choice in question.get("choices") or []:
        if isinstance(choice, dict) and choice.get("id") == answer_id:
            text = choice.get("text")
            if isinstance(text, dict):
                text = text.get("my")
            return isinstance(text, str) and normalise_display(text) == target
    return False


# ---------------------------------------------------------------------------
# formulas/<domainId>.json
# ---------------------------------------------------------------------------
def validate_formulas(path: Path, domain_id: str, report: Report) -> dict | None:
    where = rel(path)
    doc = load_json(path, report, where)
    if doc is None:
        return None
    if not check_versions(doc, where, report):
        return doc
    if not require_keys(doc, {"domainId", "groups"}, where, report):
        return doc
    if doc.get("domainId") != domain_id:
        report.error("id-format", where, f"domainId is {doc.get('domainId')!r}, filename says {domain_id!r}")
    groups = doc.get("groups")
    if not isinstance(groups, list) or not groups:
        report.error("schema", where, "`groups` must be a non-empty array")
        return doc
    checker = TextChecker(report)
    seen: set[str] = set()
    check_orders(groups, where + "#groups", report)
    for g_idx, group in enumerate(groups, start=1):
        g_where = f"{where}#groups[{g_idx}]"
        if not require_keys(group, {"id", "order", "title", "entries"}, g_where, report):
            continue
        gid = check_id(group.get("id"), g_where, report, prefix=domain_id)
        if gid:
            if gid in seen:
                report.error("id-unique", g_where, f"duplicate id {gid}")
            seen.add(gid)
        checker.text_field(group.get("title"), f"{g_where}.title", "title", language=False)
        entries = group.get("entries")
        if not isinstance(entries, list) or not entries:
            report.error("schema", f"{g_where}.entries", "must be a non-empty array")
            continue
        for e_idx, entry in enumerate(entries, start=1):
            e_where = f"{g_where}.entries[{e_idx}]"
            if not require_keys(entry, {"id", "expr", "note"}, e_where, report):
                continue
            eid = check_id(entry.get("id"), e_where, report, prefix=domain_id)
            if eid:
                if eid in seen:
                    report.error("id-unique", e_where, f"duplicate id {eid}")
                seen.add(eid)
            expr = checker.plain_field(entry.get("expr"), f"{e_where}.expr", "formula.expr",
                                       language=False)
            if expr and any(ord(ch) > 0x7F for ch in expr):
                report.warn("schema", f"{e_where}.expr",
                            "formula.expr is plain text with ASCII operators only (§9)")
            checker.text_field(entry.get("note"), f"{e_where}.note", "formula.note")
            if "tags" in entry:
                check_tags(entry["tags"], f"{e_where}.tags", report)
    return doc


# ---------------------------------------------------------------------------
# mocks/<mockId>.json + manifest.json
# ---------------------------------------------------------------------------
def validate_mock(path: Path, quotas: dict[str, Quota], item_index: dict[str, str],
                  report: Report) -> dict | None:
    where = rel(path)
    doc = load_json(path, report, where)
    if doc is None:
        return None
    if not check_versions(doc, where, report):
        return doc
    if not require_keys(doc, {"id", "paper", "durationMinutes", "title", "itemIds"},
                        where, report):
        return doc
    paper = doc.get("paper")
    if paper not in PAPERS:
        report.error("schema", where, f"paper must be A or B, found {paper!r}")
    duration = 90 if paper == "A" else 100
    if doc.get("durationMinutes") != duration:
        report.error("schema", f"{where}.durationMinutes",
                     f"paper {paper} is {duration} minutes, found {doc.get('durationMinutes')!r}")
    TextChecker(report).text_field(doc.get("title"), f"{where}.title", "title", language=False)

    ids = doc.get("itemIds")
    if not isinstance(ids, list) or not ids:
        report.error("mock", f"{where}.itemIds", "`itemIds` must be a non-empty array")
        return doc
    expected = 60 if paper == "A" else 20
    if len(ids) != expected:
        report.error("mock", f"{where}.itemIds", f"paper {paper} needs {expected} items, found {len(ids)}")
    if len(set(ids)) != len(ids):
        dupes = sorted({i for i in ids if ids.count(i) > 1})
        report.error("mock", f"{where}.itemIds", f"duplicate itemIds: {dupes}")
    for iid in ids:
        if iid not in item_index:
            report.error("mock", f"{where}.itemIds", f"{iid!r} does not exist in any items file")

    dom_counts: dict[str, int] = {}
    for iid in set(ids):
        dom = item_index.get(iid)
        if dom:
            dom_counts[dom] = ids.count(iid)
    if paper == "A":
        blueprint = {k: v for k, v in doc.get("blueprint", {}).items()} if isinstance(doc.get("blueprint"), dict) else None
        if blueprint is None:
            report.warn("mock", f"{where}.blueprint", "paper A mock should declare its blueprint")
        else:
            for dom, need in blueprint.items():
                if dom_counts.get(dom, 0) != need:
                    report.error("mock", f"{where}.itemIds",
                                 f"blueprint says {need} `{dom}` items, found {dom_counts.get(dom, 0)}")
    else:
        pcode = sum(1 for iid in ids if item_index.get(iid) == "pcode")
        secb = len(ids) - pcode
        if (pcode, secb) != (16, 4):
            report.error("mock", f"{where}.itemIds",
                         f"paper B mix must be 16 pcode + 4 secb, found {pcode} + {secb}")
    return doc


def validate_manifest(path: Path, quotas: dict[str, Quota], actual: dict[str, dict[str, int]],
                      authoritative: bool, report: Report) -> dict | None:
    where = rel(path)
    doc = load_json(path, report, where)
    if doc is None:
        report.error("manifest", where, "manifest.json is missing")
        return None
    if not check_versions(doc, where, report, needs_contract=True):
        return doc
    if not require_keys(doc, {"contentVersion", "contentLanguage", "domains", "mocks"},
                        where, report):
        return doc
    if doc.get("contentLanguage") != "my":
        report.error("manifest", where, "contentLanguage must be `my` (D-07)")
    cv = doc.get("contentVersion")
    if not isinstance(cv, str) or not re.match(r"^\d{4}\.\d{1,2}\.\d{1,3}", cv):
        report.error("manifest", where, f"contentVersion must look like 2026.12.1, found {cv!r}")

    domains = doc.get("domains")
    if not isinstance(domains, list):
        report.error("manifest", where, "`domains` must be an array")
        return doc
    declared: set[str] = set()
    checker = TextChecker(report)
    for idx, dom in enumerate(domains, start=1):
        d_where = f"{where}#domains[{idx}]"
        if not require_keys(dom, {"id", "paper", "order", "title", "blurb", "stars",
                                  "topicCount", "cardCount", "itemCount", "tracerCount"},
                            d_where, report):
            continue
        did = dom.get("id")
        if did not in quotas:
            report.error("manifest", d_where, f"{did!r} is not a registered domainId (§2)")
            continue
        if did in declared:
            report.error("id-unique", d_where, f"domain {did} declared twice")
        declared.add(did)
        q = quotas[did]
        if dom.get("paper") != q.paper:
            report.error("manifest", d_where, f"paper is {dom.get('paper')!r}, registry says {q.paper!r}")
        if dom.get("order") != q.order:
            report.error("manifest", d_where, f"order is {dom.get('order')!r}, registry says {q.order}")
        if dom.get("stars") != q.stars:
            report.error("manifest", d_where, f"stars is {dom.get('stars')!r}, registry says {q.stars}")
        checker.text_field(dom.get("title"), f"{d_where}.title", "title", language=False)
        checker.text_field(dom.get("blurb"), f"{d_where}.blurb", "blurb")
        found = actual.get(did)
        for key, field_name in (("topicCount", "topics"), ("cardCount", "cards"),
                                ("itemCount", "items"), ("tracerCount", "tracers")):
            want = dom.get(key)
            if not isinstance(want, int) or want < 0:
                report.error("manifest", f"{d_where}.{key}", f"must be a non-negative int, found {want!r}")
                continue
            if found is None:
                if authoritative and want:
                    report.error("manifest", d_where,
                                 f"declares {want} {field_name} but the domain files are missing")
                continue
            have = found.get(field_name, 0)
            if want != have:
                report.error("manifest", f"{d_where}.{key}",
                             f"declares {want} {field_name}, files contain {have}")

    if authoritative:
        for did in sorted(set(actual) - declared):
            report.error("manifest", where, f"domain files exist for `{did}` but the manifest omits it")

    mocks = doc.get("mocks")
    if not isinstance(mocks, list):
        report.error("manifest", where, "`mocks` must be an array")
        return doc
    for idx, m in enumerate(mocks, start=1):
        m_where = f"{where}#mocks[{idx}]"
        if not require_keys(m, {"id", "paper", "durationMinutes", "itemCount"}, m_where, report):
            continue
        if m.get("paper") not in PAPERS:
            report.error("manifest", f"{m_where}.paper", f"must be A or B, found {m.get('paper')!r}")
        duration = 90 if m.get("paper") == "A" else 100
        if m.get("durationMinutes") != duration:
            report.error("manifest", f"{m_where}.durationMinutes",
                         f"paper {m.get('paper')} is {duration} minutes")
        count = 60 if m.get("paper") == "A" else 20
        if m.get("itemCount") != count:
            report.error("manifest", f"{m_where}.itemCount", f"paper {m.get('paper')} is {count} items")
    return doc


# ---------------------------------------------------------------------------
# Driver
# ---------------------------------------------------------------------------
STAGES = ("auto", "w1", "w2", "final")

STAGE_ARTIFACTS = {
    "w1": {"domains"},
    "w2": {"domains", "items", "formulas", "tracers", "mocks"},
    "final": {"domains", "items", "formulas", "tracers", "mocks"},
}
STAGE_TOLERATES_UNDECLARED = {"auto", "w1"}
STAGE_TOLERATES_MISSING = {"auto", "w1"}


def run(root: Path, quotas: dict[str, Quota], stage: str, only: str | None) -> Report:
    report = Report()
    targets = [only] if only else sorted(quotas)

    for did in targets:
        if did not in quotas:
            report.error("schema", did, f"`{did}` is not a registered domainId (§2)")
    targets = [d for d in targets if d in quotas]

    # Pass 1: domain files, because items/tracers need their topic ids.
    topic_ids: dict[str, set[str]] = {}
    domain_counts: dict[str, dict[str, int]] = {}
    for did in targets:
        p = root / "domains" / f"{did}.json"
        q = quotas[did]
        wanted = "domains" in STAGE_ARTIFACTS.get(stage, {"domains"})
        if not p.is_file():
            message = f"{q.topics} topics / {q.cards} cards expected"
            if not wanted:
                continue
            if stage in STAGE_TOLERATES_MISSING:
                report.info("quota", rel(p), f"not delivered yet ({message})")
            else:
                report.error("quota", rel(p), f"missing domain file ({message})")
            topic_ids[did] = set()
            continue
        doc = validate_domain(p, did, q, report)
        ids = set()
        if isinstance(doc, dict):
            for t in doc.get("topics") or []:
                if isinstance(t, dict) and isinstance(t.get("id"), str):
                    ids.add(t["id"])
        topic_ids[did] = ids
        domain_counts.setdefault(did, {})["topics"] = len(ids)
        domain_counts[did]["cards"] = sum(
            len(t.get("cards") or []) for t in (doc or {}).get("topics") or [] if isinstance(t, dict)
        )

    # Pass 2: items.
    item_index: dict[str, str] = {}
    for did in targets:
        p = root / "items" / f"{did}.json"
        q = quotas[did]
        if not p.is_file():
            if stage in STAGE_TOLERATES_MISSING:
                report.info("quota", rel(p), f"not delivered yet ({q.items} items expected)")
            else:
                report.error("quota", rel(p), f"missing items file ({q.items} items expected)")
            continue
        doc = validate_items(p, did, q, topic_ids.get(did, set()), report)
        items = (doc or {}).get("items") if isinstance(doc, dict) else None
        domain_counts.setdefault(did, {})["items"] = len(items or [])
        for it in items or []:
            if isinstance(it, dict) and isinstance(it.get("id"), str):
                if it["id"] in item_index:
                    report.error("id-unique", rel(p),
                                 f"id {it['id']} is also defined by domain {item_index[it['id']]}")
                item_index[it["id"]] = did

    # Pass 3: formulas.
    for did in targets:
        p = root / "formulas" / f"{did}.json"
        if not p.is_file():
            if stage == "final":
                report.error("quota", rel(p), "missing formula sheet")
            continue
        validate_formulas(p, did, report)

    # Pass 4: tracers.
    for did in targets:
        tdir = root / "tracers" / did
        files = sorted(tdir.glob("*.json")) if tdir.is_dir() else []
        q = quotas[did]
        tracer_ids: set[str] = set()
        for p in files:
            doc = validate_tracer(p, did, topic_ids.get(did, set()), report)
            if isinstance(doc, dict) and isinstance(doc.get("id"), str):
                if doc["id"] in tracer_ids:
                    report.error("id-unique", rel(p), f"duplicate tracer id {doc['id']}")
                tracer_ids.add(doc["id"])
        domain_counts.setdefault(did, {})["tracers"] = len(files)
        if q.tracers and len(files) != q.tracers:
            message = f"{len(files)} tracer files, quota is {q.tracers}"
            if stage in STAGE_TOLERATES_MISSING and not files:
                report.info("quota", rel(tdir), message)
            elif stage in STAGE_TOLERATES_MISSING:
                report.warn("quota", rel(tdir), message)
            else:
                report.error("quota", rel(tdir), message)
        elif not q.tracers and files:
            report.error("quota", rel(tdir), f"{did} has no tracers in §2 but {len(files)} files exist")

    # Pass 5: mocks. Meaningful only once items exist.
    mdir = root / "mocks"
    mock_files = sorted(mdir.glob("*.json")) if mdir.is_dir() else []
    for p in mock_files:
        validate_mock(p, quotas, item_index, report)
    if stage in ("w2", "final") and not mock_files:
        report.info("mock", rel(mdir), "no mock papers yet — A0 composes them after all domains land")

    # Pass 6: manifest last, because it asserts against what was actually found.
    manifest_path = root / "manifest.json"
    authoritative = stage not in STAGE_TOLERATES_UNDECLARED
    if stage == "final" or manifest_path.is_file():
        validate_manifest(manifest_path, quotas, domain_counts, authoritative, report)
    return report


def print_summary(root: Path, report: Report, verbose: bool) -> None:
    print(f"content root: {rel(root)}")
    print(f"errors: {len(report.errors)}   warnings: {len(report.warnings)}   "
          f"notes: {len(report.infos)}")
    if verbose and report.infos:
        print("\nnotes (not failures):")
        for i in report.infos:
            print("  " + i.render())
    if report.warnings:
        print("\nwarnings:")
        for i in report.warnings:
            print("  " + i.render())
    if report.errors:
        print("\nerrors:")
        for i in report.errors:
            print("  " + i.render())
        by_rule: dict[str, int] = {}
        for i in report.errors:
            by_rule[i.rule] = by_rule.get(i.rule, 0) + 1
        print("\nfailed rules: " + ", ".join(f"{k}×{v}" for k, v in sorted(by_rule.items())))
        print("A shard that fails validation is not delivered. Fix the shard; "
              "do not ask for a validation exception.")
    else:
        print("\nclean.")


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(
        description="Validate DDITPEC content against docs/CONTENT_SCHEMA.md §11.",
        epilog="Exit 0 clean, 1 content violations, 2 usage or contract-file problem.",
    )
    parser.add_argument("--root", type=Path, default=CONTENT_ROOT,
                        help="content directory (default: bundled composeResources content)")
    parser.add_argument("--domain", help="validate one domain shard only, e.g. db")
    parser.add_argument("--stage", choices=STAGES, default="auto",
                        help="auto (working default), w1 (cards), w2 (items), final (release)")
    parser.add_argument("--self-test", action="store_true",
                        help="run the fixture suite that proves each rule can fire")
    parser.add_argument("--verbose", action="store_true", help="also print informational notes")
    args = parser.parse_args(argv)

    quotas = load_quotas()

    if args.self_test:
        return run_self_test(quotas)

    root = args.root
    if not root.is_dir():
        fail(f"content directory not found: {root}", code=2)

    report = run(root, quotas, args.stage, args.domain)
    print_summary(root, report, args.verbose)
    if report.errors:
        return 1
    if args.stage == "final" and report.warnings:
        # Release gate: §13.1 requires zero warnings.
        print("\nfinal stage: warnings are release-blocking (CONTENT_SCHEMA.md §13.1).")
        return 1
    return 0


BLANK = "—"


# ---------------------------------------------------------------------------
# Self-test: a generated valid tree, then one planted defect per rule.
# This is the evidence for W0-09's "validator catches a deliberately broken
# shard". Each case names the rule it must fire; a case that fires nothing, or
# fires a different rule, fails the suite.
# ---------------------------------------------------------------------------
BURMESE = (
    "ဒီစည်းမျဉ်းကို အလွတ်မှတ်ထားရပါမယ်။ မေးခွန်းမေးတဲ့အခါ အရင်ဆုံး ဒီအချက်ကို ရှာပါ။ "
    "ပြီးမှ ကျန်တဲ့အချက်တွေကို တစ်ခုချင်း စစ်ပါ။ မလွဲပါစေနဲ့။ ဒီနေရာမှာ များသောအားဖြင့် "
    "အမှားဖြစ်တတ်တယ်။ ဥပမာတစ်ခု ကြည့်ရအောင်။ တန်ဖိုးတွေကို တစ်ခုချင်း နှိုင်းယှဉ်ပါ။ "
    "ပြီးရင် ရလဒ်ကို ချရေးပါ။ ဒီလိုမှတ်ပါ။ မေးခွန်းတိုင်းမှာ ဒီအဆင့်နှစ်ဆင့် ရှိတယ်။ "
    "အချိန်မကုန်ခင်မှာ အားလုံးကို ပြန်စစ်ပါ။"
)


def burmese(n: int) -> str:
    """A Burmese string of about `n` characters, cut on a clause boundary."""
    out = ""
    while len(out) < n:
        out += BURMESE + " "
    out = out[:n].rstrip()
    if not out.endswith(("။", "း")):
        cut = max(out.rfind("။"), out.rfind(" "))
        if cut > n // 2:
            out = out[:cut + 1]
    return out.rstrip()


def text(n: int) -> dict:
    return {"my": burmese(n)}


def card(did: str, topic_slug: str, idx: int) -> dict:
    return {
        "id": f"{did}.{topic_slug}.c{idx}",
        "order": idx,
        "title": text(30),
        "rule": text(70),
        "body": text(260),
        "trap": text(100),
        "example": text(120),
        "tags": ["example-tag"],
    }


def choice_pool(did: str) -> list[dict]:
    return [{"id": "A", "text": {"my": "1NF"}}, {"id": "B", "text": {"my": "2NF"}},
            {"id": "C", "text": {"my": "3NF"}}, {"id": "D", "text": {"my": "BCNF"}}]


def item(did: str, topic_slug: str, n: int, paper: str = "A") -> dict:
    return {
        "id": f"{did}.{topic_slug}.q{n:02d}",
        "topicId": f"{did}.{topic_slug}",
        "paper": paper,
        "difficulty": 2,
        "targetSeconds": 60 if paper == "A" else 120,
        "stem": text(150),
        "choices": choice_pool(did),
        "answerId": "A",
        "explain": text(200),
        "trapTag": "list-in-one-cell",
        "errorTag": "K",
    }


def tracer(did: str, topic_slug: str) -> dict:
    return {
        "schemaVersion": 1,
        "id": f"{did}.{topic_slug}.sum01",
        "domainId": did,
        "topicId": f"{did}.{topic_slug}",
        "paper": "B",
        "difficulty": 2,
        "targetSeconds": 120,
        "title": {"my": "ပေါင်းလဒ်"},
        "code": [
            {"line": 1, "indent": 0, "text": "sum = 0"},
            {"line": 2, "indent": 0, "text": "FOR i = 1 TO n"},
            {"line": 3, "indent": 1, "text": "sum = sum + A[i]"},
            {"line": 4, "indent": 0, "text": "NEXT i"},
            {"line": 5, "indent": 0, "text": "PRINT sum"},
        ],
        "inputs": [{"name": "n", "value": "2"}, {"name": "A", "value": "[3, 7]"}],
        "steps": [
            {"step": 1, "line": 1, "vars": [{"name": "sum", "value": "0"}], "changed": ["sum"]},
            {"step": 2, "line": 3, "vars": [{"name": "sum", "value": "3"}, {"name": "i", "value": "1"}],
             "arrays": [{"name": "A", "cells": ["3", "7"], "changedIndex": 0}],
             "changed": ["sum", "A"]},
            {"step": 3, "line": 3, "vars": [{"name": "sum", "value": "10"}, {"name": "i", "value": "2"}],
             "arrays": [{"name": "A", "cells": ["3", "7"], "changedIndex": 1}],
             "changed": ["sum", "A"]},
            {"step": 4, "line": 5, "vars": [{"name": "sum", "value": "10"}, {"name": "i", "value": "2"}],
             "changed": ["sum"], "note": {"my": "နောက်ဆုံး ရလဒ်။"}},
        ],
        "finalOutput": "10",
        "question": {
            "stem": {"my": "ဘယ်တန်ဖိုး ထွက်မလဲ။"},
            "choices": [{"id": "A", "text": {"my": "7"}}, {"id": "B", "text": {"my": "10"}},
                        {"id": "C", "text": {"my": "11"}}, {"id": "D", "text": {"my": "0"}}],
            "answerId": "B",
            "explain": text(180),
        },
    }


def build_tree(root: Path, did: str, quotas: dict[str, Quota], with_tracer: bool = False) -> None:
    q = quotas[did]
    topics = []
    items = []
    per_topic = q.cards // q.topics
    # Distribute the item quota so the totals land exactly on the quota.
    base_items, extra = divmod(q.items, q.topics)
    for t in range(1, q.topics + 1):
        slug = f"topic{t}"
        topics.append({
            "id": f"{did}.{slug}",
            "order": t,
            "title": text(30),
            "stars": 5,
            "estMinutes": 6,
            "examNote": text(90),
            "cards": [card(did, slug, c) for c in range(1, per_topic + 1)],
        })
        n_here = base_items + (1 if t <= extra else 0)
        items.extend(item(did, slug, n, paper=q.paper) for n in range(1, n_here + 1))
    (root / "domains").mkdir(parents=True, exist_ok=True)
    (root / "items").mkdir(parents=True, exist_ok=True)
    write_json(root / "domains" / f"{did}.json",
               {"schemaVersion": 1, "domainId": did, "paper": q.paper, "topics": topics})
    write_json(root / "items" / f"{did}.json",
               {"schemaVersion": 1, "domainId": did, "items": items})
    if with_tracer:
        (root / "tracers" / did).mkdir(parents=True, exist_ok=True)
        write_json(root / "tracers" / did / "sum01.json", tracer(did, "topic1"))
    manifest = {
        "schemaVersion": 1,
        "contractVersion": 2,
        "contentVersion": "2026.12.1",
        "contentLanguage": "my",
        "domains": [{
            "id": did, "paper": q.paper, "order": q.order,
            "title": text(30), "blurb": text(60), "stars": q.stars,
            "topicCount": q.topics, "cardCount": q.cards,
            "itemCount": q.items,
            # The fixture ships one tracer, not the whole quota, so declare what
            # actually exists. The quota gap is reported separately as a WARN.
            "tracerCount": 1 if with_tracer else 0,
        }],
        "mocks": [],
    }
    write_json(root / "manifest.json", manifest)


def write_json(path: Path, doc: Any) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(doc, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


def mutate_json(path: Path, fn) -> None:
    doc = json.loads(path.read_text(encoding="utf-8"))
    fn(doc)  # in-place mutation only; the return value is deliberately ignored
    write_json(path, doc)


def _card(doc: dict, t: int = 0, c: int = 0) -> dict:
    return doc["topics"][t]["cards"][c]


TRACER_CASES = [
    ("tracer line not in code", "tracer-structure",
     lambda d: d["steps"][1].__setitem__("line", 99)),
    ("tracer step numbers not contiguous", "tracer-structure",
     lambda d: d["steps"][2].__setitem__("step", 7)),
    ("tracer changed names an unknown var", "tracer-structure",
     lambda d: d["steps"][1].__setitem__("changed", ["missingVar"])),
    ("tracer finalOutput contradicts the trace", "tracer-output",
     lambda d: d.__setitem__("finalOutput", "99")),
    ("tracer answer key contradicts finalOutput", "tracer-answer",
     lambda d: d["question"].__setitem__("answerId", "A")),
]

DOMAIN_CASES = [
    ("wrong schemaVersion", "version",
     lambda d: d.__setitem__("schemaVersion", 2)),
    ("english explanation", "language",
     lambda d: _card(d, 0, 0).__setitem__(
         "body", {"my": "This card explains normalization in English only. "
                         "A learner reading Burmese would not understand it."})),
    ("english-only card title", "language",
     lambda d: _card(d, 0, 0).__setitem__("title", {"my": "Normalization (1NF)"})),
    ("blank body", "my-missing",
     lambda d: _card(d, 0, 0).__setitem__("body", {"my": "   "})),
    ("english `en` field filled in", "en-blank",
     lambda d: _card(d, 0, 0)["rule"].__setitem__("en", "One value per cell.")),
    ("uppercase card id", "id-format",
     lambda d: _card(d, 0, 1).__setitem__("id", "db.Topic1.c2")),
    ("duplicate card id", "id-unique",
     lambda d: _card(d, 0, 1).__setitem__("id", _card(d, 0, 0)["id"])),
    ("card order skips a number", "order",
     lambda d: _card(d, 0, 1).__setitem__("order", 5)),
    ("a card is missing", "quota",
     lambda d: d["topics"][0]["cards"].pop()),
    ("rule over budget", "budget",
     lambda d: _card(d, 0, 0).__setitem__("rule", {"my": burmese(140)})),
    ("full card over the reading budget", "cards-total",
     lambda d: _card(d, 0, 0).update({
         "title": text(60), "rule": text(100), "body": text(320),
         "trap": text(120), "example": text(140)})),
    ("URL in an example", "banned",
     lambda d: _card(d, 0, 0).__setitem__(
         "example", {"my": burmese(60) + " www.example.com"})),
    ("placeholder token", "banned",
     lambda d: _card(d, 0, 0).__setitem__("trap", {"my": burmese(50) + " TBD"})),
    ("high star outside 1-5", "schema",
     lambda d: d["topics"][0].__setitem__("stars", 9)),
]

ITEM_CASES = [
    ("unknown topicId", "topic-ref",
     lambda d: d["items"][0].__setitem__("topicId", "db.nosuchtopic")),
    ("answerId not among the choices", "answer",
     lambda d: d["items"][0].__setitem__("answerId", "E")),
    ("three choices on a paper A item", "choices",
     lambda d: d["items"][0].__setitem__("choices", d["items"][0]["choices"][:3])),
    ("invalid errorTag", "schema",
     lambda d: d["items"][0].__setitem__("errorTag", "X")),
    ("english stem", "language",
     lambda d: d["items"][1].__setitem__(
         "stem", {"my": "Which normal form does this relation violate first?"})),
]


def run_self_test(quotas: dict[str, Quota]) -> int:
    results: list[tuple[str, bool, str]] = []
    with tempfile.TemporaryDirectory(prefix="dditpec-content-") as tmp:
        base = Path(tmp) / "base"
        build_tree(base, "db", quotas)
        clean = run(base, quotas, "auto", "db")
        results.append(("clean fixture has no errors", not clean.errors,
                        "\n    ".join(i.render() for i in clean.errors) or "clean"))

        cases: list[tuple[str, str, str, Any, str]] = []
        for name, rule, fn in DOMAIN_CASES:
            cases.append((name, rule, "domains/db.json", fn, "db"))
        for name, rule, fn in ITEM_CASES:
            cases.append((name, rule, "items/db.json", fn, "db"))

        for name, rule, relpath, fn, domain in cases:
            case_dir = Path(tmp) / f"case-{len(results)}"
            shutil.copytree(base, case_dir)
            mutate_json(case_dir / relpath, fn)
            rep = run(case_dir, quotas, "auto", domain)
            hit = [i for i in rep.errors if i.rule == rule]
            results.append((name, bool(hit),
                            hit[0].detail if hit else f"no `{rule}` error; got "
                            + (", ".join(sorted({i.rule for i in rep.errors})) or "clean")))

        # §5 reading band, under side. Deliberately a warning: a shard a few characters short is
        # shippable, it just needs one more concrete detail. The point is that it is never silent.
        case_dir = Path(tmp) / "case-card-under-band"
        shutil.copytree(base, case_dir)
        mutate_json(case_dir / "domains" / "db.json",
                    lambda d: _card(d, 0, 0).update({
                        "title": {"my": burmese(30)},
                        "rule": {"my": burmese(70)},
                        "body": {"my": burmese(200)},
                        "trap": {"my": burmese(40)},
                        "example": {"my": burmese(40)}}))
        rep = run(case_dir, quotas, "auto", "db")
        hit = [i for i in rep.warnings if i.rule == "cards-total"]
        results.append(("full card under the reading band warns", bool(hit),
                        hit[0].detail if hit else "no `cards-total` warning"))

        # Manifest disagreement.
        case_dir = Path(tmp) / "case-manifest"
        shutil.copytree(base, case_dir)
        mutate_json(case_dir / "manifest.json",
                    lambda d: d["domains"][0].__setitem__("cardCount", 5))
        rep = run(case_dir, quotas, "auto", "db")
        hit = [i for i in rep.errors if i.rule == "manifest"]
        results.append(("manifest declares a wrong count", bool(hit),
                        hit[0].detail if hit else "no `manifest` error"))

        # Mock referencing a missing item, with the wrong count.
        case_dir = Path(tmp) / "case-mock"
        shutil.copytree(base, case_dir)
        ids = [it["id"] for it in
               json.loads((case_dir / "items" / "db.json").read_text(encoding="utf-8"))["items"]][:59]
        write_json(case_dir / "mocks" / "mockA1.json", {
            "schemaVersion": 1, "id": "mockA1", "paper": "A", "durationMinutes": 90,
            "title": {"my": "Mock A 1"},
            "blueprint": {"db": 59}, "itemIds": ids + ["db.topic1.q99"],
        })
        rep = run(case_dir, quotas, "auto", "db")
        hit = [i for i in rep.errors if i.rule == "mock"]
        results.append(("mock references a missing item", bool(hit),
                        hit[0].detail if hit else "no `mock` error"))

        # Encoding rules.
        case_dir = Path(tmp) / "case-crlf"
        shutil.copytree(base, case_dir)
        p = case_dir / "domains" / "db.json"
        p.write_bytes(p.read_bytes().replace(b"\n", b"\r\n"))
        rep = run(case_dir, quotas, "auto", "db")
        hit = [i for i in rep.errors if i.rule == "schema"]
        results.append(("CRLF line endings", bool(hit), hit[0].detail if hit else "no `schema` error"))

        case_dir = Path(tmp) / "case-bom"
        shutil.copytree(base, case_dir)
        p = case_dir / "domains" / "db.json"
        p.write_bytes(b"\xef\xbb\xbf" + p.read_bytes())
        rep = run(case_dir, quotas, "auto", "db")
        hit = [i for i in rep.errors if i.rule == "schema"]
        results.append(("UTF-8 BOM", bool(hit), hit[0].detail if hit else "no `schema` error"))

        # Tracer rules, in a domain that owns tracers.
        tbase = Path(tmp) / "tracer-base"
        build_tree(tbase, "pcode", quotas, with_tracer=True)
        tclean = run(tbase, quotas, "auto", "pcode")
        results.append(("clean pcode+tracer fixture has no errors", not tclean.errors,
                        "\n    ".join(i.render() for i in tclean.errors) or "clean"))
        for name, rule, fn in TRACER_CASES:
            case_dir = Path(tmp) / f"tracer-{len(results)}"
            shutil.copytree(tbase, case_dir)
            mutate_json(case_dir / "tracers" / "pcode" / "sum01.json", fn)
            rep = run(case_dir, quotas, "auto", "pcode")
            hit = [i for i in rep.errors if i.rule == rule]
            results.append((name, bool(hit),
                            hit[0].detail if hit else f"no `{rule}` error; got "
                            + (", ".join(sorted({i.rule for i in rep.errors})) or "clean")))

    width = max(len(n) for n, _, _ in results)
    failed = 0
    for name, ok, detail in results:
        mark = "PASS" if ok else "FAIL"
        if not ok:
            failed += 1
        print(f"{mark}  {name.ljust(width)}  {detail if not ok else ''}".rstrip())
    print(f"\nself-test: {len(results) - failed}/{len(results)} cases passed")
    if failed:
        print("The validator did not catch a planted defect. Fix the script before trusting it.")
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
