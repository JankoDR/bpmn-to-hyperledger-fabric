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

CHAINCODE_NAME="ar006"
PROCESS_ID="${PROCESS_ID:-${CHAINCODE_NAME}_alternative_$(date +%s)}"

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

echo "== verify one alternative execution order for $PROCESS_ID =="
echo "== task order: TA01 -> TA04 -> TA03 -> TA02 -> TA06 -> TA05 =="

# StartEvent_1 automatically activates TA01.
invoke_submit '{"function":"CreateProcess","Args":["'"$PROCESS_ID"'"]}'

# TA01 -> PGW01 (parallel split): activate TA02, TA03 and TA04.
invoke_submit '{"function":"CompleteActivity","Args":["'"$PROCESS_ID"'","TA01","{}"]}'
echo "== after PGW01: expected active tasks TA02, TA03, TA04 =="
query_state

# Complete TA04 and TA03 first. PGW02 must wait for TA02.
invoke_submit '{"function":"CompleteActivity","Args":["'"$PROCESS_ID"'","TA04","{}"]}'
invoke_submit '{"function":"CompleteActivity","Args":["'"$PROCESS_ID"'","TA03","{}"]}'
echo "== before PGW02 synchronization: expected active task TA02 =="
query_state
check_end false

# TA02 completes the first parallel block; PGW02 joins all three branches.
# PGW03 then splits execution into TA05 and TA06.
invoke_submit '{"function":"CompleteActivity","Args":["'"$PROCESS_ID"'","TA02","{}"]}'
echo "== after PGW02 and PGW03: expected active tasks TA05, TA06 =="
query_state

# PGW04 must wait until both TA05 and TA06 are completed.
invoke_submit '{"function":"CompleteActivity","Args":["'"$PROCESS_ID"'","TA06","{}"]}'
echo "== before PGW04 synchronization: expected active task TA05 =="
query_state
check_end false

# TA05 -> PGW04 (parallel join) -> Event_End.
invoke_submit '{"function":"CompleteActivity","Args":["'"$PROCESS_ID"'","TA05","{}"]}'

echo
echo "== final process state =="
query_state

echo
echo "== is process at end? =="
check_end true

echo "== PASS: alternative path reached Event_End (IsAtEnd=true) =="
cd "$GITROOT/hyperledgerfabric"
