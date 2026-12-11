# VERIFICATION.md — Evidence Log

Owner: **A8 (QA)**. Every row in `ROADMAP.md` §14 gets an entry here with evidence. A result is `Pass`, `Fail`, or `Not verified` — `Not verified` is never a pass, and a release-blocking item that is `Not verified` blocks release.

Do not paste sensitive values into this file. Reference evidence by screenshot filename, device model, and OS version only.

---

## 1. Environment record

| Field | Value |
| --- | --- |
| Toolchain version | `kotlin_cli_version=0.14.1` |
| Content version | `TBD — from manifest.json` |
| App version / build | `TBD — from installed artifact` |
| Android test devices | `TBD — model, OS, nav mode` |
| iOS test devices | `TBD — model, OS` |
| Tablet / foldable | `TBD` |

## 2. Build and test

| Item | Command | Result | Evidence | Date |
| --- | --- | --- | --- | --- |
| Full build | `./kotlin build` | Pass | `Build successful`; 9 consecutive green runs. One earlier red run was an Xcode `build.db is locked` race between two concurrent builds, not a code defect | 2026-12-11 |
| Full build after W0-06…W0-08 | `./kotlin build` | Pass | `Build successful` — android, iosArm64, iosSimulatorArm64 × (main + test). Decompose 3.6.2, kotlinx.serialization and the Padauk resource all link | 2026-12-11 |
| Unit tests | `./kotlin test` | Pass | 34 passed, 0 failed, exit 0 — `RootNavigationTest` (7), `LocalizationTest` (9), `ContentSourceTest` (4, android), `PlatformCapabilitiesTest` (1 per platform). Feature logic beyond the nav shell still does not exist | 2026-12-11 |
| Content validation | `python3 tools/validate_content.py` | Pass | Exit 0 on the bundled tree (all 10 shards `INFO not delivered yet`). 29/29 self-test cases pass | 2026-12-11 |
| Output scan | `bash tools/scan_sensitive_output.sh` | Pass | Exit 0, 0 findings in app sources. 12/12 self-test cases pass | 2026-12-11 |
| Local gate | `bash tools/verify.sh` | Pass | All four rows PASS after W0-06…W0-08. `--self-tests` also green | 2026-12-11 |

## 3. Navigation and layout

| Item | Method | Result | Evidence | Date |
| --- | --- | --- | --- | --- |
| Four tabs, no gap above nav bar | Screenshot each tab | Not verified | Bar is a custom `Row` with `WindowInsets.navigationBars`; needs a device screenshot | |
| No nested `Scaffold` in tab content | Source review | Pass | Only `TabsScaffold` and `PendingScreen` call `Scaffold`; tab children are placeholders with none | 2026-12-11 |
| Pushed route back button + Android system back | Manual | Not verified | Logic covered by `RootNavigationTest`; the rendered button is not | |
| Android root back shows exit confirmation | Manual | Not verified | `RootNavigationTest.back at the root asks for confirmation…` passes; dialog rendering not observed | |
| iOS edge-swipe-back follows finger, cancels, no pop at root | Manual | Not verified | `EdgeSwipeBack` implements follow / cancel / 30% commit; never hand-tested | |
| Status bar seamless, icons readable in light and dark | Screenshot | Not verified | | |
| Keyboard does not cover input or bottom actions | Manual, search field | Not verified | | |
| No content under cutout / home indicator / nav bar | Manual, all tabs | Not verified | | |

## 4. State preservation

| Scenario | Result | Evidence |
| --- | --- | --- |
| Portrait → landscape → portrait on each tab | Not verified | |
| Window resize / split screen (Android) | Not verified | |
| Tab switch restores scroll position | Not verified | |
| Drill question survives rotation | Not verified | |
| Mock answers survive background and process death | Not verified | |
| CardReader pager page survives rotation | Not verified | |
| No duplicate effect (dialog/snackbar) after recreation | Not verified | |

## 5. Language and accessibility

