#!/usr/bin/env bash
set -eo pipefail

# Locate repository from the script directory.
GITROOT="$(git -C "$(dirname "${BASH_SOURCE[0]}")" rev-parse --show-toplevel)/bpmn2hyperledgersc-v2.2.1"
echo "$GITROOT"
cd "$GITROOT/hyperledgerfabric/fabric-samples/test-network"

export PATH="${PWD}/../bin:$PATH"
export FABRIC_CFG_PATH="${PWD}/../config"
source ./scripts/envVar.sh
setGlobals 1

CHAINCODE_NAME="ar009"
PROCESS_ID="${PROCESS_ID:-${CHAINCODE_NAME}_concurrent_$(date +%s%N)}"

# Keep interpolated JSON arguments safe.
if [[ ! "$PROCESS_ID" =~ ^[A-Za-z0-9_.-]+$ ]]; then
  echo "Invalid PROCESS_ID" >&2
  exit 1
fi

invoke_submit() {
  local payload="$1"
  peer chaincode invoke \
    -o localhost:7050 \
    --ordererTLSHostnameOverride orderer.example.com \
    --tls \
    --cafile "$ORDERER_CA" \
    --waitForEvent \
    --waitForEventTimeout 30s \
    -C mychannel \
    -n "$CHAINCODE_NAME" \
    --peerAddresses localhost:7051 \
    --tlsRootCertFiles "$PEER0_ORG1_CA" \
    --peerAddresses localhost:9051 \
    --tlsRootCertFiles "$PEER0_ORG2_CA" \
    -c "$payload"
}

query_state() {
  peer chaincode query \
    -C mychannel \
    -n "$CHAINCODE_NAME" \
    -c '{"function":"ReadProcess","Args":["'"$PROCESS_ID"'"]}'
}

query_is_at_end() {
  peer chaincode query \
    -C mychannel \
    -n "$CHAINCODE_NAME" \
    -c '{"function":"IsAtEnd","Args":["'"$PROCESS_ID"'"]}'
}

# Verify the exact set of enabled activities (order independent).
assert_enabled() {
  local actual
  actual="$(peer chaincode query -C mychannel -n "$CHAINCODE_NAME" \
    -c '{"function":"GetEnabledActivities","Args":["'"$PROCESS_ID"'"]}')"
  python3 -c 'import json, sys
actual = json.loads(sys.argv[1])
expected = sys.argv[2:]
if not isinstance(actual, list) or sorted(actual) != sorted(expected):
    sys.exit(f"FAIL: expected enabled {expected}, got {actual}")
print(f"PASS: enabled activities = {actual}")' "$actual" "$@"
}

command -v python3 >/dev/null || { echo "Python 3 is required." >&2; exit 1; }

echo "== verify concurrent path for $PROCESS_ID =="

# StartEvent_1 -> TN01.
invoke_submit '{"function":"CreateProcess","Args":["'"$PROCESS_ID"'"]}'
assert_enabled TN01
query_state

# TN01 -> GW01 -> Flow_C02 -> GWE03 (AND split).
invoke_submit '{"function":"CompleteActivity","Args":["'"$PROCESS_ID"'","TN01","{\"isLarger\":false,\"isSmaller\":true,\"isYes\":true}"]}'
assert_enabled TN03 TN06 TN07
query_state

# Submit all three branch completions concurrently against the same instance.
# A file barrier ensures all workers are ready before any invoke starts.
LOG_DIR="${LOG_DIR:-$GITROOT/hyperledgerfabric/concurrent-logs/$PROCESS_ID}"
mkdir -p "$LOG_DIR"
LOG_DIR="$(cd "$LOG_DIR" && pwd)"
WORK_DIR="$(mktemp -d "$LOG_DIR/run.XXXXXX")"
echo "Concurrent invocation logs: $WORK_DIR"
TASKS=(TN03 TN06 TN07)
declare -A PIDS RESULTS

complete_task() {
  local task="$1"
  invoke_submit '{"function":"CompleteActivity","Args":["'"$PROCESS_ID"'","'"$task"'","{}"]}'
}

for task in "${TASKS[@]}"; do
  (
    touch "$WORK_DIR/$task.ready"
    while [[ ! -f "$WORK_DIR/start" ]]; do sleep 0.02; done
    echo "START $task $(date -u +%FT%T.%NZ)"
    if complete_task "$task"; then rc=0; else rc=$?; fi
    echo "FINISH $task $(date -u +%FT%T.%NZ) rc=$rc"
    exit "$rc"
  ) > "$WORK_DIR/$task.initial.log" 2>&1 &
  PIDS[$task]=$!
