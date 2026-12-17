#!/usr/bin/env bash

CHAINCODE_NAME="ar009"
GEN_VER="generated-contracts"
GITROOT="$(git rev-parse --show-toplevel)/bpmn2hyperledgersc-v2.2.1"
TEST_NETWORK_DIR="$GITROOT/hyperledgerfabric/fabric-samples/test-network"
CHAINCODE_PATH="../../../${GEN_VER}/${CHAINCODE_NAME}-chaincode-v2"

cd "$TEST_NETWORK_DIR"

# Default behavior is clean redeploy to avoid lifecycle conflicts on repeated runs.
if [[ "${SKIP_RESTART:-0}" != "1" ]]; then
  ./network.sh down
  ./network.sh up createChannel -ca
fi

./network.sh deployCC \
  -ccn "$CHAINCODE_NAME" \
  -ccl java \
  -ccp "$CHAINCODE_PATH"

cd "$GITROOT/hyperledgerfabric"
