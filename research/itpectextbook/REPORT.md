# ITPEC reference-site research — itpectextbook.com

**Collected by:** R1 (data collection only) · **Date:** 2026-12-11
**Source:** https://itpectextbook.com (public pages, crawled read-only) + official outline PDF from itpec.org.
**Purpose:** reference data so content agents (C1–C10) and feature agents (A3–A6) can implement with real-world grounding.

> ⚠️ **Copyright boundary (D-03 / START_HERE):** this site hosts IPA Japan textbook prose and original exam questions. **Nothing here may be copied verbatim into app content.** Use it for taxonomy, counts, patterns, and statistics only. App items must be newly written on the same pattern.

---

## 1. Official exam facts (authoritative — from ITPEC outline PDF)

Source: `refs/itpec-outline-from-april2024.pdf` — "Outline of ITPEC Common Examination, applied from April 2024" (as of 2023-08-10), linked from the site's Subject B note.

| Fact | Subject A | Subject B |
| --- | --- | --- |
| Duration | **90 mins** | **100 mins** ✅ (resolves ROADMAP §2 open note) |
| Questions | 60 MCQ (1 from 4) | 20 MCQ |
| Composition | — | **16 Algorithm & Programming + 4 Information Security** (official Note 2) |
| Time slot | Morning | Afternoon |
| Total points | 100 | 100 |
| Pass points | **60** | **60** |

- Pseudocode questions: official Note 1 — programming-thinking questions in a pseudo programming language are included.
- IT Passport (different exam): 120 mins, 100 MCQ, pass 60% — out of scope, listed only to avoid confusion.
- Applied IT Engineer: 150 mins morning/afternoon, 80 MCQ + 7 short answers — different exam, not FE.

**Matches app assumptions:** ROADMAP §2 (60 Q / 90 min A; 20 Q / 100 min B; 16+4 split; 60/100 bar) is fully confirmed by the official outline.

## 2. Exam statistics (from site's Subject B note, Nov 2026)

- Overall FE failure rate cited: **~62 of 100 candidates fail**.
- **April 2026 (Myanmar): 809 sat → 303 passed ≈ 37.5% pass rate.**
- The note's claimed failure causes: (1) relying on textbook alone for Subject B, (2) not knowing what to study, (3) not practicing enough even when they know.
- Claimed differentiator: Subject B (PM part) is where students struggle; Subject A is comparatively comfortable.
- Useful for Home/marketing copy and for weighting `secb`/`pcode` urgency — quote as "site author's claim", not official statistics.

## 3. Site structure (what it is)

A bilingual (Burmese UI chrome + English textbook body) digital library for the ITPEC FE textbook, plus practice bank, videos, paid courses, notes.

Top-level nav: Library · Chapters · Practice · Videos · Feedback · Courses · Study (my-courses) · Notes.

### 3.1 Two volumes, 14 chapters (the site's full FE taxonomy)

| Vol | # | Chapter | Slug |
| --- | --- | --- | --- |
| 1 IT Fundamentals | 1 | Hardware | `fe-v1-ch01` |
| 1 | 2 | Information Processing System | `fe-v1-ch02` |
| 1 | 3 | Software | `fe-v1-ch03` |
| 1 | 4 | Database | `fe-v1-ch04` |
| 1 | 5 | Network | `fe-v1-ch05` |
| 1 | 6 | Security | `fe-v1-ch06` |
| 1 | 7 | Data Structure and Algorithm | `fe-v1-ch07` |
| 2 IT Strategy & Management | 1 | Corporate and Legal Affairs | `fe-v2-ch01` |
| 2 | 2 | Business Strategy | `fe-v2-ch02` |
| 2 | 3 | Information Systems Strategy | `fe-v2-ch03` |
| 2 | 4 | Development Technology | `fe-v2-ch04` |
| 2 | 5 | Project Management | `fe-v2-ch05` |
| 2 | 6 | Service Management | `fe-v2-ch06` |
| 2 | 7 | System Audit and Internal Control | `fe-v2-ch07` |

