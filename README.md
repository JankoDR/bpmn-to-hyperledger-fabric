# BPMN to Hyperledger Fabric

This repository contains a Java generator that reads BPMN 2.0 process diagrams and creates Hyperledger Fabric chaincode project files. You can build and run the generator without installing or starting a Fabric network.

## Requirements

- Java Development Kit (JDK) 17 or newer
- Apache Maven 3.6 or newer
- Git, to clone the repository

Check that Java and Maven are available in your terminal:

```text
java -version
mvn -version
```

## Clone, build, and run

The generator is in `bpmn2hyperledgersc-v2.2.1/bpmn-smartc-generator-v2`. The examples in `bpmn2hyperledgersc-v2.2.1/bpmn` include models intended to demonstrate validation errors, so the commands below copy one supported example into a separate input folder.

### Windows (PowerShell)

```powershell
git clone https://github.com/JankoDR/bpmn-to-hyperledger-fabric.git
#cd mnt/HPLClone/bpmn-to-hyperledger-fabric/bpmn2hyperledgersc-v2.2.1/bpmn-smartc-generator-v2
cd bpmn2hyperledgersc-v2.2.1/bpmn-smartc-generator-v2

# Compile the generator and run its tests
mvn clean test

#Generate chaincode from the Ar009 example
The ‘archive’ folder contains test .bpmn files. To run the tests, you need to move the .bpmn file into the ‘bpmn’ folder nd images of individual processes in .png format. All  #files # located in the ‘bpmn’ folder will be compiled at once using `mvn exec:java`.

# The bpmn folder already contains a test file, Ar009.bpmn

mvn exec:java -Dexec.args="--bpmnDir ../bpmn --outDir ../generated-contracts-v2.2.1 --basePackage org.example.generated.v2"
```

### Linux or WSL

```bash
git clone https://github.com/JankoDR/bpmn-to-hyperledger-fabric.git
cd bpmn2hyperledgersc-v2.2.1/bpmn-smartc-generator-v2

# Compile the generator and run its tests
mvn clean test

# Generate chaincode from the Ar009 example
cp archive/Ar035.bpmn bpmn/.

cd bpmn-smartc-generator-v2
mvn exec:java -Dexec.args="--bpmnDir ../bpmn --outDir ../generated-contracts-v2.2.1 --basePackage org.example.generated.v2"
```

The generated project will be under `bpmn2hyperledgersc-v2.2.1/generated-contracts-v2.2.1-run/`. The `bpmn-run` and output folders are separate from the repository's example files. To use your own BPMN model, copy it into `bpmn-run` instead. The generator processes `.bpmn` files directly inside the input folder and validates them against its [supported BPMN subset](bpmn2hyperledgersc-v2.2.1/bpmn-smartc-generator-v2/README.md#supported-bpmn-subset).

To also run the generator's built-in simulation scenarios, add `--simulate` to the arguments:

```powershell
mvn exec:java -Dexec.args="--bpmnDir ../bpmn --outDir ../generated-contracts-v2.2.1 --basePackage org.example.generated.v2
--simulate"
```

The generated chaincode project includes its own Gradle wrapper and tests. For example, from that project's directory:

```powershell
.\gradlew.bat test


On Linux or WSL, run `./gradlew test`.

## Hyperledger Fabric deployment

Running the generator only creates chaincode project files; it does not deploy them. To deploy and exercise a generated contract, you also need a Hyperledger Fabric network and its prerequisites, including Docker. See the [Hyperledger Fabric prerequisites](https://hyperledger-fabric.readthedocs.io/en/latest/prereqs.html) and the [Fabric samples test network guide](https://hyperledger-fabric.readthedocs.io/en/latest/test_network.html) for setup instructions.

## Deploying the smart contract

### Testing with HyperLedger Fabric

[Prerequisites](https://hyperledger-fabric.readthedocs.io/en/release-2.2/prereqs.html) for HyperLedger Fabric.

[Getting Started](https://hyperledger-fabric.readthedocs.io/en/release-2.5/install.html) with HyperLedger Fabric.

### Install latest version of HyperLedger Fabric within WSL

```bash
# you need to be in hyperledgerfabric directory
curl -sSL https://bit.ly/2ysbOFE | bash -s
```

This will install samples into subdirectory `fabric-samples` and set up the `bin` directory with Fabric binaries.
It also downloads the latest Fabric images, which may take a while.

Clear any references to cloned git repository in the `fabric-samples` directory, which may cause issues with the generator:

### Directory layout

All paths below are relative to `bpmn2hyperledgersc-v2.2.1/`:

- `generated-contracts/` – generated chaincode projects (ar006, ar007, ar009, ar035)
- `hyperledgerfabric/fabric-samples/` – Fabric samples and binaries (install here)
- `hyperledgerfabric/deployment-scripts/` – 20-prepare, 30-deploy, 40-verify
- `hyperledgerfabric/test-scripts/` – 50-* scenario scripts
- `experiments/<model>/execution-logs/` – Fabric outputs reported in the paper
- `experiments/concurrent-logs/` – per-worker outputs of the concurrent Ar009 run
- `regression-tests/` – Ar035 regression (sole conditioned flow) results
 
Tested with Hyperledger Fabric v2.5.16 (test-network, WSL2 Ubuntu).

No path settings are required; scripts locate the archive root automatically.

### Start the network

```bash
ROOT="$(git rev-parse --show-toplevel)/bpmn2hyperledgersc-v2.2.1"
cd "$ROOT/hyperledgerfabric/fabric-samples/test-network"

./network.sh up createChannel -ca
...

### Deploy and test a model (example: Ar006)

```bash

cd "$ROOT/hyperledgerfabric"

./deployment-scripts/20-prepare-Ar006.sh
./deployment-scripts/30-deploy-Ar006.sh
./deployment-scripts/40-verify-Ar006.sh
./test-scripts/50-happy-path-Ar006.sh

```

Run the scripts in the order 20 → 30 → 40 → 50. Each model must be

deployed before its 50-* scenarios are run.

### Shut down the network

```bash

cd "$ROOT/hyperledgerfabric/fabric-samples/test-network"

./network.sh down

```bash
GITROOT=$(git rev-parse --show-toplevel)
cd "$GITROOT/bpmn2hyperledgersc-v2.2.1"
```

Start network and channel (using WSL in Windows):

```bash
GITROOT=$(git rev-parse --show-toplevel)
cd $GITROOT/hyperledgerfabric/fabric-samples/test-network
./network.sh up createChannel -ca
```

Shutdown network:
```bash
cd $GITROOT/hyperledgerfabric/fabric-samples/test-network
./network.sh down
```

## Test smart contract Ar006_log

#Test the generated smart contract `Ar006_log` by following the steps in the scripts in the `hyperledgerfabric` directory. You can run them one by one to see the deployment and testing process.

```bash
GITROOT=$(git rev-parse --show-toplevel)
cd $GITROOT/bpmn2hyperledgersc-v2.2.1

Test the generated smart contract by running the following scripts in order (example for Ar006.bpmn):

```bash
./20-prepare-Ar006.sh
./30-deploy-Ar006.sh
./40-verify-Ar006.sh
./50-happy-path-Ar006.sh
```

## License

See [LICENSE](LICENSE). For commercial use, contact the authors.
