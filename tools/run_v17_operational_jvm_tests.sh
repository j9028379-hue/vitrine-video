#!/usr/bin/env bash
# Mandatory host-side JVM gate for the delivered V17/eight-pack surface.
# The archived BeautyT1ContractTest is a historical fixture diagnostic and is
# deliberately not part of this operational gate. It is not skipped silently:
# see docs/engineering/V17_TEST_SURFACES.md for its separate manual command.
set -euo pipefail
cd "$(dirname "$0")/.."

engine_tests=()
while IFS= read -r class_name; do
  engine_tests+=(--tests "com.vitrinevideo.engine.${class_name}")
done < <(
  find vitrine-render-engine/src/test/kotlin/com/vitrinevideo/engine \
    -maxdepth 1 -name '*Test.kt' -printf '%f\n' \
    | sed 's/\.kt$//' \
    | grep -v '^BeautyT1ContractTest$' \
    | sort
)
if [ "${#engine_tests[@]}" -eq 0 ]; then
  echo 'No operational engine tests found' >&2
  exit 1
fi

./gradlew :vitrine-render-engine:testDebugUnitTest \
  "${engine_tests[@]}" --no-daemon --stacktrace --console=plain

# The old application UI tests target the retired monolithic mockup and are
# historical diagnostics, not proof of DeliveryMainActivity. Keep the operational
# application gate on the new delivery-scope contract and the pure mapper test.
./gradlew :vitrine-video-app:testDebugUnitTest \
  --tests 'com.vitrinevideo.delivery.DeliveryBaselineOperationalTest' \
  --tests 'com.vitrinevideo.app.T4ResponseContractTest' \
  --no-daemon --stacktrace --console=plain