- Volumes show "7 chapters · 113 exercises" each.
- Chapter 1 of Vol 1 begins at textbook p.13; chapter page URLs are `/chapters/<slug>/` (public, full prose) — textbook source: *New FE Textbook Vol.1 · IT Fundamentals · First Edition, April 2015*.
- **240 textbook sections total** (Vol 1: 136, Vol 2: 104). Per-chapter section counts:

| Chapter | Sections | | Chapter | Sections |
| --- | ---: | --- | --- | ---: |
| fe-v1-ch01 Hardware | 5 | | fe-v2-ch01 Corporate & Legal | 15 |
| fe-v1-ch02 Info Processing | 16 | | fe-v2-ch02 Business Strategy | 22 |
| fe-v1-ch03 Software | 21 | | fe-v2-ch03 IS Strategy | 13 |
| fe-v1-ch04 Database | 24 | | fe-v2-ch04 Development Tech | 31 |
| fe-v1-ch05 Network | 28 | | fe-v2-ch05 Project Mgmt | 5 |
| fe-v1-ch06 Security | 19 | | fe-v2-ch06 Service Mgmt | 10 |
| fe-v1-ch07 DS & Algorithm | 23 | | fe-v2-ch07 System Audit | 8 |

- Section-level URLs: ch01/ch02 use public `/chapters/<slug>/<section>/`, the rest use `/private/fe-vN/chNN/<section>/` (e.g. `sql-joins`, `sql-subqueries`). Machine-readable list: `analysis/sitemap-taxonomy.json`.

### 3.2 Concept weights per chapter (topic weight for quota planning)

The site's concept indexes expose **493 practice concepts** grouped by section — a real-world proxy for topic weight. Full data: `analysis/concept-counts.json`.

| Chapter | Sections | Concepts | Top sections (concepts) |
| --- | ---: | ---: | --- |
| fe-v1-ch01 Hardware | 4 | 65 | CPU & Main Memory 31 · Data Representation 13 · I/O 15 |
| fe-v1-ch02 Info Processing | 5 | 41 | Evaluation of IPS 18 · Multimedia 8 |
| fe-v1-ch03 Software | 3 | 24 | Prog. Languages & Processors 9 · Classification 7 · Files 8 |
| fe-v1-ch04 Database | 3 | 36 | Outline of DB 20 · SQL 11 · Various DBs 5 |
| fe-v1-ch05 Network | 5 | 41 | Network Mechanism 18 · The Internet 13 |
| fe-v1-ch06 Security | 2 | 48 | Overview of Security 35 · Security Measures 13 |
| fe-v1-ch07 DS & Algorithm | 2 | 24 | Data Structure 12 · Basic Algorithm 12 |
| fe-v2-ch01 Corporate & Legal | 4 | 69 | Management Science 40 · Corporate Accounting 11 |
| fe-v2-ch02 Business Strategy | 3 | 53 | Business Strategy Mgmt 30 · Business Industry 19 |
| fe-v2-ch03 IS Strategy | 2 | 23 | Overview of IS Strategy 14 · IS Planning 9 |
| fe-v2-ch04 Development Tech | 2 | 26 | Software Dev Technology 24 |
| fe-v2-ch05 Project Mgmt | 2 | 19 | Subject Group Mgmt 17 |
| fe-v2-ch06 Service Mgmt | 2 | 14 | Method of Service Mgmt 11 |
| fe-v2-ch07 System Audit | 2 | 10 | System Audit 7 · Internal Control 3 |
| **Total** | **43** | **493** | |

**Signals for C1–C10:** Hardware (65), Corporate/Legal (69) and Security (48) are the site's heaviest chapters; System Audit (10) and Service Mgmt (14) are lightest. Compare against `CONTENT_SCHEMA.md` §2 quotas — if a domain feels thin, these weights say where the exam actually spends its questions.

### 3.3 Practice-question bank size per chapter

The site's chapter practice pages list **998 questions total** (`analysis/questions-per-chapter.json`):

