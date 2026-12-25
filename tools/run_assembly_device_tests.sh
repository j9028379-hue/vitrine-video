#!/usr/bin/env bash
# Install the exact APK of the build job and run its device tests. No second build.
# They load the 11 templates, open the application, follow Commerce to
# « Écoute bien », and render 12 engine variances from four fixture takes
# (EngineProofInstrumentedTest). They prove neither the camera nor a merchant's own takes.
set -euo pipefail
delivery=$1
report=$2
package=com.vitrinevideo.app.founderqa
mkdir -p "$report"

# GitHub workflow commands must escape percent and carriage returns. Each line is
# emitted separately so a long logcat cannot hide the actual exception behind a
# truncated annotation.
emit_annotation() {
  local title=$1
  local safe
  # GitHub Actions keeps only 10 error annotations per step. Send one message
  # per report instead of one annotation per line, escaping newlines for the
  # workflow command parser.
  safe=$(sed -e 's/%/%25/g' -e 's/\r//g' -e ':a' -e 'N' -e '$!ba' -e 's/\n/%0A/g')
  [ -n "$safe" ] || return 0
  printf '::error title=%s::%s\n' "$title" "$safe"
}

# The emulator action can terminate as soon as this script returns. Collect the
# evidence before returning, including when `am instrument` dies with 255. In
# particular, do not let `set -e` skip logcat or the private WebView failure file.
collect_diagnostics() {
  local status=$?
  local name remote destination
  trap - EXIT
  set +e
  echo "Collecting Android diagnostics (exit=$status)" >&2
  adb devices -l > "$report/adb-devices.txt" 2>&1
  if ! adb logcat -b all -d -v threadtime > "$report/logcat.txt" 2>&1; then
    adb logcat -d -v threadtime > "$report/logcat.txt" 2>&1
  fi
  adb pull "/sdcard/Android/data/$package/files/engine-proof" "$report/engine-proof" || true
  # Compare UiAutomation with the shell's independent SurfaceFlinger capture and
  # preserve the window/compositor state at the failure point.
  timeout 30 adb exec-out screencap -p > "$report/screencap.png" 2> "$report/screencap-error.txt" || true
  if [ -s "$report/screencap.png" ]; then
    printf 'screencap_bytes=%s\n' "$(wc -c < "$report/screencap.png")" > "$report/screencap-status.txt"
  else
    printf 'screencap_bytes=0\n' > "$report/screencap-status.txt"
  fi
  timeout 30 adb shell dumpsys window > "$report/window.txt" 2>&1 || true
  timeout 30 adb shell dumpsys SurfaceFlinger > "$report/surfaceflinger.txt" 2>&1 || true

  # The Lot 17 test writes its stack trace and checkpoints in the app-private
  # cache. `adb pull` cannot read that cache; `run-as` can export just these
  # diagnostic files without changing the application or its fixtures.
  for name in failure.txt progress.log index.json; do
    remote="cache/v5-lot17-phase1/captures/$name"
    destination="$report/$name"
    if adb shell run-as "$package" test -f "$remote" >/dev/null 2>&1; then
      if ! adb exec-out run-as "$package" cat "$remote" > "$destination" 2>> "$report/diagnostics-errors.log"; then
        adb shell run-as "$package" cat "$remote" > "$destination" 2>> "$report/diagnostics-errors.log" || true
      fi
    fi
  done

  if [ "$status" -ne 0 ]; then
    if [ -s "$report/logcat.txt" ]; then
      # Keep the most relevant crash lines and a raw tail in bounded annotations.
      # A native WebView crash can be visible only as DEBUG/signal/backtrace,
      # without a Java FATAL EXCEPTION line.
      python3 - "$report/logcat.txt" <<'PY'
import re
import sys
from pathlib import Path

lines = Path(sys.argv[1]).read_text(errors="replace").splitlines()
pattern = re.compile(
    r"FATAL EXCEPTION|AndroidRuntime|DEBUG|signal|backtrace|native crash|"
    r"Process crashed|RenderProcessGone|Render process gone|Vitrine|WebView|"
    r"chromium|SIG(SEGV|ABRT)|ScreenCapture|SurfaceFlinger|RanchuHwc|"
    r"screenshot|captureDisplay|presentDisplay|ColorBuffer|texture|"
    r"EGL.*(error|fail)|glBind|GL_"
)
# SurfaceFlinger timeouts are the evidence we need for a null screenshot. Keep
# both ends of the relevant lines ahead of generic EGL/network noise. The full
# logcat remains in device-report/logcat.txt; this preview has four annotations
# maximum so the screencap result is not lost to GitHub's ten-error limit.
critical = [line for line in lines if pattern.search(line)]
selected = critical[:6] + critical[-6:]
if lines:
    selected += ["--- raw logcat tail ---"] + lines[-6:]
selected = [line[:300] for line in dict.fromkeys(selected)]
text = "\n".join(selected)
for offset in range(0, len(text), 1500):
    chunk = text[offset:offset + 1500]
    safe = chunk.replace("%", "%25").replace("\r", "").replace("\n", "%0A")
    print(f"::error title=Android logcat context {offset // 1500 + 1}::{safe}")
PY
    fi
    if [ -s "$report/failure.txt" ]; then
      { head -n 6 "$report/failure.txt"; echo '--- failure tail ---'; tail -n 6 "$report/failure.txt"; } \
        | emit_annotation 'Android failure.txt'
    fi
    if [ -s "$report/progress.log" ]; then
      tail -n 12 "$report/progress.log" | emit_annotation 'Android progress.log'
    fi
    if [ -s "$report/screencap-status.txt" ]; then
      emit_annotation 'Android screencap status' < "$report/screencap-status.txt"
    fi
    if [ -s "$report/screencap-error.txt" ]; then
      { head -n 4 "$report/screencap-error.txt"; echo '--- screencap error tail ---'; tail -n 4 "$report/screencap-error.txt"; } \
        | emit_annotation 'Android screencap error'
    fi
  fi
  exit "$status"
}
trap collect_diagnostics EXIT

adb install -r "$delivery/VitrineVideo-test.apk"
adb install -r "$delivery/VitrineVideo-device-tests.apk"
adb logcat -c || true
set +e
adb shell am instrument -w -r \
  -e class com.vitrinevideo.app.ShippedTemplatesInstrumentedTest,com.vitrinevideo.app.V5Lot17Phase1InstrumentedTest,com.vitrinevideo.app.EngineProofInstrumentedTest \
  com.vitrinevideo.app.founderqa.test/androidx.test.runner.AndroidJUnitRunner 2>&1 | tee "$report/result.txt"
instrumentation_status=${PIPESTATUS[0]}
set -e
if [ "$instrumentation_status" -ne 0 ]; then
  exit "$instrumentation_status"
fi
# `am instrument` ends with 0 even when a test fails.
if ! grep -Eq '^OK \([1-9][0-9]* tests?\)' "$report/result.txt"; then
  echo 'Instrumentation did not report a successful test run' >&2
  exit 1
fi
