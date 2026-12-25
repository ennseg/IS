#!/usr/bin/env bash
set -euo pipefail
ROOT=$(cd "$(dirname "$0")/.." && pwd)
: "${JMETER_HOME:?Set JMETER_HOME to Apache JMeter 5.6.3}"
USERS=${USERS:-4}
BASE_URL=${BASE_URL:-http://localhost:8080/lr1}
OUT="$ROOT/results/run-$(date +%Y%m%d-%H%M%S)-$$"
mkdir -p "$OUT"
"$JMETER_HOME/bin/jmeter" -n -t "$ROOT/jmeter/concurrency.jmx" \
  "-Jscenario=$ROOT/jmeter/scenario.groovy" "-JbaseUrl=$BASE_URL" "-Jusers=$USERS" \
  "-Jevidence=$OUT/evidence.jsonl" -l "$OUT/samples.jtl" -j "$OUT/jmeter.log" -e -o "$OUT/dashboard"
python3 "$ROOT/jmeter/check_results.py" "$OUT/samples.jtl" "$OUT/evidence.jsonl" "$USERS"
echo "Results: $OUT"