done

# Bound the barrier wait so a failed worker cannot hang the test.
for ((i=0; i<500; i++)); do
  if [[ -f "$WORK_DIR/TN03.ready" && -f "$WORK_DIR/TN06.ready" && -f "$WORK_DIR/TN07.ready" ]]; then break; fi
  sleep 0.02
done
if [[ ! -f "$WORK_DIR/TN03.ready" || ! -f "$WORK_DIR/TN06.ready" || ! -f "$WORK_DIR/TN07.ready" ]]; then
  kill "${PIDS[@]}" 2>/dev/null || true
  echo "FAIL: workers did not reach the start barrier." >&2
  exit 1
fi
echo "== release concurrent workers == $(date -u +%FT%T.%NZ)"
touch "$WORK_DIR/start"

for task in "${TASKS[@]}"; do
  if wait "${PIDS[$task]}"; then RESULTS[$task]=0; else RESULTS[$task]=$?; fi
  echo "== $task initial submission: rc=${RESULTS[$task]} =="
  cat "$WORK_DIR/$task.initial.log"
done

# Only confirmed MVCC-invalid transactions are eligible for retry.
# Other failures (including ambiguous timeouts) invalidate the experiment.
PENDING=()
COMMITTED=0
for task in "${TASKS[@]}"; do
  if grep -q 'MVCC_READ_CONFLICT' "$WORK_DIR/$task.initial.log"; then
    if [[ ${RESULTS[$task]} -eq 0 ]]; then
      echo "FAIL: inconsistent CLI result for $task" >&2; exit 1
    fi
    PENDING+=("$task")
    echo "OBSERVED: $task MVCC_READ_CONFLICT"
  elif [[ ${RESULTS[$task]} -eq 0 ]]; then
    COMMITTED=$((COMMITTED + 1))
  else
    echo "FAIL: $task failed for a reason other than confirmed MVCC conflict." >&2
    exit 1
  fi
done
if (( COMMITTED == 0 )); then
  echo "FAIL: no initial branch completion succeeded." >&2; exit 1
fi

echo "Initial successful submissions: $COMMITTED"
echo "Initial MVCC conflicts: ${#PENDING[@]}"
if (( ${#PENDING[@]} == 0 )); then
  echo "NOTE: concurrent submission succeeded without observed MVCC conflicts; conflict recovery was not exercised."
  assert_enabled TN04
else
  # The exact enabled set must contain only the invalidated branches.
  # In particular TN04 must not yet be enabled.
  assert_enabled "${PENDING[@]}"
fi
query_state

# Retry invalidated transactions sequentially against the latest committed state.
# After each successful retry, verify the join has not released prematurely.
while (( ${#PENDING[@]} > 0 )); do
  task="${PENDING[0]}"
  echo "== retry $task =="
  if complete_task "$task" > "$WORK_DIR/$task.retry.log" 2>&1; then
    cat "$WORK_DIR/$task.retry.log"
    if grep -q 'MVCC_READ_CONFLICT' "$WORK_DIR/$task.retry.log"; then
      echo "FAIL: inconsistent retry result for $task" >&2; exit 1
    fi
  else
    cat "$WORK_DIR/$task.retry.log"
    echo "FAIL: retry of $task did not commit." >&2; exit 1
  fi
  PENDING=("${PENDING[@]:1}")
  if (( ${#PENDING[@]} > 0 )); then
    assert_enabled "${PENDING[@]}"
  else
    assert_enabled TN04
  fi
  query_state
done

# All three branches must now be complete and GWE04 must have released.
assert_enabled TN04

# TN04 -> GWE06T -> End01.
invoke_submit '{"function":"CompleteActivity","Args":["'"$PROCESS_ID"'","TN04","{}"]}'
assert_enabled

echo "== final process state =="
query_state

echo "== is process at end? =="
IS_AT_END="$(query_is_at_end)"
echo "$IS_AT_END"
if [[ "$IS_AT_END" != "true" ]]; then
  echo "FAIL: process has not reached its end event." >&2
  exit 1
fi

echo "PASS: Ar009 concurrent path completed ($PROCESS_ID)."
cd "$GITROOT/hyperledgerfabric"
