package com.bpmntosmartc.generator.v2.validation;

import com.bpmntosmartc.generator.v2.parser.BpmnParser;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

class GraphValidatorTest {
    private void validate(String file) throws Exception {
        Path path = Path.of("src/test/resources/bpmn", file + ".bpmn");
        new BpmnValidator().validateStructure(new BpmnParser().parse(path));
    }
    @ParameterizedTest
    @ValueSource(strings = {"ValidLinear", "Ar035-xor-and", "Ar040-duplicate-predecessor"})
    void acceptsStructurallyValidModels(String file) {
        assertDoesNotThrow(() -> validate(file));
    }
    @ParameterizedTest
    @CsvSource({"Ar036-cycle,GV03", "Ar037-unreachable,GV01", "Ar038-no-end,GV02",
        "InvalidTaskDegree,GV04", "InvalidStartDegree,GV05", "MixedXor,GV05"})
    void rejectsInvalidGraphs(String file, String code) {
        var ex = assertThrows(IllegalArgumentException.class, () -> validate(file));
        assertTrue(ex.getMessage().contains(code), ex.getMessage());
    }
    @Test
    void invalidReferencesFailBeforeGraphAnalysis() {
        var ex = assertThrows(IllegalArgumentException.class, () -> validate("InvalidReference"));
        assertTrue(ex.getMessage().contains("targetRef not found"));
        assertFalse(ex.getMessage().contains("GV0"));
    }
    @Test
    void invalidParallelGatewayFailsLocalValidation() {
        var ex = assertThrows(IllegalArgumentException.class, () -> validate("Ar039-invalid-and"));
        assertTrue(ex.getMessage().contains("parallelGateway must be split"));
        assertFalse(ex.getMessage().contains("GV0"));
    }
}
