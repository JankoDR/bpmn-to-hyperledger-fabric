package com.bpmntosmartc.generator.v2.validation;

import com.bpmntosmartc.generator.v2.model.BpmnProcessModel;
import com.bpmntosmartc.generator.v2.parser.BpmnParser;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

class RuntimeCompatibilityValidatorTest {
    private BpmnProcessModel model(String file) throws Exception {
        return new BpmnParser().parse(Path.of("src/test/resources/bpmn", file + ".bpmn"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"runtime/Ar006", "runtime/Ar007", "runtime/Ar009",
        "ValidLinear", "runtime/ValidNestedAnd", "runtime/ValidXorInsideAnd", "runtime/ValidDistinctEnds"})
    void acceptsCompatibleTopologies(String file) {
        assertDoesNotThrow(() -> new BpmnValidator().validate(model(file)));
    }

    @ParameterizedTest
    @CsvSource({"runtime/Ar034,RC03,TN03", "Ar035-xor-and,RC04,J",
        "Ar040-duplicate-predecessor,RC02,J", "runtime/InvalidPartialNestedJoin,RC04,J",
        "runtime/InvalidRepeatedEnd,RC01,E", "runtime/PotentialCorrelatedChoices,RC03,M"})
    void rejectsPotentiallyIncompatibleTopologies(String file, String code, String node) throws Exception {
        BpmnProcessModel m = model(file);
        assertDoesNotThrow(() -> new BpmnValidator().validateStructure(m));
        var ex = assertThrows(IllegalArgumentException.class, () -> new BpmnValidator().validate(m));
        assertFalse(ex instanceof RuntimeCompatibilityValidator.InconclusiveException);
        assertTrue(ex.getMessage().contains(code), ex.getMessage());
        assertTrue(ex.getMessage().contains(node), ex.getMessage());
    }

    @Test
    void nodeBudgetExhaustionIsInconclusive() throws Exception {
        BpmnProcessModel m = model("ValidLinear");
        new BpmnValidator().validateStructure(m);
        var ex = assertThrows(RuntimeCompatibilityValidator.InconclusiveException.class,
                () -> new RuntimeCompatibilityValidator(1, 100).validate(m));
        assertTrue(ex.getMessage().contains("RC06"));
        assertTrue(ex.getMessage().contains("node visits"));
    }

    @Test
    void defaultBudgetBlocksLargeRoutingSpace() throws Exception {
        BpmnProcessModel m = model("limits/InconclusiveBranchBudget");
        new BpmnValidator().validateStructure(m);
        var ex = assertThrows(RuntimeCompatibilityValidator.InconclusiveException.class,
                () -> new BpmnValidator().validate(m));
        assertTrue(ex.getMessage().contains("RC06"));
    }

    @Test
    void branchBudgetExhaustionIsInconclusive() throws Exception {
        BpmnProcessModel m = model("runtime/Ar007");
        new BpmnValidator().validateStructure(m);
        var ex = assertThrows(RuntimeCompatibilityValidator.InconclusiveException.class,
                () -> new RuntimeCompatibilityValidator(1000, 1).validate(m));
        assertTrue(ex.getMessage().contains("RC06"));
        assertTrue(ex.getMessage().contains("branch states"));
    }
}
