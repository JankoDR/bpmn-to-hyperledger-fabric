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
PROCESS_ID="${PROCESS_ID:-${CHAINCODE_NAME}_parallel_no_$(date +%s)}"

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

echo "== verify parallel no path for $PROCESS_ID =="

# StartEvent_1 -> TN01.
invoke_submit '{"function":"CreateProcess","Args":["'"$PROCESS_ID"'"]}'
assert_enabled TN01
query_state

# TN01 -> GW01 -> Flow_C02 -> GWE03 (AND split).
invoke_submit '{"function":"CompleteActivity","Args":["'"$PROCESS_ID"'","TN01","{\"isLarger\":false,\"isSmaller\":true,\"isYes\":false}"]}'
assert_enabled TN03 TN06 TN07
query_state

# First arrival at GWE04: the join must wait.
invoke_submit '{"function":"CompleteActivity","Args":["'"$PROCESS_ID"'","TN03","{}"]}'
assert_enabled TN06 TN07
query_state

# Second arrival: neither TN04 nor TN05 may be enabled.
invoke_submit '{"function":"CompleteActivity","Args":["'"$PROCESS_ID"'","TN06","{}"]}'
assert_enabled TN07
query_state

# Third arrival: GWE04 -> GW02 -> GWE05A -> FWd02 -> TN05.
invoke_submit '{"function":"CompleteActivity","Args":["'"$PROCESS_ID"'","TN07","{}"]}'
assert_enabled TN05
query_state

# TN05 -> GWE06T -> End01.
invoke_submit '{"function":"CompleteActivity","Args":["'"$PROCESS_ID"'","TN05","{}"]}'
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

echo "PASS: Ar009 parallel no path completed ($PROCESS_ID)."
cd "$GITROOT/hyperledgerfabric"
