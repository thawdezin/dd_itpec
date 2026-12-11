#!/usr/bin/env python3
"""BFS crawler for https://itpectextbook.com — data collection only.

Polite: single-threaded, small delay, same-host links only.
Output: raw HTML per page + links index + page index (JSON).
No credentials, no cookies, no authenticated areas.
"""

import json
import re
import time
import urllib.parse
import urllib.request
from pathlib import Path

BASE = "https://itpectextbook.com"
OUT = Path(__file__).parent / "raw"
DELAY = 0.15
MAX_PAGES = 3000
UA = "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0 Safari/537.36"

LINK_RE = re.compile(r'<a\s[^>]*href=["\']([^"\']+)["\']', re.I)
TITLE_RE = re.compile(r"<title[^>]*>(.*?)</title>", re.I | re.S)
H1_RE = re.compile(r"<h1[^>]*>(.*?)</h1>", re.I | re.S)

SKIP_EXT = re.compile(
    r"\.(png|jpe?g|webp|gif|svg|css|js|woff2?|ttf|pdf|mp4|webm|ico|xml|txt)(\?|$)",
    re.I,
)


def slug_of(url: str) -> str:
    p = urllib.parse.urlparse(url)
    path = p.path.strip("/") or "index"
    path = re.sub(r"[^a-zA-Z0-9._-]+", "_", path)
    if p.query:
        path += "__" + re.sub(r"[^a-zA-Z0-9._-]+", "_", p.query)[:80]
    return path + ".html"


def normalize(href: str, current: str) -> str | None:
    if not href or href.startswith(("#", "mailto:", "tel:", "javascript:", "data:")):
        return None
    absu = urllib.parse.urljoin(current, href)
    parts = urllib.parse.urlparse(absu)
    if parts.netloc and parts.netloc != urllib.parse.urlparse(BASE).netloc:
        return None
    if parts.scheme not in ("http", "https"):
        return None
    if SKIP_EXT.search(parts.path):
        return None
    # strip fragment, keep query (question= params matter for practice pages)
    return urllib.parse.urlunparse((parts.scheme, parts.netloc, parts.path, "", parts.query, ""))


def main() -> None:
    OUT.mkdir(parents=True, exist_ok=True)
    seen: set[str] = set()
    queue = [BASE + "/"]
    index = {}
    errors = []

    while queue and len(index) < MAX_PAGES:
        url = queue.pop(0)
        if url in seen:
            continue
        seen.add(url)
        try:
            req = urllib.request.Request(url, headers={"User-Agent": UA})
            with urllib.request.urlopen(req, timeout=30) as resp:
                body = resp.read()
                final_url = resp.geturl()
                status = resp.status
                ctype = resp.headers.get("Content-Type", "")
        except Exception as exc:  # noqa: BLE001 - record, don't crash crawl
            errors.append({"url": url, "error": type(exc).__name__})
            continue

        if "html" not in ctype:
            continue

        html = body.decode("utf-8", errors="replace")
        slug = slug_of(url)
        (OUT / slug).write_text(html, encoding="utf-8")

        title_m = TITLE_RE.search(html)
        h1_m = H1_RE.search(html)
        links = []
        for href in LINK_RE.findall(html):
            n = normalize(href, final_url)
            if n and n not in seen:
                links.append(n)
                if n not in queue:
                    queue.append(n)

        index[url] = {
            "slug": slug,
            "status": status,
            "title": re.sub(r"\s+", " ", title_m.group(1)).strip() if title_m else "",
            "h1": re.sub(r"<[^>]+>", "", h1_m.group(1)).strip() if h1_m else "",
            "bytes": len(body),
            "links": sorted(set(links)),
        }
        time.sleep(DELAY)

    (OUT.parent / "index.json").write_text(
        json.dumps({"pages": index, "errors": errors}, indent=1, ensure_ascii=False),
        encoding="utf-8",
    )
    print(f"pages={len(index)} errors={len(errors)} queued_left={len(queue)}")


if __name__ == "__main__":
    main()
