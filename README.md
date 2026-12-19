# BPMN to Hyperledger Fabric

This repository contains a Java generator that reads BPMN 2.0 process diagrams and creates Hyperledger Fabric chaincode projects, together with the Fabric deployment scripts, test scenarios and execution logs used in the accompanying paper.

The generator can be built and run without a Fabric network. A Fabric network is needed only to deploy the generated chaincode and to repeat the reported experiments.

## Repository layout

All paths below are relative to `bpmn2hyperledgersc-v2.2.1/`.

| Path | Content |
|---|---|
| `bpmn/` | BPMN models: Ar006, Ar007 and Ar009 (evaluated in the paper), Ar035 (regression model), Ar006Error and Ar034 (models rejected by the validator) |
| `bpmn-smartc-generator-v2/` | Generator source code, validator and simulator |
| `generated-contracts/` | Generated chaincode projects deployed in the experiments (ar006, ar007, ar009, ar035) |
| `hyperledgerfabric/deployment-scripts/` | `20-prepare`, `30-deploy` and `40-verify` scripts for each model |
| `hyperledgerfabric/test-scripts/` | `50-*` scenario scripts for each model |
| `hyperledgerfabric/fabric-samples/` | Fabric samples and binaries (installed by the user, see below) |
| `experiments/<model>/execution-logs/` | Fabric outputs of all scenarios reported in the paper |
| `experiments/concurrent-logs/` | Per-worker outputs of the concurrent Ar009 run |
| `regression-tests/` | Ar035 regression results (sole conditioned outgoing flow) and unit test reports |
| `validator-tests/` | Validator results and verification worksheets |

## Part 1: Build and run the generator

### Requirements

- Java Development Kit (JDK) 17 or newer
- Apache Maven 3.6 or newer
- Git

### Linux or WSL

```bash
git clone https://github.com/JankoDR/bpmn-to-hyperledger-fabric.git
cd bpmn-to-hyperledger-fabric/bpmn2hyperledgersc-v2.2.1/bpmn-smartc-generator-v2

# Compile the generator and run its tests
mvn clean test

# Generate chaincode for one supported model (example: Ar009)
mkdir -p ../bpmn-run
cp ../bpmn/Ar009.bpmn ../bpmn-run/
mvn exec:java -Dexec.args="--bpmnDir ../bpmn-run --outDir ../generated-contracts-run --basePackage org.example.generated.v2"
```

### Windows (PowerShell)

```powershell
git clone https://github.com/JankoDR/bpmn-to-hyperledger-fabric.git
Set-Location bpmn-to-hyperledger-fabric\bpmn2hyperledgersc-v2.2.1\bpmn-smartc-generator-v2

mvn clean test

New-Item -ItemType Directory -Force ..\bpmn-run | Out-Null
Copy-Item ..\bpmn\Ar009.bpmn ..\bpmn-run\
mvn exec:java "-Dexec.args=--bpmnDir ..\bpmn-run --outDir ..\generated-contracts-run --basePackage org.example.generated.v2"
```

The generator processes every `.bpmn` file in the input folder and validates it against the [supported BPMN subset](bpmn2hyperledgersc-v2.2.1/bpmn-smartc-generator-v2/README.md#supported-bpmn-subset). The `bpmn/` folder also contains models that are rejected on purpose (Ar006Error, Ar034), so copy only the model you want into `bpmn-run/`.

The generated project is written to `generated-contracts-run/`, which keeps it separate from the archived contracts in `generated-contracts/`. To run the generator's built-in simulation scenarios as well, add `--simulate` to the arguments.

Each generated project contains its own Gradle wrapper and unit tests. From the project's directory run `./gradlew test` (Linux or WSL) or `.\gradlew.bat test` (Windows).

## Part 2: Deploy and test on Hyperledger Fabric

The experiments were run with Hyperledger Fabric v2.5.16 and Fabric CA v1.5.17 on the Fabric samples test network under WSL2 (Ubuntu). Docker is required; see the [Fabric prerequisites](https://hyperledger-fabric.readthedocs.io/en/release-2.5/prereqs.html).

No path settings are required. All scripts locate the repository from their own location, so they work from any clone.

### Install Fabric

Install the Fabric samples, binaries and Docker images into `hyperledgerfabric/`:

```bash
ROOT="$(git rev-parse --show-toplevel)/bpmn2hyperledgersc-v2.2.1"
cd "$ROOT/hyperledgerfabric"
curl -sSLO https://raw.githubusercontent.com/hyperledger/fabric/main/scripts/install-fabric.sh
chmod +x install-fabric.sh
./install-fabric.sh --fabric-version 2.5.16 --ca-version 1.5.17 docker samples binary
```

This creates `hyperledgerfabric/fabric-samples/`.

### Start the network

```bash
cd "$ROOT/hyperledgerfabric/fabric-samples/test-network"
./network.sh up createChannel -ca
```

### Deploy and test a model

Run the scripts in the order 20 → 30 → 40 → 50. A model must be deployed before its `50-*` scenarios are run. Example for Ar006:

```bash
cd "$ROOT/hyperledgerfabric"
./deployment-scripts/20-prepare-Ar006.sh
./deployment-scripts/30-deploy-Ar006.sh
./deployment-scripts/40-verify-Ar006.sh
./test-scripts/50-happy-path-Ar006.sh
```

### Shut down the network

```bash
cd "$ROOT/hyperledgerfabric/fabric-samples/test-network"
./network.sh down
```

## Scenarios and logs reported in the paper

Each scenario script in `hyperledgerfabric/test-scripts/` has a matching log in `experiments/<model>/execution-logs/` with the suffix `v221.log` (for example, `50-happy-path-Ar006.sh` → `50-happy-path-Ar006v221.log`).

| Model | Scenario scripts |
|---|---|
| Ar006 | `50-happy-path`, `50-alternative-path`, `50-synchronization`, `50-invalid-path` |
| Ar007 | `50-happy-path`, `50-default-path`, `50-no-path`, `50-error-path` |
| Ar009 | `50-happy-path`, `50-alternative-path`, `50-default-path`, `50-default-no-path`, `50-parallel-path`, `50-parallel-path-TN06`, `50-parallel-no-path`, `50-concurrent-path` |
| Ar035 | `50-happy-path`, `50-no-path`, `50-invalid-path`, `50-invalid-input`, `50-missing-input` |

Key results:

- **Rejection and state checks (Ar006):** `experiments/Ar006/execution-logs/50-invalid-path-Ar006v221.log`
- **Termination and invalid input (Ar007):** `experiments/Ar007/execution-logs/50-error-path-Ar007v221.log` and `50-no-path-Ar007v221.log`
- **Alternative completion order (Ar009):** `experiments/Ar009/execution-logs/50-parallel-path-TN06-Ar009v221.log`
- **Concurrent run with MVCC conflicts and retries (Ar009):** `experiments/Ar009/execution-logs/50-concurrent-path-Ar009v221.log`, with per-worker outputs in `experiments/concurrent-logs/`
- **Sole conditioned outgoing flow evaluating to false (Ar035):** `experiments/Ar035/execution-logs/50-no-path-Ar035v221.log`. The transaction is rejected with `No route selected at exclusiveGateway GW01` and the process state is unchanged.

Concurrent execution experiment

The concurrent execution results reported in the article correspond to process instance ar009_concurrent_1797696596935320048. The associated execution evidence is available in experiments/concurrent-logs/ar009_concurrent_1797696596935320048/.

## License

See [LICENSE](LICENSE). For commercial use, contact the authors.
