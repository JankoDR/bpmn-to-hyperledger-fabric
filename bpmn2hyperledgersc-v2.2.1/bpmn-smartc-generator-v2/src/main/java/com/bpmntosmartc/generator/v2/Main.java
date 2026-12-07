package com.bpmntosmartc.generator.v2;

import com.bpmntosmartc.generator.v2.codegen.FabricContractProjectGeneratorV2;
import com.bpmntosmartc.generator.v2.model.BpmnProcessModel;
import com.bpmntosmartc.generator.v2.parser.BpmnParser;
import com.bpmntosmartc.generator.v2.simulation.ProcessSimulationHarness;
import com.bpmntosmartc.generator.v2.util.NameUtils;
import com.bpmntosmartc.generator.v2.validation.BpmnValidator;
import com.bpmntosmartc.generator.v2.validation.RuntimeCompatibilityValidator;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;
import java.util.stream.Collectors;

public class Main {

    public static void main(final String[] args) throws Exception {
        Config config = Config.fromArgs(args);

        if (!Files.isDirectory(config.bpmnDir)) {
            throw new IllegalArgumentException("BPMN directory does not exist: " + config.bpmnDir);
        }

        if (!config.validateOnly) Files.createDirectories(config.outputDir);

        BpmnParser parser = new BpmnParser();
        BpmnValidator validator = new BpmnValidator();
        FabricContractProjectGeneratorV2 codeGenerator = new FabricContractProjectGeneratorV2();
        ProcessSimulationHarness simulationHarness = new ProcessSimulationHarness();

        List<Path> bpmnFiles;
        try (Stream<Path> paths = Files.list(config.bpmnDir)) {
            bpmnFiles = paths.filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".bpmn"))
                    .sorted(Comparator.comparing((Path p) -> p.getFileName().toString().toLowerCase(Locale.ROOT))
                            .thenComparing(p -> p.getFileName().toString()))
                    .collect(Collectors.toList());
        }

        if (bpmnFiles.isEmpty()) {
            System.out.println("No BPMN files found in: " + config.bpmnDir);
            return;
        }

        System.out.println("Found " + bpmnFiles.size() + " BPMN file(s).");

        int accepted = 0;
        int rejected = 0;
        int inconclusive = 0;
        for (Path bpmnFile : bpmnFiles) {
            System.out.println("\nProcessing " + bpmnFile.getFileName() + " ...");

            BpmnProcessModel model;
            try {
                model = parser.parse(bpmnFile);
                validator.validate(model);
            } catch (RuntimeCompatibilityValidator.InconclusiveException ex) {
                inconclusive++;
                System.err.println("  INCONCLUSIVE: " + bpmnFile.getFileName() + ": " + ex.getMessage());
                if (!config.continueOnError) throw ex;
                continue;
            } catch (Exception ex) {
                rejected++;
                System.err.println("  REJECTED: " + bpmnFile.getFileName() + ": " + ex.getMessage());
                if (!config.continueOnError) throw ex;
                continue;
            }
            accepted++;
            System.out.println("  ACCEPTED (structural and runtime compatibility validation): " + bpmnFile.getFileName());
            if (config.validateOnly) continue;

            String baseName = stripExtension(bpmnFile.getFileName().toString());
            String packageToken = NameUtils.toPackageToken(baseName);
            String artifactId = packageToken + "-chaincode-v2";
            Path contractProjectDir = config.outputDir.resolve(packageToken + "-chaincode-v2");

            FabricContractProjectGeneratorV2.GeneratedContractInfo info = codeGenerator.generate(
                    model,
                    contractProjectDir,
                    config.basePackage,
                    packageToken,
                    artifactId);

            System.out.println("  Chaincode project: " + info.getProjectDir());
            System.out.println("  Contract class: " + info.getPackageName() + "." + info.getContractClassName());

            if (config.simulate) {
                List<String> simulationOutput = simulationHarness.runDefaultScenarios(model, bpmnFile.getFileName().toString());
                for (String line : simulationOutput) {
                    System.out.println(line);
                }
            }
        }

        System.out.println("\nValidation summary: accepted=" + accepted + ", rejected=" + rejected + ", inconclusive=" + inconclusive);
        if (rejected > 0 || inconclusive > 0) throw new IllegalStateException("One or more BPMN inputs were rejected or inconclusive.");
        System.out.println(config.validateOnly ? "Validation completed." : "Generation completed.");
    }

    private static String stripExtension(final String fileName) {
        int idx = fileName.lastIndexOf('.');
        if (idx <= 0) {
            return fileName;
        }
        return fileName.substring(0, idx);
    }

    private static class Config {
        private final Path bpmnDir;
        private final Path outputDir;
        private final String basePackage;
        private final boolean simulate;
        private final boolean validateOnly;
        private final boolean continueOnError;

        private Config(final Path bpmnDir, final Path outputDir, final String basePackage, final boolean simulate, final boolean validateOnly, final boolean continueOnError) {
            this.bpmnDir = bpmnDir;
            this.outputDir = outputDir;
            this.basePackage = basePackage;
            this.simulate = simulate;
            this.validateOnly = validateOnly;
            this.continueOnError = continueOnError;
        }

        private static Config fromArgs(final String[] args) {
            Path bpmnDir = Paths.get("..", "bpmn").toAbsolutePath().normalize();
            Path outputDir = Paths.get("..", "generated-contracts").toAbsolutePath().normalize();
            String basePackage = "org.example.generated.v2";
            boolean simulate = false;
            boolean validateOnly = false;
            boolean continueOnError = false;

            for (int i = 0; i < args.length; i++) {
                String arg = args[i];
                switch (arg) {
                    case "--bpmnDir":
                        requireValue(args, i, arg);
                        bpmnDir = Paths.get(args[++i]).toAbsolutePath().normalize();
                        break;
                    case "--outDir":
                        requireValue(args, i, arg);
                        outputDir = Paths.get(args[++i]).toAbsolutePath().normalize();
                        break;
                    case "--basePackage":
                        requireValue(args, i, arg);
                        basePackage = args[++i];
                        break;
                    case "--validateOnly":
                        validateOnly = true;
                        break;
                    case "--continueOnError":
                        continueOnError = true;
                        break;
                    case "--simulate":
                        simulate = true;
                        break;
                    default:
                        throw new IllegalArgumentException(
                                "Unknown argument: " + arg
                                        + "\nUsage: --bpmnDir <path> --outDir <path> --basePackage <package> [--simulate] [--validateOnly] [--continueOnError]");
                }
            }

            if (validateOnly && simulate) throw new IllegalArgumentException("--validateOnly and --simulate cannot be combined.");
            return new Config(bpmnDir, outputDir, basePackage, simulate, validateOnly, continueOnError);
        }

        private static void requireValue(final String[] args, final int i, final String arg) {
            if (i + 1 >= args.length) {
                throw new IllegalArgumentException("Missing value for argument: " + arg);
            }
        }
    }
}
