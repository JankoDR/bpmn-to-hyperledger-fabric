#!/usr/bin/env bash

CHAINCODE_NAME="ar006"
GEN_VER="generated-contracts"
GITROOT="$(git rev-parse --show-toplevel)/bpmn2hyperledgersc-v2.2.1"
CC_PATH="$GITROOT/${GEN_VER}/${CHAINCODE_NAME}-chaincode-v2"

echo $CC_PATH
cd "$CC_PATH"
./gradlew clean installDist

cd "$GITROOT/hyperledgerfabric"