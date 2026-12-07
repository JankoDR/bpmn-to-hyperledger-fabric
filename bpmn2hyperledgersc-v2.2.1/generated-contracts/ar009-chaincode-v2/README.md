# Generated Chaincode V2

Generated from BPMN process: `Ar009` (`Process_tkyiplj`)

## Build

```bash
./gradlew clean installDist
```

The Fabric-compatible application distribution is generated under `build/install`.

## Test

```bash
./gradlew test
```

The Maven build remains available through `mvn clean package` and `mvn test`.

Generated baseline tests cover process creation, persisted state reads, and validation failures.

## Contract

- Contract class: `org.example.generated.v2.ar009.Ar009Contract`
- Artifact id: `ar009-chaincode-v2`

The generated contract includes one submit transaction per BPMN task plus generic `CompleteActivity`.
Parallel joins are synchronized and exclusive gateways route by metadata values.
