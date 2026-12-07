package com.bpmntosmartc.generator.v2.simulation;

import com.bpmntosmartc.generator.v2.parser.BpmnParser;
import java.nio.file.Path;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StrictBooleanSimulationTest {
    private ProcessSimulationHarness.Engine engine(String model) throws Exception {
        var engine = new ProcessSimulationHarness.Engine(new BpmnParser().parse(
                Path.of("src/test/resources/bpmn/runtime", model + ".bpmn")));
        engine.start();
        return engine;
    }
    @Test void explicitAliases() {
        for (String value : new String[]{"true", "1", "yes", "on", " TRUE "})
            assertTrue(ProcessSimulationHarness.parseBoolean("flag", value));
        for (String value : new String[]{"false", "0", "no", "off", " FALSE "})
            assertFalse(ProcessSimulationHarness.parseBoolean("flag", value));
    }
    @Test void invalidAliases() {
        for (String value : new String[]{null, "", "  ", "INVALID", "123"})
            assertThrows(IllegalStateException.class, () -> ProcessSimulationHarness.parseBoolean("flag", value));
    }
    @Test void invalidAr007DoesNotMutateState() throws Exception {
        var e = engine("Ar007");
        var ex = assertThrows(IllegalStateException.class, () -> e.completeTask("TN01", Map.of("isYes", "INVALID", "isNo", "false")));
        assertTrue(ex.getMessage().contains("isYes"));
        assertEquals(List.of("TN01"), e.activeNodeIds());
        assertTrue(e.metadata().isEmpty());
        assertFalse(e.isEnded());
    }
    @Test void missingAr007DoesNotMutateState() throws Exception {
        var e = engine("Ar007");
        var ex = assertThrows(IllegalStateException.class, () -> e.completeTask("TN01", Map.of("isYes", "false")));
        assertTrue(ex.getMessage().contains("isNo"));
        assertEquals(List.of("TN01"), e.activeNodeIds());
        assertTrue(e.metadata().isEmpty());
    }
    @Test void explicitNullRejected() throws Exception {
        var e = engine("Ar007");
        Map<String,String> patch = new HashMap<>();
        patch.put("isYes", null); patch.put("isNo", "false");
        assertThrows(IllegalStateException.class, () -> e.completeTask("TN01", patch));
        assertEquals(List.of("TN01"), e.activeNodeIds());
        assertTrue(e.metadata().isEmpty());
    }
    @Test void happyAr007() throws Exception {
        var e = engine("Ar007");
        e.completeTask("TN01", Map.of("isYes", "true", "isNo", "false"));
        assertEquals(List.of("TN02"), e.activeNodeIds());
        e.completeTask("TN02", Map.of()); e.completeTask("TN04", Map.of());
        assertTrue(e.isEnded()); assertEquals(List.of("End1"), e.activeNodeIds());
    }
    @Test void noAr007() throws Exception {
        var e = engine("Ar007");
        e.completeTask("TN01", Map.of("isYes", "false", "isNo", "true"));
        assertEquals(List.of("TN03"), e.activeNodeIds());
        e.completeTask("TN03", Map.of()); assertTrue(e.isEnded());
        assertEquals(List.of("End2"), e.activeNodeIds());
    }
    @Test void defaultAr007AndOrdinaryMetadata() throws Exception {
        var e = engine("Ar007");
        e.completeTask("TN01", Map.of("isYes", "off", "isNo", "no", "comment", "INVALID"));
        assertEquals(List.of("TN04"), e.activeNodeIds());
        assertEquals("INVALID", e.metadata().get("comment"));
        e.completeTask("TN04", Map.of()); assertTrue(e.isEnded());
    }
    @Test void ambiguousAr007RollsBack() throws Exception {
        var e = engine("Ar007");
        assertThrows(IllegalStateException.class, () -> e.completeTask("TN01", Map.of("isYes", "true", "isNo", "true")));
        assertEquals(List.of("TN01"), e.activeNodeIds()); assertTrue(e.metadata().isEmpty());
    }
    @Test void ar009RetainsPreviouslySuppliedBoolean() throws Exception {
        var e = engine("Ar009");
        e.completeTask("TN01", Map.of("isLarger", "false", "isSmaller", "true", "isYes", "true"));
        e.completeTask("TN03", Map.of()); e.completeTask("TN06", Map.of()); e.completeTask("TN07", Map.of());
        assertEquals(List.of("TN04"), e.activeNodeIds());
        e.completeTask("TN04", Map.of()); assertTrue(e.isEnded());
    }
    @Test void ar009MissingLaterBooleanRollsBackJoin() throws Exception {
        var e = engine("Ar009");
        e.completeTask("TN01", Map.of("isLarger", "false", "isSmaller", "true"));
        e.completeTask("TN03", Map.of()); e.completeTask("TN06", Map.of());
        assertThrows(IllegalStateException.class, () -> e.completeTask("TN07", Map.of()));
        assertEquals(List.of("TN07"), e.activeNodeIds());
        assertFalse(e.metadata().containsKey("isYes"));
        e.completeTask("TN07", Map.of("isYes", "false"));
        assertEquals(List.of("TN05"), e.activeNodeIds()); e.completeTask("TN05", Map.of()); assertTrue(e.isEnded());
    }
    @Test void ar009InvalidFutureBooleanRejectedImmediately() throws Exception {
        var e = engine("Ar009");
        assertThrows(IllegalStateException.class, () -> e.completeTask("TN01", Map.of("isLarger", "false", "isSmaller", "true", "isYes", "INVALID")));
        assertEquals(List.of("TN01"), e.activeNodeIds()); assertTrue(e.metadata().isEmpty());
    }
}
