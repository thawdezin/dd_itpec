#!/usr/bin/env bash
#
# verify.sh — the full local gate for DDITPEC.
#
#   bash tools/verify.sh              # build + tests + content + output scan
#   bash tools/verify.sh --fast       # skip the build (sources unchanged)
#   bash tools/verify.sh --content    # content validation only
#   bash tools/verify.sh --self-tests # prove the checkers can fail
#
# Exit codes: 0 all gates passed, 1 a gate failed, 2 usage or missing script.
#
# Every gate prints PASS / FAIL / SKIP with the exact command, so a handoff can
# copy the output. SKIP is never "done": an unrun gate is `Not verified`.
set -uo pipefail

REPO_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$REPO_ROOT" || exit 2

FAST=0
CONTENT_ONLY=0
SELF_TESTS=0

for arg in "$@"; do
  case "$arg" in
    --fast)       FAST=1 ;;
    --content)    CONTENT_ONLY=1 ;;
    --self-tests) SELF_TESTS=1 ;;
    -h|--help)
      sed -n '2,12p' "${BASH_SOURCE[0]}" | sed 's/^# \{0,1\}//'
      exit 0
      ;;
    *)
      echo "verify: unknown argument: $arg" >&2
      exit 2
      ;;
  esac
done

# Bash 3.2 (macOS default) has no associative arrays, so results are kept as
# parallel simple arrays.
GATE_NAMES=()
GATE_RESULTS=()
GATE_NOTES=()
FAILED=0

record() {
  GATE_NAMES+=("$1")
  GATE_RESULTS+=("$2")
  GATE_NOTES+=("${3:-}")
  [ "$2" = "FAIL" ] && FAILED=1
  printf '%-6s %-34s %s\n' "$2" "$1" "${3:-}"
  return 0
}

run_gate() {
  local name="$1" note="$2"
  shift 2
  local log
  log="$(mktemp)"
  if "$@" >"$log" 2>&1; then
    record "$name" "PASS" "$note"
    rm -f "$log"
    return 0
  fi
  if grep -q 'database is locked' "$log"; then
    # Environment race, not a code defect. Say so instead of crying red.
    record "$name" "FAIL" "$note — xcodebuild database is locked by a concurrent build"
    echo
    echo "--- $name: xcodebuild build database was locked ---"
    echo "This is two builds sharing one derivedData directory, not a code error."
    echo "A hardened retry was NOT applied automatically; re-run once the other"
    echo "build finishes. Until then this row is 'Not verified', not passed."
    echo "--- end $name ---"
    echo
    rm -f "$log"
    return 0
  fi
  record "$name" "FAIL" "$note"
  echo
  echo "--- $name: last 30 lines ---"
  tail -30 "$log"
  echo "--- end $name ---"
  echo
  rm -f "$log"
  return 0
}

echo "DDITPEC local gate"
echo "repo:     $REPO_ROOT"
echo "stage:    $([ "$CONTENT_ONLY" -eq 1 ] && echo 'content only' || echo 'full')"
echo

# ---------------------------------------------------------------------------
# 0. One gate at a time.
#
# `./kotlin build` runs the two iOS targets through xcodebuild against a shared
# derivedData directory. Two concurrent builds make Xcode report
# "accessing build database ... database is locked", which looks like a red
# build but is an environment race. Refuse to start instead of reporting a
# false failure; the caller retries once the other run has finished.
# ---------------------------------------------------------------------------
LOCK_DIR="$REPO_ROOT/build/.verify.lock"
if [ "$CONTENT_ONLY" -eq 0 ] && [ "$FAST" -eq 0 ]; then
  if ! mkdir "$LOCK_DIR" 2>/dev/null; then
    owner="$(cat "$LOCK_DIR/pid" 2>/dev/null || true)"
    echo "verify: another gate is running${owner:+ (pid $owner)}." >&2
    echo "verify: wait for it, or remove $LOCK_DIR if it is stale." >&2
    exit 2
  fi
  printf '%s\n' "$$" >"$LOCK_DIR/pid"
  # shellcheck disable=SC2064
  trap "rm -rf '$LOCK_DIR'" EXIT INT TERM
fi

# ---------------------------------------------------------------------------
# 1. Required scripts exist. A missing script is a W0 defect, not a skip.
# ---------------------------------------------------------------------------
for required in tools/validate_content.py tools/scan_sensitive_output.sh; do
  if [ ! -f "$REPO_ROOT/$required" ]; then
    record "script present" "FAIL" "$required is missing"
  fi
done

# ---------------------------------------------------------------------------
# 2. Checker self-tests. Run before the real gate so a broken checker cannot
#    hand out a false PASS.
# ---------------------------------------------------------------------------
if [ "$SELF_TESTS" -eq 1 ]; then
  run_gate "validator self-test" "every content rule can fire" \
    python3 tools/validate_content.py --self-test
  run_gate "output-scan self-test" "every output rule can fire" \
    bash tools/scan_sensitive_output.sh --self-test
fi

# ---------------------------------------------------------------------------
# 3. Content contract.
# ---------------------------------------------------------------------------
run_gate "content validation" "docs/CONTENT_SCHEMA.md §11" \
  python3 tools/validate_content.py

# ---------------------------------------------------------------------------
# 4. Zero-sensitive-output source scan.
# ---------------------------------------------------------------------------
run_gate "zero-output source scan" "logging-output-security.md" \
  bash tools/scan_sensitive_output.sh

if [ "$CONTENT_ONLY" -eq 1 ]; then
  echo
  echo "content-only run: build and tests were not executed."
  [ "$FAILED" -eq 0 ] && exit 0 || exit 1
fi

# ---------------------------------------------------------------------------
# 5. Build and tests, unless --fast was given.
# ---------------------------------------------------------------------------
if [ "$FAST" -eq 1 ]; then
  record "full build (./kotlin build)" "SKIP" "--fast: Not verified, not passed"
  record "unit tests (./kotlin test)" "SKIP" "--fast: Not verified, not passed"
else
  if [ ! -x "$REPO_ROOT/kotlin" ]; then
    record "full build (./kotlin build)" "FAIL" "wrapper ./kotlin is missing or not executable"
  else
    run_gate "full build (./kotlin build)" "android + ios" ./kotlin build
    run_gate "unit tests (./kotlin test)" "all modules" ./kotlin test
  fi
fi

# ---------------------------------------------------------------------------
# Summary
# ---------------------------------------------------------------------------
echo
echo "summary"
i=0
while [ "$i" -lt "${#GATE_NAMES[@]}" ]; do
  printf '  %-6s %s\n' "${GATE_RESULTS[$i]}" "${GATE_NAMES[$i]}"
  i=$((i + 1))
done

echo
if [ "$FAILED" -ne 0 ]; then
  echo "gate: FAIL — fix the failing row before handing off."
  echo "A task is not done while any gate is red (AGENTS.md §4.6)."
  exit 1
fi

SKIPPED=0
i=0
while [ "$i" -lt "${#GATE_RESULTS[@]}" ]; do
  [ "${GATE_RESULTS[$i]}" = "SKIP" ] && SKIPPED=1
  i=$((i + 1))
done

if [ "$SKIPPED" -ne 0 ]; then
  echo "gate: PASS with skipped rows — record them as 'Not verified', never as passed."
  exit 0
fi

echo "gate: PASS — all rows verified in this run."
echo "Still manual: device console capture, safe areas, ATT ordering, state"
echo "preservation, accessibility. See docs/VERIFICATION.md."
exit 0
