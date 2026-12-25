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
  local line safe
  while IFS= read -r line; do
    [ -n "$line" ] || continue
    safe=$(printf '%s' "$line" | sed 's/%/%25/g; s/\r//g')
    printf '::error title=%s::%s\n' "$title" "$safe"
  done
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
      grep -E 'FATAL EXCEPTION|AndroidRuntime|VitrineAssetWeb|VitrineUiCheckpoint|chromium|SIG(SEGV|ABRT)|WebView|Render process gone|Process crashed|INSTRUMENTATION_CODE|FAILURES' \
        "$report/logcat.txt" | tail -n 60 | emit_annotation 'Android logcat'
    fi
    for name in failure.txt progress.log; do
      if [ -s "$report/$name" ]; then
        tail -n 80 "$report/$name" | emit_annotation "Android $name"
      fi
    done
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
