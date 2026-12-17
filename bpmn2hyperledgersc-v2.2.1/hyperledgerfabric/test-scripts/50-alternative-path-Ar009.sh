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

CHAINCODE_NAME="${CHAINCODE_NAME:-ar009}"
PROCESS_ID="${PROCESS_ID:-${CHAINCODE_NAME}_alternative_$(date +%s)}"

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

echo "== verify one alternative path for $PROCESS_ID =="

# Create process: StartEvent_1 -> TN01.
echo "== create process: TN01 =="
invoke_submit '{"function":"CreateProcess","Args":["'"$PROCESS_ID"'"]}'
query_state

# TN01 -> GW01 -> Flow_C01 -> TN02.
# Set both independent GW01 variables and the later GWE05A variable.
echo "== complete TN01: activate TN02 =="
invoke_submit '{"function":"CompleteActivity","Args":["'"$PROCESS_ID"'","TN01","{\"isLarger\":true,\"isSmaller\":false,\"isYes\":false}"]}'
query_state

# TN02 -> GW02 -> GWE05A -> FWd02 -> TN05.
# Existing metadata retains isYes=false.
echo "== complete TN02: activate TN05 =="
invoke_submit '{"function":"CompleteActivity","Args":["'"$PROCESS_ID"'","TN02","{}"]}'
query_state

# TN05 -> GWE06T -> End01.
echo "== complete TN05: reach End01 =="
invoke_submit '{"function":"CompleteActivity","Args":["'"$PROCESS_ID"'","TN05","{}"]}'

echo
echo "== final process state =="
query_state

echo
echo "== is process at end? =="
IS_AT_END="$(query_is_at_end)"
echo "$IS_AT_END"
if [[ "$IS_AT_END" != "true" ]]; then
  echo "FAIL: process has not reached its end event." >&2
  exit 1
fi

echo "PASS: Ar009 alternative path completed ($PROCESS_ID)."
cd "$GITROOT/hyperledgerfabric"
