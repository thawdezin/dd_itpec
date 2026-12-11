#!/usr/bin/env bash
#
# scan_sensitive_output.sh — zero-sensitive-output source scan.
#
# Enforces the studio rule `logging-output-security.md` at source level:
#
#   bash tools/scan_sensitive_output.sh            # scan app sources
#   bash tools/scan_sensitive_output.sh --self-test  # prove each rule can fire
#   bash tools/scan_sensitive_output.sh --all      # include tools/ docs/ config
#
# Exit codes: 0 clean, 1 findings, 2 usage problem.
#
# A source scan alone never proves the release is silent — pair it with a
# device console capture (docs/VERIFICATION.md §8). This script says that out
# loud so nobody reports a source-only pass as a runtime pass.
#
# Output never echoes a matched secret-shaped value: only file, line, rule id.
set -uo pipefail

REPO_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
FINDINGS=0
SELF_TEST=0
SCAN_ALL=0
QUIET=0

for arg in "$@"; do
  case "$arg" in
    --self-test) SELF_TEST=1 ;;
    --all)       SCAN_ALL=1 ;;
    --quiet)     QUIET=1 ;;
    -h|--help)
      sed -n '2,16p' "${BASH_SOURCE[0]}" | sed 's/^# \{0,1\}//'
      exit 0
      ;;
    *)
      echo "scan_sensitive_output: unknown argument: $arg" >&2
      exit 2
      ;;
  esac
done

# ---------------------------------------------------------------------------
# Rule table
#
# Format per entry: id ;; ERE ;; include-glob ;; why
#
# `;;` is the field separator because a regex legitimately contains `|`, `:`
# and `*`. Column-anchored where it matters: a comment that mentions println is
# prose, a call is a finding.
# ---------------------------------------------------------------------------
RULES=(
  'kotlin-print;; (^|[^.[:alnum:]_])(println|print)\( ;; *.kt ;; Kotlin direct console output is never allowed in app code'
  'kotlin-trace;; printStackTrace\( ;; *.kt ;; stack traces must not be printed; map to a typed SafeErrorCode'
  'android-log;; (^|[^.[:alnum:]_])Log\.(v|d|i|w|e|wtf)\( ;; *.kt ;; Android Log.* is not allowed outside a debug-only sink'
  'android-system-out;; System\.(out|err)\. ;; *.kt ;; System.out/err bypass the logger on Android'
  'ios-nslog;; NSLog\( ;; *.kt ;; NSLog is forbidden; use the compile-time debug-only bridge'
  'ios-swift-print;; (^|[^.[:alnum:]_])(print|debugPrint|NSLog)\( ;; *.swift ;; Swift console output is release-visible'
  'logger-freeform;; AppLog\.(debug|info|warn|error)\([[:space:]]*" ;; *.kt ;; AppLog takes a typed SafeDiagnostic, never a free-form string'
  'object-interpolation;; "[^"]*[$][a-zA-Z_]*(user|token|request|response|password|secret|email|phone|payload|header) ;; *.kt ;; do not interpolate a sensitive object into a string'
  'ktor-body-logging;; level[[:space:]]*=[[:space:]]*Level\.(BODY|HEADERS|ALL) ;; *.kt ;; Ktor logging must never log bodies or headers'
  'sensitive-key-name;; ([Aa]pi[_-]?[Kk]ey|[Ss]ecret|[Pp]assword|[Pp]assphrase|[Aa]ccess[_-]?[Tt]oken|[Rr]efresh[_-]?[Tt]oken|[Pp]rivate[_-]?[Kk]ey)[[:space:]]*[:=][[:space:]]*"[^"]{8,}" ;; *.kt ;; a credential-shaped literal appears in source'
)

# Files allowed to contain a pattern above for a documented reason. Keep this
# list short and specific: a broad exclusion defeats the scan.
ALLOWLIST_PATHS=(
  'shared/src/com/thawdezin/itpec/core/logging/'
)

SCAN_TMP=""
cleanup_tmp() {
  [ -n "$SCAN_TMP" ] && [ -d "$SCAN_TMP" ] && rm -rf "$SCAN_TMP"
  return 0
}
trap cleanup_tmp EXIT