| Item | Result | Evidence |
| --- | --- | --- |
| UI chrome: EN/Burmese key parity, no missing key | Pass (compile-time) | `UiStrings` is an interface with two implementations — a missing member is a compile error, not a runtime gap. `StringsCatalogTest.every string is non-blank` covers all 22 members in both catalogs | 2026-12-11 |
| Content renders in Burmese even when UI locale is English | Pass (unit) | `LocalizedTextTest` — `resolve("en")` returns `my` when `en` is null or blank | 2026-12-11 |
| No English explanation in any content field (validator language gate passes) | Not verified | Gate implemented and self-tested; no content exists to run it against | |
| A Burmese-only reader can complete: read a card, answer a drill item, follow a tracer, read a mock result | Not verified | | |
| Burmese 200% text, no clipping or `...` final state | Not verified | | |
| Screen reader labels, roles, states | Not verified | | |
| 48dp Android / 44pt iOS targets | Not verified | Tab rows use `Spacing.md` vertical padding; not measured on device | |
| WCAG AA contrast, light and dark | Not verified | Token pairs are documented as AA in `UI_CONTRACT.md` §2 but not measured | |
| Reduced motion path for tracer playback | Not verified | | |
| Timer announces politely, not every tick | Not verified | | |

## 6. Learning correctness

| Item | Result | Evidence |
| --- | --- | --- |
| Readiness formula matches `ROADMAP.md` §7 on fixtures | Not verified | |
| SRS intervals and reset behaviour | Not verified | |
| Mock blueprint counts match the declared paper | Not verified | |
| Mock scores against 60/100, per-domain breakdown correct | Not verified | |
| Every wrong answer reaches the vault with an error tag | Not verified | |
| Tracer `finalOutput` matches its last step and answer key | Not verified | |
| No content item is a copied official question | Not verified | |
| Every `explain` teaches the rule, not just the answer letter | Not verified | |

## 7. Remote config

| Case | Result | Evidence |
| --- | --- | --- |
| Valid record, news non-blank → banner shown | Not verified | |
| News null / blank / whitespace → no banner, no reserved space | Not verified | |
| Fresh `donate: false` on iOS → donation section fully hidden | Not verified | |
| `donate` missing / wrong type / string `"true"` → hidden on iOS | Not verified | |
| Android donation shown regardless of value or failure | Not verified | |
| Offline with cache → last-known-good used | Not verified | |
| Offline without cache → safe defaults, app usable | Not verified | |
| Semantic version comparison `1.10.0 > 1.9.0` | Not verified | |

## 8. Security and output

| Item | Result | Evidence |
| --- | --- | --- |
| Source scan: no direct print/log | Pass (source only) | `bash tools/scan_sensitive_output.sh` — 0 findings, 12/12 canary rules fire. Runtime capture still required |
| Android Logcat capture across launch/drill/mock/offline/resume/error | Not verified | |
| iOS console capture, same paths | Not verified | |
| Merged manifest: only launcher activity exported | Not verified | |
| Release artifact contains `AI_SECURITY_NOTICE.txt` | Not verified | |
| Error journal AEAD: tamper, wrong key, rotation | Not verified | |
| Export envelope decrypts on the support side, contains both sections | Not verified | |
| Encryption failure never falls back to plaintext | Not verified | |
| No secret in artifact strings or resources | Not verified | |
| Support report contains no device/account/network identifiers | Not verified | |

## 9. Platform compliance

| Item | Result | Evidence |
| --- | --- | --- |
| ATT is the first native prompt on a fresh install (physical device) | Not verified | |
| ATT awaited while app active; denial leaves app usable | Not verified | |
| Analytics enabled only after ATT settles | Not verified | |
| `FIREBASE_ANALYTICS_COLLECTION_ENABLED = false` in built `Info.plist` | Not verified | |
| Ads use test IDs in debug only; release fail-closed | Not verified | |
| UMP consent runs before ads init | Not verified | |
| Play in-app update: available, resume, complete, error paths | Not verified | |
| Launcher icon Light → Dark → Light on a physical launcher | Not verified | |

## 10. Performance

| Metric | Target | Measured | Result |
| --- | --- | --- | --- |
| Cold start to usable Home (offline) | < 2 s | | Not verified |
| Domain open from Learn | < 300 ms | | Not verified |
| Drill question swap | < 100 ms | | Not verified |
| Tracer step advance | < 50 ms | | Not verified |
| Mock submit to result | < 500 ms | | Not verified |
| Memory after a full mock | recorded | | Not verified |

## 11. Release blockers

List every open blocker with the exact missing input and the owner who must supply it.

| Blocker | Needs | Owner |
| --- | --- | --- |
| Firebase project not created | Explicit authorization in `PROJECT.md` | User |
| AdMob production IDs unknown | Production app + unit IDs | User |
| `apps.json` record absent | Authorization to add and deploy | User |
| Privacy policy URL unknown | URL from user | User |
| App name unconfirmed | Final name + Burmese display name | User |
| Build system decision (D-01) unconfirmed | Confirm toolchain or request Gradle migration | User |
