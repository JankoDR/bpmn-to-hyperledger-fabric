#!/usr/bin/env bash

CHAINCODE_NAME="ar007"
GEN_VER="generated-contracts-v2.2.1"
GITROOT="$(git rev-parse --show-toplevel)"
CC_PATH="$GITROOT/${GEN_VER}/${CHAINCODE_NAME}-chaincode-v2"

echo $CC_PATH
cd "$CC_PATH"
./gradlew clean installDist

cd "$GITROOT/hyperledgerfabric"