fail_usage() {
  echo "scan_sensitive_output: $1" >&2
  exit 2
}

# Source scope: app code only. Tools, docs, tests and build output are not
# shipped in the artifact, so a finding there is reported but weighted lower.
collect_targets() {
  if [ "$SCAN_ALL" -eq 1 ]; then
    printf '%s\n' "$REPO_ROOT"
  else
    printf '%s\n' "$REPO_ROOT/shared" "$REPO_ROOT/androidApp" "$REPO_ROOT/iosApp"
  fi
}

is_allowlisted() {
  local file="$1"
  local entry
  for entry in "${ALLOWLIST_PATHS[@]}"; do
    case "$file" in
      *"$entry"*) return 0 ;;
    esac
  done
  return 1
}

# scan_file FILE — prints findings for one file. Returns 1 if anything matched.
scan_file() {
  local file="$1"
  local matched=0
  local spec id pattern include why
  for spec in "${RULES[@]}"; do
    id="${spec%%;;*}"
    spec="${spec#*;;}"
    pattern="${spec%%;;*}"
    spec="${spec#*;;}"
    include="${spec%%;;*}"
    why="${spec#*;;}"
    # Trim the single cosmetic space after each separator.
    id="${id#"${id%%[![:space:]]*}"}"; id="${id%"${id##*[![:space:]]}"}"
    pattern="${pattern#"${pattern%%[![:space:]]*}"}"; pattern="${pattern%"${pattern##*[![:space:]]}"}"
    include="${include#"${include%%[![:space:]]*}"}"; include="${include%"${include##*[![:space:]]}"}"
    why="${why#"${why%%[![:space:]]*}"}"; why="${why%"${why##*[![:space:]]}"}"
    case "$file" in
      ${include}) ;;
      *) continue ;;
    esac
    # grep -n gives line numbers; -E is extended regex; -I skips binaries.
    while IFS=: read -r lineno rest; do
      [ -z "${lineno:-}" ] && continue
      # An explicit, reviewed suppression marker is honoured.
      case "$rest" in
        *'//no-log-violation'*|*'#no-log-violation'*) continue ;;
      esac
      if [ "$QUIET" -eq 0 ]; then
        printf 'FINDING  [%s]  %s:%s  — %s\n' \
          "$id" "${file#"$REPO_ROOT"/}" "$lineno" "$why"
      fi
      matched=1
      FINDINGS=$((FINDINGS + 1))
    done < <(grep -nEI -- "$pattern" "$file" 2>/dev/null || true)
  done
  return $matched
}

run_scan() {
  local root="$1"
  local file list status=0
  list="$(mktemp)"
  # Only source we own. Skip build output, generated caches and the archived
  # tooling so the scan stays fast and false-positive free.
  find "$root" \
    \( -path '*/build/*' -o -path '*/.kotlin/*' -o -path '*/build' \
       -o -path '*/.git/*' -o -path '*/DerivedData/*' -o -path '*/.gradle/*' \) -prune -o \
    -type f \( -name '*.kt' -o -name '*.kts' -o -name '*.swift' \) -print \
    >"$list" 2>/dev/null

  while IFS= read -r file; do
    [ -z "$file" ] && continue
    if is_allowlisted "$file"; then
      continue
    fi
    if ! scan_file "$file"; then
      status=1
    fi
  done <"$list"
  rm -f "$list"
  return $status
}

# ---------------------------------------------------------------------------
# Self-test: plant one canary per rule in a temp tree and require a hit.
# This is the evidence that "the scanner flags a planted println" is true.
# ---------------------------------------------------------------------------
self_test() {
  local status=0 failures=0 passes=0 name spec id path body out
  local fixture
  SCAN_TMP="$(mktemp -d)"
  local tmp="$SCAN_TMP"
  mkdir -p "$tmp/shared"

  # Canary fixtures. Every value here is obviously fake and non-secret.
  declare -a CASES=(
    'planted println|kotlin-print|shared/A.kt|fun a() { println("canary") }'
    'planted printStackTrace|kotlin-trace|shared/B.kt|fun b(t: Throwable) { t.printStackTrace() }'
    'planted Log.d|android-log|shared/C.kt|fun c() { Log.d("tag", "canary") }'
    'planted System.out|android-system-out|shared/D.kt|fun d() { System.out.println("canary") }'
    'planted NSLog|ios-nslog|shared/E.kt|fun e() { NSLog("canary") }'
    'planted swift print|ios-swift-print|shared/F.swift|print("canary")'
    'free-form logger call|logger-freeform|shared/G.kt|fun g() { AppLog.debug("free text here") }'
    'sensitive interpolation|object-interpolation|shared/H.kt|fun h() { val s = "user=$userToken" }'
    'ktor body logging|ktor-body-logging|shared/I.kt|val c = { level = Level.BODY }'
    'credential-shaped literal|sensitive-key-name|shared/J.kt|val apiKey = "canary-not-a-real-credential"'
  )

  for spec in "${CASES[@]}"; do
    IFS='|' read -r name id path body <<<"$spec"
    rm -rf "$tmp/shared"
    mkdir -p "$tmp/shared"
    printf '%s\n' "$body" >"$tmp/$path"
    out="$(quiet_run_scan "$tmp")"
    if [ -n "$out" ]; then
      passes=$((passes + 1))
      printf 'PASS  %s\n' "$name"
    else
      failures=$((failures + 1))
      printf 'FAIL  %s  — rule %s did not fire\n' "$name" "$id"
    fi
  done

  # A clean file must produce nothing: a scanner that always fires is useless.
  rm -rf "$tmp/shared"
  mkdir -p "$tmp/shared"
  cat >"$tmp/shared/Clean.kt" <<'KT'
package canary
// This file intentionally contains no output call.
fun clean(): Int = 42
KT
  out="$(quiet_run_scan "$tmp")"
  if [ -z "$out" ]; then
    passes=$((passes + 1))
    printf 'PASS  %s\n' "clean file produces no finding"
  else
    failures=$((failures + 1))
    printf 'FAIL  %s\n' "clean file produced a false positive"
  fi

  # A documented allow-marker must suppress the finding.
  rm -rf "$tmp/shared"
  mkdir -p "$tmp/shared"
  printf '%s\n' 'fun m() { println("canary") } //no-log-violation: reviewed' >"$tmp/shared/Marked.kt"
  out="$(quiet_run_scan "$tmp")"
  if [ -z "$out" ]; then
    passes=$((passes + 1))
    printf 'PASS  %s\n' "reviewed allow-marker suppresses a finding"
  else
    failures=$((failures + 1))
    printf 'FAIL  %s\n' "allow-marker was ignored"
  fi

  echo
  echo "self-test: $passes/$((passes + failures)) cases passed"
  [ "$failures" -eq 0 ] || status=1
  return $status
}

# Runs the scan, resets state, echoes findings only.
quiet_run_scan() {
  local root="$1" saved_findings="$FINDINGS" saved_quiet="$QUIET" out
  QUIET=0
  FINDINGS=0
  out="$(run_scan "$root" 2>&1)"
  FINDINGS="$saved_findings"
  QUIET="$saved_quiet"
  printf '%s' "$out"
}

main() {
  if [ ! -d "$REPO_ROOT/shared" ]; then
    fail_usage "expected app sources under $REPO_ROOT/shared"
  fi

  if [ "$SELF_TEST" -eq 1 ]; then
    self_test
    return $?
  fi

  echo "zero-sensitive-output source scan"
  echo "scope: $([ "$SCAN_ALL" -eq 1 ] && echo 'whole repo' || echo 'app sources only')"
  local root
  while IFS= read -r root; do
    run_scan "$root" || true
  done < <(collect_targets)

  echo
  if [ "$FINDINGS" -gt 0 ]; then
    echo "result: FAIL — $FINDINGS finding(s)"
    echo "Remove the call. Diagnostics go through the A1 typed logger, and a"
    echo "release sink is a compile-time no-op (logging-output-security.md)."
    echo
    echo "A source scan is not a release gate on its own. Capture the app"
    echo "console on a device before claiming zero output (VERIFICATION.md §8)."
    return 1
  fi

  echo "result: PASS — no direct print/log call in app sources"
  echo "Still required for release: device console capture, Android Logcat and"
  echo "iOS console, across launch/drill/mock/offline/resume/error paths."
  return 0
}

main
