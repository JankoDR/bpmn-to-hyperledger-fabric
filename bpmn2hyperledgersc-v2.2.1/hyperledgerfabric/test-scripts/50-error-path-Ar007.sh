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
PROCESS_ID="${PROCESS_ID:-${CHAINCODE_NAME}_error_$(date +%s)}"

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

echo "== verify one invalid input for $PROCESS_ID =="

# Create a valid process instance; TN01 must be active.
invoke_submit '{"function":"CreateProcess","Args":["'"$PROCESS_ID"'"]}'

state_before="$(query_state)"
echo "== state before invalid transaction =="
printf '%s\n' "$state_before"

# Exactly one invalid input: isYes is not a valid Boolean value.
# isNo=false is valid. The JSON itself is syntactically valid.
if output=$(invoke_submit '{"function":"CompleteActivity","Args":["'"$PROCESS_ID"'","TN01","{\"isYes\":\"INVALID\",\"isNo\":false}"]}' 2>&1); then
  rc=0
else
  rc=$?
fi
printf '%s\n' "$output"

# Verify that the rejected transaction did not change the process state.
state_after="$(query_state)"
echo "== state after invalid transaction =="
printf '%s\n' "$state_after"

end_state=$(peer chaincode query \
  -C mychannel \
  -n "$CHAINCODE_NAME" \
  -c '{"function":"IsAtEnd","Args":["'"$PROCESS_ID"'"]}')
echo "== is process at end? =="
printf '%s\n' "$end_state"

if [[ "$rc" -eq 0 ]]; then
  echo "FAIL: invalid Boolean input was accepted." >&2
  exit 1
fi
if [[ "$state_before" != "$state_after" || "$end_state" != "false" ]]; then
  echo "FAIL: process state changed or unexpected end status." >&2
  exit 1
fi
# Distinguish application rejection from unrelated CLI/network failures.
if ! printf '%s\n' "$output" | grep -Eiq 'status:[[:space:]]*500|status[[:space:]]*=[[:space:]]*500'; then
  echo "INCONCLUSIVE: no chaincode error status detected; inspect the error above." >&2
  exit 2
fi
if ! printf '%s\n' "$output" | grep -Eiq 'boolean|isYes|INVALID'; then
  echo "INCONCLUSIVE: rejection reason does not identify the invalid input; inspect the error above." >&2
  exit 2
fi

echo "PASS: invalid input rejected and process state unchanged."
cd "$GITROOT/hyperledgerfabric"