| Chapter | Qs | | Chapter | Qs |
| --- | ---: | --- | --- | ---: |
| fe-v1-ch01 Hardware | 335* | | fe-v2-ch01 Corporate & Legal | 83 |
| fe-v1-ch02 Info Processing | 45 | | fe-v2-ch02 Business Strategy | 82 |
| fe-v1-ch03 Software | 48 | | fe-v2-ch03 IS Strategy | 30 |
| fe-v1-ch04 Database | 50 | | fe-v2-ch04 Development Tech | 71 |
| fe-v1-ch05 Network | 60 | | fe-v2-ch05 Project Mgmt | 26 |
| fe-v1-ch06 Security | 82 | | fe-v2-ch06 Service Mgmt | 27 |
| fe-v1-ch07 DS & Algorithm | 39 | | fe-v2-ch07 System Audit | 20 |

\* Hardware's 335 includes the historical-PDF question bank that concentrates there; treat as "bank size", not "exam weight". Exam-weight signal is the concept table above (§3.2).

### 3.2 Practice taxonomy

- `/practice/` splits into **By Concept** (`/practice/concepts/<chapter>/`) and **Examinations** (`/practice/exams/`).
- **541 individual concept-practice item slugs** (stable, kebab-case topic names like `database-equijoin`, `network-subnet-cidr`, `project-spi-formula`) — full list in `analysis/sitemap-taxonomy.json`. These are a ready-made **topic inventory** for cross-checking domain coverage.
- Each concept index lists textbook sections with concept counts (e.g. Database: Outline 20 · SQL 11 · Various DBs 5).
- Concept practice pages group questions by source: **ITPEC Practice · Historical PDFs · Textbook Exercises**, with year filters 2007–2026, "unanswered only", and "include Japan-specific questions" toggle.
- Individual concept pages: ~540+ slugs in sitemap, e.g. `database-equijoin`, `network-subnet-cidr`, `project-spi-formula`. These slugs are a ready-made **topic inventory** for cross-checking domain coverage.

### 3.3 Exam papers available on the site

(listing from `/practice/exams/`)

| Year | Papers | Questions (verified from each paper page) |
| --- | --- | --- |
| 2026 | Spring A, Spring B | 60 / 20 |
| 2025 | Autumn A/B, Spring A/B | 60 / 20 each |
| 2024 | Autumn A/B, Spring A/B | 60 / 20 each |
| 2023 | Autumn A, Spring A | **80** / — |
| 2022 | Autumn A | **80** / — |

