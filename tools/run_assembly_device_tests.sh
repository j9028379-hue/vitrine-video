#!/usr/bin/env bash
# Install the exact APK of the build job and run its device tests. No second build.
# They load the 11 templates, open the application, follow Commerce to
# « Écoute bien », and render 12 engine variances from four fixture takes
# (EngineProofInstrumentedTest). They prove neither the camera nor a merchant's own takes.
set -euo pipefail
delivery=$1
report=$2
mkdir -p "$report"
adb install -r "$delivery/VitrineVideo-test.apk"
adb install -r "$delivery/VitrineVideo-device-tests.apk"
adb logcat -c || true
adb shell am instrument -w -r \
  -e class com.vitrinevideo.app.ShippedTemplatesInstrumentedTest,com.vitrinevideo.app.V5Lot17Phase1InstrumentedTest,com.vitrinevideo.app.EngineProofInstrumentedTest \
  com.vitrinevideo.app.founderqa.test/androidx.test.runner.AndroidJUnitRunner | tee "$report/result.txt"
adb logcat -d -v threadtime > "$report/logcat.txt" || true
# The 12 rendered variances (founder proof): Film.mp4 + rotation.json + manifest.json per run.
adb pull /sdcard/Android/data/com.vitrinevideo.app.founderqa/files/engine-proof "$report/engine-proof" || true
# `am instrument` ends with 0 even when a test fails.
grep -Eq '^OK \([1-9][0-9]* tests?\)' "$report/result.txt"
