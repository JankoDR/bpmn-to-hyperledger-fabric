#!/usr/bin/env bash

CHAINCODE_NAME="ar006"
GEN_VER="generated-contracts"
GITROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
CC_PATH="$GITROOT/${GEN_VER}/${CHAINCODE_NAME}-chaincode-v2"

echo $CC_PATH
cd "$CC_PATH"
./gradlew clean installDist

cd "$GITROOT/hyperledgerfabric"