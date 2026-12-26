#!/usr/bin/env bash
# Run both complete JVM suites without class filters. Beauty remains isolated in
# test-fixtures/historical-app-assets; its tests are not a production APK surface.
# Each invocation is separate so one failed suite does not hide the other result.
set -euo pipefail
cd "$(dirname "$0")/.."

mkdir -p ci-logs
status=0

run_suite() {
  local task=$1
  local log=$2
  local code
  echo "=== Gradle $task ==="
  set +e
  ./gradlew "$task" --no-daemon --stacktrace --console=plain 2>&1 | tee "$log"
  code=${PIPESTATUS[0]}
  set -e
  if [ "$code" -ne 0 ]; then
    echo "Gradle $task exited with $code" >&2
    status=1
  fi
}

run_suite :vitrine-render-engine:testDebugUnitTest ci-logs/engine-tests.log
run_suite :vitrine-video-app:testDebugUnitTest ci-logs/app-tests.log

exit "$status"
