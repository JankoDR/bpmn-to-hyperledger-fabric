#!/usr/bin/env bash
# Ar035 | BPMN-to-Hyperledger Fabric generator v2.2.1
# Happy path: isApproved=true; TN02 becomes active, then End01 is reached.
# Model: StartEvent_1 -> TN01 -> GW01 -> Flow_C (=isApproved) -> TN02 -> End01.
# GW01 has no default flow. The no-path test is a regression test for
# the single-outgoing-flow fallback correction in the generated chaincode.
# Prerequisites: ar035 deployed from Ar035.bpmn (=isApproved, NOT =false),
# Fabric test network up, two peers and orderer reachable, jq and peer CLI.
# Overrides: PROJECT_ROOT, FABRIC_TEST_NETWORK, CHAINCODE_NAME, CHANNEL_NAME,
# PROCESS_ID (must be a new instance), WAIT_TIMEOUT. Uses Org1 MSP.
# Each script is standalone. The tests use isolated process instances.
# A PASS requires the expected observed state and, for negatives, the exact
# expected contract error plus an unchanged ledger state.

TEST_NAME="happy-path"
set -Eeuo pipefail

trap 'rc=$?; printf "FAIL: unexpected error at line %s (exit %s)\n" "$LINENO" "$rc" >&2; exit "$rc"' ERR

PROJECT_ROOT="${PROJECT_ROOT:-/mnt/d/Janko/000_DR_vol2/DRnaloga/Program/bpmn2hyperledgersc}"
FABRIC_TEST_NETWORK="${FABRIC_TEST_NETWORK:-$PROJECT_ROOT/hyperledgerfabric/fabric-samples/test-network}"
CHAINCODE_NAME="${CHAINCODE_NAME:-ar035}"
CHANNEL_NAME="${CHANNEL_NAME:-mychannel}"
PROCESS_ID="${PROCESS_ID:-${CHAINCODE_NAME}_${TEST_NAME}_$(date +%s%N)_$$}"
WAIT_TIMEOUT="${WAIT_TIMEOUT:-30s}"

fail() {
  printf 'FAIL: %s\n' "$*" >&2
  exit 1
}

cd "$FABRIC_TEST_NETWORK"
export PATH="$PWD/../bin:$PATH"
export FABRIC_CFG_PATH="$PWD/../config"

# Fabric helper scripts may access optional unset variables.
set +u
source ./scripts/envVar.sh
setGlobals 1
set -u

command -v peer >/dev/null || fail "peer CLI is unavailable"
command -v jq >/dev/null || fail "jq is unavailable"
: "${ORDERER_CA:?ORDERER_CA not set}"
: "${PEER0_ORG1_CA:?PEER0_ORG1_CA not set}"
: "${PEER0_ORG2_CA:?PEER0_ORG2_CA not set}"

# The metadata JSON is passed as one string argument to CompleteActivity.
make_payload() {
  local function_name="$1"
  shift
  jq -nc --arg fn "$function_name" '$ARGS.positional | {function: $fn, Args: .}' --args "$@"
}

invoke_submit() {
  local payload="$1"
  peer chaincode invoke \
    -o localhost:7050 \
    --ordererTLSHostnameOverride orderer.example.com \
    --tls \
    --cafile "$ORDERER_CA" \
    --waitForEvent \
    --waitForEventTimeout "$WAIT_TIMEOUT" \
    -C "$CHANNEL_NAME" \
    -n "$CHAINCODE_NAME" \
    --peerAddresses localhost:7051 \
    --tlsRootCertFiles "$PEER0_ORG1_CA" \
    --peerAddresses localhost:9051 \
    --tlsRootCertFiles "$PEER0_ORG2_CA" \
    -c "$payload"
}

query_chaincode() {
  peer chaincode query -C "$CHANNEL_NAME" -n "$CHAINCODE_NAME" -c "$1"
}

read_state() {
  query_chaincode "$(make_payload ReadProcess "$PROCESS_ID")"
}

# Query the committed ledger; compare exact expected data, not just CLI status.
assert_state() {
  local step="$1" expected_ended="$2" expected_active="$3"
  local expected_completed="$4" expected_metadata="$5"
  local state
  state="$(read_state)"
  printf 'Observed state: %s\n' "$state"
  if ! jq -e \
    --arg pid "$PROCESS_ID" \
    --argjson ended "$expected_ended" \
    --argjson active "$expected_active" \
    --argjson completed "$expected_completed" \
    --argjson metadata "$expected_metadata" \
    '.processId == $pid and .ended == $ended and
     (.activeNodeIds | type == "array") and
     (.completedTaskIds | type == "array") and
     (.activeNodeIds | sort) == ($active | sort) and
     (.completedTaskIds | sort) == ($completed | sort) and
     .metadata == $metadata and .joinArrivals == {}' <<< "$state" >/dev/null; then
    fail "$step: expected ended=$expected_ended active=$expected_active completed=$expected_completed metadata=$expected_metadata"
  fi
  printf 'PASS: %s\n' "$step"
}

assert_is_at_end() {
  local expected="$1" actual
  actual="$(query_chaincode "$(make_payload IsAtEnd "$PROCESS_ID")")"
  printf 'Observed IsAtEnd: %s\n' "$actual"
  [[ "$actual" == "$expected" ]] || fail "IsAtEnd expected $expected, got $actual"
  printf 'PASS: IsAtEnd == %s\n' "$expected"
}

initialize() {
  printf '== Ar035 | %s ==\n' "$TEST_NAME"
  printf 'Channel: %s | Chaincode: %s | Process ID: %s\n' "$CHANNEL_NAME" "$CHAINCODE_NAME" "$PROCESS_ID"
  printf '== Committed chaincode definition ==\n'
  peer lifecycle chaincode querycommitted --channelID "$CHANNEL_NAME" --name "$CHAINCODE_NAME"
  printf '\n== Step 1: CreateProcess -> TN01 ==\n'
  invoke_submit "$(make_payload CreateProcess "$PROCESS_ID")"
  assert_state "Process initialized" false '["TN01"]' '[]' '{}'
  assert_is_at_end false
}

initialize
printf '\n== Step 2: CompleteActivity TN01, isApproved=true ==\n'
invoke_submit "$(make_payload CompleteActivity "$PROCESS_ID" TN01 '{"isApproved":"true"}')"
assert_state "GW01 routed via Flow_C to TN02" false '["TN02"]' '["TN01"]' '{"isApproved":"true"}'
assert_is_at_end false

printf '\n== Step 3: CompleteActivity TN02 -> End01 ==\n'
invoke_submit "$(make_payload CompleteActivity "$PROCESS_ID" TN02 '{}')"
# The generated runtime retains reached end events in activeNodeIds.
assert_state "Process reached End01" true '["End01"]' '["TN01","TN02"]' '{"isApproved":"true"}'
assert_is_at_end true

printf '\nPASS: HAPPY-PATH\n'
printf 'Expected trace: StartEvent_1 -> TN01 -> GW01 -> TN02 -> End01\n'
printf 'Successful submitted transactions: 3 (CreateProcess + 2 CompleteActivity)\n'
printf 'Process ID: %s\n' "$PROCESS_ID"
