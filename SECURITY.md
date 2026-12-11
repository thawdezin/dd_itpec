# SECURITY.md — DDITPEC Security Policy

Read first: [`AI_USAGE_POLICY.md`](AI_USAGE_POLICY.md) · [`AGENTS.md`](AGENTS.md) · canonical rule set at `/Users/thawdezin/StudioProjects/CMP_KMP_RULE/` (especially `security-hardening.md`, `logging-output-security.md`, `support-diagnostics.md`, `security-block-ui.md`, `delivery-checklist.md`).

## What this app protects

DDITPEC is an offline-first ITPEC FE study companion. There is no account system, no user-generated content, and no server that stores learner data in v1.

| Asset | Classification | Boundary |
| --- | --- | --- |
| Authored study content (cards, items, tracers) | Client-extractable, cost-increased | Bundled assets; no server-side crown jewel |
| Learner progress, answers, mock results | Local-only private data | On-device store, never uploaded |
| Error journal / support report | Local-only, encrypted at rest and in export | Encrypted envelope, allow-listed fields only |
| Remote app metadata (`apps.json`) | Public | Read-only HTTPS fetch |

Crown-jewel policy: nothing in this app is worth a server-side authorization boundary in v1. If any paid tier, entitlement, or synced learner data is ever added, that data and its entitlement check move server-side before release. A local boolean is never authoritative.

## Non-negotiable rules

1. **No secrets in the client.** No API keys, HMAC secrets, admin credentials, or shared passphrases in source, resources, or remote config. Obfuscation is not a secret boundary.
2. **TLS only.** No cleartext, no trust-all, no hostname-verification bypass.
3. **Zero sensitive output in every build.** No request/response bodies, headers, tokens, user text, PII, database rows, clipboard content, or raw stack traces in console, log, analytics, crash report, test failure, or screenshot. Debug builds are not an exception.
4. **Minimum retained data.** The answer log is bounded, the error journal is grouped and capped, and nothing leaves the device without an explicit user tap.
5. **Explicit user action for export.** Support diagnostics export happens only on a deliberate `Copy error log` tap, encrypted, with allow-listed fields.
6. **No owner bypass in production.** No hidden multi-tap developer mode, hard-coded unlock, persisted bypass, or decrypt-owner UI in a release artifact.
7. **Exported components audited.** Every Android `exported` component is justified, and external inputs are validated.
8. **No competitor detection.** Installed-app inventory is never used as a security signal.

## Reporting a vulnerability

Contact the developer through the project's public channels listed in the app's Settings → Contact section (Messenger / Telegram). Do not include credentials, user data, or exploit payloads in a first message. Do not open a public issue containing a reproducible exploit.

## Authorized defensive review

Defensive review is authorized only within a documented scope agreed in writing with the developer. Authorized reviewers must not exfiltrate user data, must not retain copies of credentials, and must report findings privately.

## Release gate

`delivery-checklist.md` in the canonical rule set is the acceptance authority. Security, zero-output, and support-diagnostics sections are release-blocking. An item that has not been verified is reported as `Not verified`, which is a release blocker — never as a pass.