- **Format change is data-verified:** 2022–2023 Subject A papers have **80 questions**, 2024+ have **60** — exactly matching the April-2024 official outline change. App mocks follow the current 60-question format; historical banks are practice-only. Machine-readable: `analysis/exam-papers.json`.
- Older/partial papers remain accessible only through concept/chapter practice (site's own note).

### 3.4 Question page anatomy (patterns worth borrowing)

Each question page shows: concept tag → related questions sharing the same concept → source label + stable ID (`2026S-A-Q001`, `tb-v1-c4-q9`) → image of original + text transcription → answer choices → check answer → publisher answer/commentary behind "private review". Related-question linking by verified concept is exactly the app's `trapTag`/`topicId` idea — validates the schema design.

## 4. Feature inventory (UI/UX patterns observed)

- **Progress & sync model (from `/progress/`):** learning works without registration; **guest answers stay in memory for the visit only** (never localStorage); Google sign-in persists attempts, bookmarks, highlights, lesson completions, reader settings, reading checkpoints; offline changes retry on reconnect ("wait for Synced"); **export = "Download my progress"** (file contains learning history — keep private); restore-from-file not available in their pilot. Guest mode shows **no metrics at all** — percentages/counts only after sign-in. Reader settings: text size (px), line spacing, theme Light/Sepia/Dark, per-device guest settings.
- **Sign-in (Google) or "Continue as guest"** — progress/bookmarks/old-question saves sync across devices. (App v1: local-only, no account — deliberately simpler; the site's guest-loses-data-on-reload behavior is a anti-pattern to avoid: the app persists locally from first launch.)
- **Focus mode** toggle on reading pages.
- **Reading progress**: per-section "Mark complete", progress % per chapter, "Your reading & progress" page.
- **Bookmarks** on questions (◇ Bookmark).
- **Highlight → practice:** highlighted passages in the textbook open related questions ("Practice this concept, 3 questions").
- **Study roadmap generator**: exam session (April/October) + year + first study day + daily study time (30 min–8 h) + revision buffer (7/14/21/30 d) → personalized plan with print. Overlaps the app's parked v2 "fixed 14-day pass plan".
- **Videos**: DSA series 35 videos free (YouTube playlist), Subject B series 20 videos free; lesson completion tracking.
- **Notes/blog** ("The Pinboard") — announcements + learning notes.
- **Paid courses**: Full Course (zero→pass), Subject A Old Questions, Subject B PM course.
- **Testimonials/feedback** page with student pass stories.

## 5. Content signals for C1–C10 (how the site maps to app domains)

Cross-reference only — quotas stay as `docs/CONTENT_SCHEMA.md` §2.

| App domain | Site chapter(s) | Site concept examples |
| --- | --- | --- |
| `math` | v2-ch01 Applied Mathematics (subsection) | set, probability, statistics, graph theory, numerical analysis, queueing theory, propositional logic |
| `algo` | v1-ch07 + parts of v2-ch01 | search/sort, trees, hash, complexity, DFS/BFS, automata (pcode practice also here) |
| `arch` | v1-ch01 + ch02 | CPU, cache, memory hierarchy, RAID, interrupts, throughput, virtual memory |
| `db` | v1-ch04 | SQL forms/subqueries/joins, ER, normalization, locking, 2PC, data warehouse |
| `net` | v1-ch05 | OSI, TCP/IP, subnet/CIDR, ARP/DNS/DHCP, CSMA/CD, VoIP, QoS |
| `sec` | v1-ch06 (+ v2-ch01 laws) | crypto/signature, PKI, IDS, social engineering, VPN, WPA, XSS |
| `se` | v2-ch04 | UML, testing levels, waterfall/XP/agile, refactoring, maintenance, COCOMO |
| `mgmt` | v2-ch01/02/03/05/06/07 | CPM/PERT, EVM, FP, SLA/ITIL, capacity, audit, BPR, ERP/SCM/CRM, break-even, TQM |
| `pcode` | v1-ch07 + video Subject B | pseudocode tracing, data structures in traces, loops/recursion |
| `secb` | v1-ch06 + video Subject B | security scenario reasoning (4/20 official weight) |

## 6. What was NOT collected (honest limits)

- Full textbook prose of 14 chapters — **deliberately excluded** (copyright; app must author original Burmese content anyway).
- Question text/answers of past papers — **deliberately excluded** (D-03; IDs and concept tags only).
- Authenticated areas (`/my-courses/`, saved progress) — require Google sign-in; not accessed.
- Video contents (YouTube-hosted) — titles only.

---

## Appendix A — crawl artifacts

- `crawl.py` — BFS crawler (same-host, 0.15 s delay, no auth). **Run result: 2089 pages, 0 errors, queue drained.**
- `analyze.py` — extracts structure → `analysis/structure.json`, `analysis/summary.md`.
- `index.json` — URL → title/h1/links for all 2089 crawled pages.
- `raw/` — raw HTML snapshots (2089 files).
- `analysis/` — machine-readable findings:
  - `sitemap-taxonomy.json` — 14 chapters, 240 section slugs, 541 practice slugs, 13 exam papers
  - `concept-counts.json` — 493 concepts by chapter/section (topic weight)
  - `questions-per-chapter.json` — 998 practice questions by chapter
  - `exam-papers.json` — 13 papers with verified question counts
  - `structure.json` — full page inventory by kind (539 unique practice-item pages, 219 private textbook sections, 194 chapter-practice pages, 15 concept indexes)
  - `progress-page-text.txt` — progress page text (guest mode)
- `refs/itpec-outline-from-april2024.pdf` + `refs/outline-extracted.txt` — official exam outline.

## Appendix B — key URLs

- Homepage / chapter list: https://itpectextbook.com/
- Practice hub: https://itpectextbook.com/practice/
- Exam papers: https://itpectextbook.com/practice/exams/
- Concept indexes: https://itpectextbook.com/practice/concepts/fe-v1-ch0N/ … fe-v2-ch0N/
- Official outline PDF: https://itpec.org/about/Outline_of_ITPEC_Common_Examination-fromApril2024.pdf
- Subject B statistics note: https://itpectextbook.com/notes/subject-b-exam-preparation/
