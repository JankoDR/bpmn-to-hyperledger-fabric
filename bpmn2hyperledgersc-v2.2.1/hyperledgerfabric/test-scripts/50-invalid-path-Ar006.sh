#!/usr/bin/env bash
set -eo pipefail

cd ~
cd /mnt/d/Janko/000_DR_vol2/DRnaloga/Program/bpmn2hyperledgersc

GITROOT="$(git rev-parse --show-toplevel)/bpmn2hyperledgersc-v2.2.1"
echo "$GITROOT"

cd "$GITROOT/hyperledgerfabric/fabric-samples/test-network"

export PATH="${PWD}/../bin:$PATH"
export FABRIC_CFG_PATH="${PWD}/../config"
source ./scripts/envVar.sh
setGlobals 1

command -v python3 >/dev/null || { echo "ERROR: python3 is required" >&2; exit 1; }

CHAINCODE_NAME="ar006"
PROCESS_ID="${PROCESS_ID:-${CHAINCODE_NAME}_invalid_$(date +%s)_$$}"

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

is_at_end() {
  peer chaincode query \
    -C mychannel \
    -n "$CHAINCODE_NAME" \
    -c '{"function":"IsAtEnd","Args":["'"$PROCESS_ID"'"]}'
}

check_end() {
  local expected="$1"
  local actual
  actual="$(is_at_end)"
  echo "IsAtEnd: $actual (expected: $expected)"
  if [[ "$actual" != "$expected" ]]; then
    echo "ERROR: unexpected process completion status" >&2
    return 1
  fi
}

complete_activity() {
  local task="$1"
  invoke_submit '{"function":"CompleteActivity","Args":["'"$PROCESS_ID"'","'"$task"'","{}"]}'
}

# A failed CLI call alone is not proof of a contract-level rejection.
# Require an inactive-activity diagnostic and an unchanged process state.
expect_inactive_rejection() {
  local task="$1" expected_end="$2" reason="$3" before after output
  before="$(query_state)"
  echo "== $reason: attempting completion of $task =="
  if output="$(complete_activity "$task" 2>&1)"; then
    printf '%s\n' "$output"
    echo "FAIL: $task was accepted despite invalid execution order" >&2
    return 1
  fi
  printf '%s\n' "$output"
  if ! grep -Fq -- "message:\"Task is not enabled: $task\"" <<< "$output"; then
    echo "FAIL: expected contract rejection Task is not enabled: $task" >&2
    return 1
  fi
  after="$(query_state)"
  if ! python3 -c 'import json,sys; sys.exit(0 if json.loads(sys.argv[1]) == json.loads(sys.argv[2]) else 1)' "$before" "$after"; then
    echo "FAIL: process state differs after rejected transaction" >&2
    return 1
  fi
  check_end "$expected_end"
  echo "PASS: $task rejected and process state unchanged"
}

checkpoint() {
  local label="$1" expected_end="$2" active="$3" completed="$4" arrivals="$5" state
  echo "== $label =="
  state="$(query_state)"
  printf '%s\n' "$state"
  python3 - "$state" "$PROCESS_ID" "$expected_end" "$active" "$completed" "$arrivals" <<'PYCODE'
import json
import sys
state = json.loads(sys.argv[1])
expected = {
    "processId": sys.argv[2],
    "ended": json.loads(sys.argv[3]),
    "activeNodeIds": json.loads(sys.argv[4]),
    "completedTaskIds": json.loads(sys.argv[5]),
    "joinArrivals": json.loads(sys.argv[6]),
    "metadata": {},
}
for key, value in expected.items():
    actual = state.get(key)
    if key in ("activeNodeIds", "completedTaskIds") and isinstance(actual, list):
        matches = sorted(actual) == sorted(value)
    elif key == "joinArrivals" and isinstance(actual, dict):
        matches = {k: sorted(v) for k, v in actual.items()} == {k: sorted(v) for k, v in value.items()}
    else:
        matches = actual == value
    if not matches:
        sys.exit(f"FAIL: {key}: expected {value!r}, got {actual!r}")
print("PASS: process state matches expected checkpoint")
PYCODE
  check_end "$expected_end"
}

echo "== verify invalid execution paths for $PROCESS_ID =="
invoke_submit '{"function":"CreateProcess","Args":["'"$PROCESS_ID"'"]}'
checkpoint 'initial state: expected active TA01' false '["TA01"]' '[]' '{}'
expect_inactive_rejection TA04 false 'T01: task before initial activity'

complete_activity TA01
checkpoint 'after PGW01: expected active TA02, TA03, TA04' false '["TA02","TA03","TA04"]' '["TA01"]' '{}'
complete_activity TA02
checkpoint 'PGW02: one of three branches completed' false '["TA03","TA04"]' '["TA01","TA02"]' '{"PGW02":["TA02"]}'
expect_inactive_rejection TA02 false 'T02: repeated completion of TA02'
expect_inactive_rejection TA05 false 'T03: downstream task before PGW02 synchronization'
complete_activity TA03
checkpoint 'PGW02: two of three branches completed' false '["TA04"]' '["TA01","TA02","TA03"]' '{"PGW02":["TA02","TA03"]}'
expect_inactive_rejection TA06 false 'T04: downstream task while PGW02 still waits'
complete_activity TA04
checkpoint 'PGW02 synchronized; PGW03: expected active TA05, TA06' false '["TA05","TA06"]' '["TA01","TA02","TA03","TA04"]' '{}'
complete_activity TA05
checkpoint 'PGW04: one of two branches completed; expected active TA06' false '["TA06"]' '["TA01","TA02","TA03","TA04","TA05"]' '{"PGW04":["TA05"]}'
expect_inactive_rejection TA05 false 'T05: repeated completion in second parallel block'
complete_activity TA06
checkpoint 'PGW04 synchronized: final process state' true '["Event_End"]' '["TA01","TA02","TA03","TA04","TA05","TA06"]' '{}'
expect_inactive_rejection TA06 true 'T06: completion after process termination'
expect_inactive_rejection TA01 true 'T07: restart of activity after process termination'

checkpoint 'final state after all invalid attempts' true '["Event_End"]' '["TA01","TA02","TA03","TA04","TA05","TA06"]' '{}'
echo '== PASS: all seven invalid activity attempts rejected; process completed normally =='
cd "$GITROOT/hyperledgerfabric"
