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
Set-Location bpmn-to-hyperledger-fabric\bpmn2hyperledgersc-v2.2.1\bpmn-smartc-generator-v2

# Compile the generator and run its tests
mvn clean test

# Generate chaincode from the Ar035 example
New-Item -ItemType Directory -Force ..\bpmn-run | Out-Null
Copy-Item ..\bpmn\Ar035.bpmn ..\bpmn-run\
mvn exec:java "-Dexec.args=--bpmnDir ..\bpmn-run --outDir ..\generated-contracts-v2.2.1-run --basePackage org.example.generated.v2"
```

### Linux or WSL

```bash
git clone https://github.com/JankoDR/bpmn-to-hyperledger-fabric.git
cd bpmn-to-hyperledger-fabric/bpmn2hyperledgersc-v2.2.1/bpmn-smartc-generator-v2

# Compile the generator and run its tests
mvn clean test

# Generate chaincode from the Ar035 example
mkdir -p ../bpmn-run
cp ../bpmn/Ar035.bpmn ../bpmn-run/
mvn exec:java -Dexec.args="--bpmnDir ../bpmn-run --outDir ../generated-contracts-v2.2.1-run --basePackage org.example.generated.v2"
```

The generated project will be under `bpmn2hyperledgersc-v2.2.1/generated-contracts-v2.2.1-run/`. The `bpmn-run` and output folders are separate from the repository's example files. To use your own BPMN model, copy it into `bpmn-run` instead. The generator processes `.bpmn` files directly inside the input folder and validates them against its [supported BPMN subset](bpmn2hyperledgersc-v2.2.1/bpmn-smartc-generator-v2/README.md#supported-bpmn-subset).

To also run the generator's built-in simulation scenarios, add `--simulate` to the arguments:

```powershell
mvn exec:java "-Dexec.args=--bpmnDir ..\bpmn-run --outDir ..\generated-contracts-v2.2.1-run --basePackage org.example.generated.v2 --simulate"
```

The generated chaincode project includes its own Gradle wrapper and tests. For example, from that project's directory:

```powershell
.\gradlew.bat test
```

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

Test the generated smart contract `Ar006_log` by following the steps in the scripts in the `hyperledgerfabric` directory. You can run them one by one to see the deployment and testing process.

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

```

## License

See [LICENSE](LICENSE). For commercial use, contact the authors.
