#!/usr/bin/env bash
set -euo pipefail

HERE="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
JAVA_BIN="${JAVA:-java}"
JAVAC_BIN="${JAVAC:-javac}"
REPEATS="${REPEATS:-7}"
WARMUP_MS="${WARMUP_MS:-1000}"
MEASURE_MS="${MEASURE_MS:-2000}"

if ! [[ "$REPEATS" =~ ^[1-9][0-9]*$ && "$WARMUP_MS" =~ ^[0-9]+$ && "$MEASURE_MS" =~ ^[1-9][0-9]*$ ]]; then
    echo "REPEATS must be positive; WARMUP_MS non-negative; MEASURE_MS positive" >&2
    exit 2
fi

TMP_DIR="$(mktemp -d)"
trap 'rm -rf "$TMP_DIR"' EXIT
"$JAVAC_BIN" -d "$TMP_DIR" "$HERE/JavauModeBenchmark.java"

jit_rates=()
interpreter_rates=()
run_benchmark() {
    local mode="$1"
    local rate
    local -a mode_flags=()
    if [[ "$mode" == "interpreter" ]]; then
        mode_flags=(-Xjavau)
    fi
    local output
    output="$("$JAVA_BIN" -Xms256m -Xmx256m "${mode_flags[@]}" \
        -cp "$TMP_DIR" JavauModeBenchmark "$WARMUP_MS" "$MEASURE_MS")"
    printf '\n[%s]\n%s\n' "$mode" "$output"
    rate="$(sed -n 's/.*opsPerSecond=\([0-9.]*\).*/\1/p' <<<"$output" | tail -1)"
    if [[ -z "$rate" ]]; then
        echo "Could not parse opsPerSecond from benchmark output" >&2
        exit 1
    fi
    if [[ "$mode" == "jit" ]]; then
        jit_rates+=("$rate")
    else
        interpreter_rates+=("$rate")
    fi
}

for ((run = 1; run <= REPEATS; run++)); do
    echo "=== paired run $run/$REPEATS ==="
    if ((run % 2 == 1)); then
        run_benchmark jit
        run_benchmark interpreter
    else
        run_benchmark interpreter
        run_benchmark jit
    fi
done

jit_csv="$(IFS=,; echo "${jit_rates[*]}")"
interpreter_csv="$(IFS=,; echo "${interpreter_rates[*]}")"
python3 - "$jit_csv" "$interpreter_csv" <<'PY'
import statistics
import sys

jit = [float(value) for value in sys.argv[1].split(",")]
interpreter = [float(value) for value in sys.argv[2].split(",")]

def summary(label, values):
    print(f"{label}: median={statistics.median(values):,.2f} ops/s; "
          f"min={min(values):,.2f}; max={max(values):,.2f}; n={len(values)}")

summary("normal JIT", jit)
summary("-Xjavau interpreter", interpreter)
print(f"interpreter/JIT median ratio: "
      f"{statistics.median(interpreter) / statistics.median(jit):.3f}")
print("This microbenchmark compares execution modes of this same build; it is not a game benchmark or a comparison against another JDK.")
PY
