package org.example.generated.v2.ar009;

import com.owlike.genson.Genson;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ProcessStateSerializationTest {
    private static final Genson GENSON = new Genson();

    private ProcessState state(boolean reverse) {
        ProcessState state = new ProcessState();
        state.setProcessId("serialization-test");
        state.getActiveNodeIds().add("TN02");
        state.getCompletedTaskIds().addAll(Arrays.asList("TN07", "TN03"));
        Map<String, String> metadata = new LinkedHashMap<>();
        Map<String, List<String>> arrivals = new LinkedHashMap<>();
        for (String key : reverse ? List.of("z", "a") : List.of("a", "z")) {
            metadata.put(key, "true");
            arrivals.put(key, new ArrayList<>(List.of("TN07", "TN03")));
        }
        state.setMetadata(metadata);
        state.setJoinArrivals(arrivals);
        return state;
    }

    @Test
    void mapInsertionOrderDoesNotChangeSerializedState() {
        ProcessState first = state(false);
        ProcessState second = state(true);
        assertInstanceOf(TreeMap.class, first.getMetadata());
        assertInstanceOf(TreeMap.class, first.getJoinArrivals());
        assertEquals(List.of("a", "z"), new ArrayList<>(second.getMetadata().keySet()));
        assertEquals(List.of("a", "z"), new ArrayList<>(second.getJoinArrivals().keySet()));
        assertEquals(GENSON.serialize(first), GENSON.serialize(second));
        assertEquals(List.of("TN07", "TN03"), second.getJoinArrivals().get("a"));
        assertEquals(List.of("TN07", "TN03"), second.getCompletedTaskIds());
    }

    @Test
    void roundTripWithNormalizationPreservesState() {
        String original = GENSON.serialize(state(true));
        ProcessState loaded = GENSON.deserialize(original, ProcessState.class);
        // Same normalization as generated loadState().
        loaded.setJoinArrivals(loaded.getJoinArrivals());
        loaded.setMetadata(loaded.getMetadata());
        assertInstanceOf(TreeMap.class, loaded.getJoinArrivals());
        assertInstanceOf(TreeMap.class, loaded.getMetadata());
        assertEquals(original, GENSON.serialize(loaded));
    }

    @Test
    void nullMapsBecomeEmptyOrderedMaps() {
        ProcessState state = new ProcessState();
        state.setMetadata(null);
        state.setJoinArrivals(null);
        assertInstanceOf(TreeMap.class, state.getMetadata());
        assertInstanceOf(TreeMap.class, state.getJoinArrivals());
        assertTrue(state.getMetadata().isEmpty());
        assertTrue(state.getJoinArrivals().isEmpty());
    }
}
