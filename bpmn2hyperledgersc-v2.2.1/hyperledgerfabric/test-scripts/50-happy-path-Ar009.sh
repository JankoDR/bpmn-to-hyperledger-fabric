#!/usr/bin/env bash
set -eo pipefail

# Happy-path test for Ar009.bpmn.
# Selected path: TN01 -> GWE03 -> (TN03, TN06, TN07)
#                -> GWE04 -> GW02 -> GWE05A -> TN04 -> End01.

cd ~
cd /mnt/d/Janko/000_DR_vol2/DRnaloga/Program/bpmn2hyperledgersc

GITROOT="$(git rev-parse --show-toplevel)/bpmn2hyperledgersc-v2.2.1"
echo "$GITROOT"

cd "$GITROOT/hyperledgerfabric/fabric-samples/test-network"

export PATH="${PWD}/../bin:$PATH"
export FABRIC_CFG_PATH="${PWD}/../config"
source ./scripts/envVar.sh
setGlobals 1

# Override CHAINCODE_NAME if the deployed contract uses another name.
CHAINCODE_NAME="${CHAINCODE_NAME:-ar009}"
PROCESS_ID="${PROCESS_ID:-ar009_happy_$(date +%s)}"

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

echo "== verify one happy path for $PROCESS_ID using $CHAINCODE_NAME =="

# Create process; StartEvent_1 automatically activates TN01.
invoke_submit '{"function":"CreateProcess","Args":["'"$PROCESS_ID"'"]}'

# TN01 -> GW01 (exclusive gateway).
# isSmaller=true selects Flow_C02 and activates parallel gateway GWE03.
# isLarger=false prevents selection of Flow_C01.
# The third argument is a JSON string containing process metadata.
invoke_submit '{"function":"CompleteActivity","Args":["'"$PROCESS_ID"'","TN01","{\"isSmaller\":true,\"isLarger\":false,\"isYes\":true}"]}'

# GWE03 (AND split) activates TN03, TN06, and TN07.
# The AND join GWE04 releases its outgoing flow only after all
# three incoming branches have arrived.
invoke_submit '{"function":"CompleteActivity","Args":["'"$PROCESS_ID"'","TN03","{}"]}'
invoke_submit '{"function":"CompleteActivity","Args":["'"$PROCESS_ID"'","TN06","{}"]}'
invoke_submit '{"function":"CompleteActivity","Args":["'"$PROCESS_ID"'","TN07","{}"]}'

# GWE04 -> GW02 (exclusive merge) -> GWE05A (exclusive decision).
# Existing metadata isYes=true selects Flow_Yes and activates TN04.
# TN04 -> GWE06T (exclusive merge) -> End01.
invoke_submit '{"function":"CompleteActivity","Args":["'"$PROCESS_ID"'","TN04","{}"]}'

echo
echo "== final process state =="
query_state

echo
echo "== is process at end? (expected: true) =="
END_RESULT="$(peer chaincode query \
  -C mychannel \
  -n "$CHAINCODE_NAME" \
  -c '{"function":"IsAtEnd","Args":["'"$PROCESS_ID"'"]}')"
printf '%s\n' "$END_RESULT"

if [[ "${END_RESULT,,}" != "true" ]]; then
  echo "ERROR: expected IsAtEnd=true, received: $END_RESULT" >&2
  exit 1
fi

echo "PASS: Ar009 happy path reached End01."
cd "$GITROOT/hyperledgerfabric"
