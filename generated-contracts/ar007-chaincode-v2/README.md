# Generated Chaincode V2

Generated from BPMN process: `Ar007` (`Process_hsuippg`)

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

- Contract class: `org.example.generated.v2.ar007.Ar007Contract`
- Artifact id: `ar007-chaincode-v2`

The generated contract includes one submit transaction per BPMN task plus generic `CompleteActivity`.
Parallel joins are synchronized and exclusive gateways route by metadata values.
