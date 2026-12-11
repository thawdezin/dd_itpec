#!/usr/bin/env python3
"""Analyze crawled pages of itpectextbook.com into structured findings.

Inputs : raw/*.html + index.json (produced by crawl.py)
Outputs: analysis/*.json + analysis/summary.md
"""

import html as htmllib
import json
import re
from collections import defaultdict
from pathlib import Path

HERE = Path(__file__).parent
RAW = HERE / "raw"
ANALYSIS = HERE / "analysis"

TEXT_RE = re.compile(r"<(script|style)[^>]*>.*?</\1>", re.I | re.S)
TAG_RE = re.compile(r"<[^>]+>")
WS_RE = re.compile(r"\s+")


def text_of(fragment: str) -> str:
    fragment = TEXT_RE.sub(" ", fragment)
    fragment = TAG_RE.sub(" ", fragment)
    return WS_RE.sub(" ", htmllib.unescape(fragment)).strip()


def main() -> None:
    ANALYSIS.mkdir(exist_ok=True)
    index = json.loads((HERE / "index.json").read_text(encoding="utf-8"))
    pages = index["pages"]

    by_kind = defaultdict(list)
    for url, meta in pages.items():
        path = re.sub(r"^https://itpectextbook\.com", "", url) or "/"
        if path.startswith("/practice/exams/"):
            kind = "exam_paper"
        elif path.startswith("/practice/chapters/"):
            kind = "practice_chapter"
        elif path.startswith("/practice/concepts/"):
            kind = "practice_concept_index"
        elif path.startswith("/practice/"):
            kind = "practice_item"
        elif path.startswith("/private/fe-v"):
            kind = "textbook_section"
        elif path.startswith("/private/volumes/"):
            kind = "volume_chapter"
        elif path.startswith("/chapters/"):
            kind = "public_chapter"
        elif path.startswith("/notes/"):
            kind = "note"
        elif path.startswith("/video/"):
            kind = "video"
        elif path.startswith("/courses/"):
            kind = "course"
        else:
            kind = "other"
        by_kind[kind].append((path, meta))

    # ---- exam papers: question counts from listing page text
    exam_papers = []
    for path, meta in sorted(by_kind.get("exam_paper", [])):
        body = (RAW / meta["slug"]).read_text(encoding="utf-8", errors="replace")
        m = re.search(r"(\d+)\s+of\s+\d+\s+questions?\s+match", text_of(body))
        count = None
        if m:
            count = int(m.group(1))
        else:
            m2 = re.search(r"(\d+)\s+questions?", text_of(body))
            count = int(m2.group(1)) if m2 else None
        exam_papers.append({"path": path, "title": meta["title"], "questions": count})

    # ---- concept indexes: sections + concept counts
    concept_indexes = []
    for path, meta in sorted(by_kind.get("practice_concept_index", [])):
        body = (RAW / meta["slug"]).read_text(encoding="utf-8", errors="replace")
        t = text_of(body)
        sections = re.findall(r"(\d+)([A-Z][A-Za-z/ \-]+?)(\d+) concepts", t)
        concept_indexes.append(
            {
                "path": path,
                "title": meta["title"],
                "sections": [
                    {"n": int(n), "name": name.strip(), "concepts": int(c)}
                    for n, name, c in sections
                ],
            }
        )

    # ---- practice items: which chapter/section they belong to + source tags
    item_re = re.compile(r"^/practice/([^/]+)/$")
    practice_items = []
    for path, meta in sorted(by_kind.get("practice_item", [])):
        m = item_re.match(path)
        if not m:
            continue
        practice_items.append({"slug": m.group(1), "title": meta["title"]})

    # ---- textbook sections (private/fe-v*)
    sections_re = re.compile(r"^/private/(fe-v\d+/ch\d+)/([^/]+)/$")
    textbook_sections = defaultdict(list)
    for path, meta in sorted(by_kind.get("textbook_section", [])):
        m = sections_re.match(path)
        if m:
            textbook_sections[m.group(1)].append(m.group(2))

    # ---- public chapter landing pages
    public_chapters = [
        {"path": p, "title": m["title"], "h1": m["h1"]}
        for p, m in sorted(by_kind.get("public_chapter", []))
    ]

    out = {
        "page_counts_by_kind": {k: len(v) for k, v in sorted(by_kind.items())},
        "total_pages_crawled": len(pages),
        "crawl_errors": index.get("errors", []),
        "exam_papers": exam_papers,
        "practice_concept_indexes": concept_indexes,
        "practice_item_count": len(practice_items),
        "practice_items": practice_items,
        "textbook_sections_by_chapter": dict(textbook_sections),
        "public_chapters": public_chapters,
    }
    (ANALYSIS / "structure.json").write_text(
        json.dumps(out, indent=1, ensure_ascii=False), encoding="utf-8"
    )

    # ---- summary
    lines = [
        "# Crawl analysis summary — itpectextbook.com",
        "",
        f"- Pages crawled: {len(pages)} (errors: {len(index.get('errors', []))})",
        "- Page counts by kind:",
    ]
    for k, v in sorted(out["page_counts_by_kind"].items()):
        lines.append(f"  - {k}: {v}")
    lines += ["", "## Exam papers", ""]
    for e in exam_papers:
        lines.append(f"- {e['path']} — {e['questions']} questions")
    lines += ["", "## Concept indexes (sections + concept counts)", ""]
    for ci in concept_indexes:
        secs = ", ".join(f"{s['name']} ({s['concepts']})" for s in ci["sections"])
        lines.append(f"- {ci['path']}: {secs}")
    (ANALYSIS / "summary.md").write_text("\n".join(lines) + "\n", encoding="utf-8")
    print("\n".join(lines[:40]))


if __name__ == "__main__":
    main()
