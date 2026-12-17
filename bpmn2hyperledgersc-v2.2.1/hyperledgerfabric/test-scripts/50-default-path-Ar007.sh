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

CHAINCODE_NAME="ar007"
PROCESS_ID="${PROCESS_ID:-${CHAINCODE_NAME}_default_$(date +%s)}"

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

echo "== verify one default path for $PROCESS_ID =="

# Create process.
# StartEvent_1 automatically activates TN01.
invoke_submit '{"function":"CreateProcess","Args":["'"$PROCESS_ID"'"]}'

# TN01 -> GW01 (exclusive gateway).
# Both conditions are false, so Flow_Default is selected.
# GW02 (exclusive merge) activates TN04 via Flow_7.
invoke_submit '{"function":"CompleteActivity","Args":["'"$PROCESS_ID"'","TN01","{\"isYes\":false,\"isNo\":false}"]}'

# TN04 -> End1.
invoke_submit '{"function":"CompleteActivity","Args":["'"$PROCESS_ID"'","TN04","{}"]}'

echo
echo "== final process state =="
query_state

echo
echo "== is process at end? =="
peer chaincode query \
  -C mychannel \
  -n "$CHAINCODE_NAME" \
  -c '{"function":"IsAtEnd","Args":["'"$PROCESS_ID"'"]}'

cd "$GITROOT/hyperledgerfabric"
