#!/usr/bin/env bash
# Install the exact APK of the build job and run its device tests. No second build.
# They load the 11 templates, open the application and follow Commerce to
# « Écoute bien ». They prove neither the camera nor a rendered video.
set -euo pipefail
delivery=$1
report=$2
mkdir -p "$report"
adb install -r "$delivery/VitrineVideo-test.apk"
adb install -r "$delivery/VitrineVideo-device-tests.apk"
adb logcat -c || true
adb shell am instrument -w -r \
  -e class com.vitrinevideo.app.ShippedTemplatesInstrumentedTest,com.vitrinevideo.app.V5Lot17Phase1InstrumentedTest \
  com.vitrinevideo.app.founderqa.test/androidx.test.runner.AndroidJUnitRunner | tee "$report/result.txt"
adb logcat -d -v threadtime > "$report/logcat.txt" || true
# `am instrument` ends with 0 even when a test fails.
grep -Eq '^OK \([1-9][0-9]* tests?\)' "$report/result.txt"
