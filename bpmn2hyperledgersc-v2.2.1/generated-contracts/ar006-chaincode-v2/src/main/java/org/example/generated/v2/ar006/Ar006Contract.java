package org.example.generated.v2.ar006;

import com.owlike.genson.Genson;
import com.owlike.genson.GenericType;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.TreeMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.hyperledger.fabric.contract.Context;
import org.hyperledger.fabric.contract.ContractInterface;
import org.hyperledger.fabric.contract.annotation.Contract;
import org.hyperledger.fabric.contract.annotation.Default;
import org.hyperledger.fabric.contract.annotation.Info;
import org.hyperledger.fabric.contract.annotation.Transaction;
import org.hyperledger.fabric.shim.ChaincodeException;

@Contract(name = "Ar006", info = @Info(
        title = "Ar006",
        description = "Generated from BPMN process Process_hexs7x2",
        version = "2.0.0"))
@Default
public class Ar006Contract implements ContractInterface {
    private static final Genson GENSON = new Genson();
    private static final GenericType<Map<String, String>> MAP_TYPE = new GenericType<Map<String, String>>() {};
    private static final String PROCESS_KEY_PREFIX = "PROC_V2_";
    private static final String START_EVENT_ID = "StartEvent_1";

    private static final Map<String, String> NODE_TYPE = new LinkedHashMap<>();
    private static final Map<String, String> NODE_LABEL = new LinkedHashMap<>();
    private static final Set<String> TASK_IDS = new LinkedHashSet<>();
    private static final Set<String> END_EVENT_IDS = new LinkedHashSet<>();
    private static final Map<String, List<String>> OUTGOING_FLOW_IDS = new LinkedHashMap<>();
    private static final Map<String, List<String>> INCOMING_NODE_IDS = new LinkedHashMap<>();
    private static final Map<String, String> FLOW_TARGET = new LinkedHashMap<>();
    private static final Map<String, String> FLOW_CONDITION_VAR = new LinkedHashMap<>();
    private static final Map<String, String> FLOW_CONDITION_EXPECTED = new LinkedHashMap<>();
    private static final Map<String, String> EXCLUSIVE_DEFAULT_FLOW = new LinkedHashMap<>();

    static {
        NODE_TYPE.put("StartEvent_1", "startEvent");
        NODE_LABEL.put("StartEvent_1", "Start");
        NODE_TYPE.put("TA01", "task");
        NODE_LABEL.put("TA01", "Task1");
        TASK_IDS.add("TA01");
        NODE_TYPE.put("PGW01", "parallelGateway");
        NODE_LABEL.put("PGW01", "PGW01");
        NODE_TYPE.put("TA02", "task");
        NODE_LABEL.put("TA02", "Task2");
        TASK_IDS.add("TA02");
        NODE_TYPE.put("TA03", "task");
        NODE_LABEL.put("TA03", "Task3");
        TASK_IDS.add("TA03");
        NODE_TYPE.put("TA04", "task");
        NODE_LABEL.put("TA04", "Task4");
        TASK_IDS.add("TA04");
        NODE_TYPE.put("PGW02", "parallelGateway");
        NODE_LABEL.put("PGW02", "PGW02");
        NODE_TYPE.put("PGW03", "parallelGateway");
        NODE_LABEL.put("PGW03", "PGW03");
        NODE_TYPE.put("TA05", "task");
        NODE_LABEL.put("TA05", "Task5");
        TASK_IDS.add("TA05");
        NODE_TYPE.put("TA06", "task");
        NODE_LABEL.put("TA06", "Task6");
        TASK_IDS.add("TA06");
        NODE_TYPE.put("PGW04", "parallelGateway");
        NODE_LABEL.put("PGW04", "PGW04");
        NODE_TYPE.put("Event_End", "endEvent");
        NODE_LABEL.put("Event_End", "End");
        END_EVENT_IDS.add("Event_End");
        OUTGOING_FLOW_IDS.computeIfAbsent("StartEvent_1", k -> new ArrayList<>()).add("F01");
        INCOMING_NODE_IDS.computeIfAbsent("TA01", k -> new ArrayList<>()).add("StartEvent_1");
        FLOW_TARGET.put("F01", "TA01");
        OUTGOING_FLOW_IDS.computeIfAbsent("TA01", k -> new ArrayList<>()).add("Flow_0ha86ct");
        INCOMING_NODE_IDS.computeIfAbsent("PGW01", k -> new ArrayList<>()).add("TA01");
        FLOW_TARGET.put("Flow_0ha86ct", "PGW01");
        OUTGOING_FLOW_IDS.computeIfAbsent("PGW01", k -> new ArrayList<>()).add("Flow_1g1mt51");
        INCOMING_NODE_IDS.computeIfAbsent("TA02", k -> new ArrayList<>()).add("PGW01");
        FLOW_TARGET.put("Flow_1g1mt51", "TA02");
        OUTGOING_FLOW_IDS.computeIfAbsent("PGW01", k -> new ArrayList<>()).add("Flow_1ccykrc");
        INCOMING_NODE_IDS.computeIfAbsent("TA03", k -> new ArrayList<>()).add("PGW01");
        FLOW_TARGET.put("Flow_1ccykrc", "TA03");
        OUTGOING_FLOW_IDS.computeIfAbsent("PGW01", k -> new ArrayList<>()).add("Flow_14eb6f6");
        INCOMING_NODE_IDS.computeIfAbsent("TA04", k -> new ArrayList<>()).add("PGW01");
        FLOW_TARGET.put("Flow_14eb6f6", "TA04");
        OUTGOING_FLOW_IDS.computeIfAbsent("TA03", k -> new ArrayList<>()).add("Flow_18xt83o");
        INCOMING_NODE_IDS.computeIfAbsent("PGW02", k -> new ArrayList<>()).add("TA03");
        FLOW_TARGET.put("Flow_18xt83o", "PGW02");
        OUTGOING_FLOW_IDS.computeIfAbsent("TA02", k -> new ArrayList<>()).add("Flow_0gi59h2");
        INCOMING_NODE_IDS.computeIfAbsent("PGW02", k -> new ArrayList<>()).add("TA02");
        FLOW_TARGET.put("Flow_0gi59h2", "PGW02");
        OUTGOING_FLOW_IDS.computeIfAbsent("TA04", k -> new ArrayList<>()).add("Flow_17z9wib");
        INCOMING_NODE_IDS.computeIfAbsent("PGW02", k -> new ArrayList<>()).add("TA04");
        FLOW_TARGET.put("Flow_17z9wib", "PGW02");
        OUTGOING_FLOW_IDS.computeIfAbsent("PGW02", k -> new ArrayList<>()).add("Flow_1bpt3da");
        INCOMING_NODE_IDS.computeIfAbsent("PGW03", k -> new ArrayList<>()).add("PGW02");
        FLOW_TARGET.put("Flow_1bpt3da", "PGW03");
        OUTGOING_FLOW_IDS.computeIfAbsent("PGW03", k -> new ArrayList<>()).add("Flow_0rct2qw");
        INCOMING_NODE_IDS.computeIfAbsent("TA05", k -> new ArrayList<>()).add("PGW03");
        FLOW_TARGET.put("Flow_0rct2qw", "TA05");
        OUTGOING_FLOW_IDS.computeIfAbsent("PGW03", k -> new ArrayList<>()).add("Flow_04s3g72");
        INCOMING_NODE_IDS.computeIfAbsent("TA06", k -> new ArrayList<>()).add("PGW03");
        FLOW_TARGET.put("Flow_04s3g72", "TA06");
        OUTGOING_FLOW_IDS.computeIfAbsent("TA06", k -> new ArrayList<>()).add("Flow_1r3tn6d");
        INCOMING_NODE_IDS.computeIfAbsent("PGW04", k -> new ArrayList<>()).add("TA06");
        FLOW_TARGET.put("Flow_1r3tn6d", "PGW04");
        OUTGOING_FLOW_IDS.computeIfAbsent("TA05", k -> new ArrayList<>()).add("Flow_0ovy1sr");
        INCOMING_NODE_IDS.computeIfAbsent("PGW04", k -> new ArrayList<>()).add("TA05");
        FLOW_TARGET.put("Flow_0ovy1sr", "PGW04");
        OUTGOING_FLOW_IDS.computeIfAbsent("PGW04", k -> new ArrayList<>()).add("Flow_0dizl6c");
        INCOMING_NODE_IDS.computeIfAbsent("Event_End", k -> new ArrayList<>()).add("PGW04");
        FLOW_TARGET.put("Flow_0dizl6c", "Event_End");
    }

    @Transaction(intent = Transaction.TYPE.SUBMIT)
    public ProcessState CreateProcess(final Context ctx, final String processId) {
        String key = stateKey(processId);
        String existing = ctx.getStub().getStringState(key);
        if (existing != null && !existing.isEmpty()) {
            throw new ChaincodeException("Process already exists: " + processId);
        }

        ProcessState state = new ProcessState();
        state.setProcessId(processId);

        ArrayDeque<Transition> queue = new ArrayDeque<>();
        queue.add(new Transition("__INIT__", START_EVENT_ID));
        processQueue(state, queue);
        refreshEndedFlag(state);
        saveState(ctx, state);
        return state;
    }

    @Transaction(intent = Transaction.TYPE.EVALUATE)
    public ProcessState ReadProcess(final Context ctx, final String processId) {
        return loadState(ctx, processId);
    }

    @Transaction(intent = Transaction.TYPE.SUBMIT)
    public ProcessState CompleteActivity(
            final Context ctx,
            final String processId,
            final String activityId,
            final String metadataJson) {
        return completeTask(ctx, processId, activityId, metadataJson);
    }

    @Transaction(intent = Transaction.TYPE.SUBMIT)
    public ProcessState completeTA01Task1(
            final Context ctx,
            final String processId,
            final String metadataJson) {
        return completeTask(ctx, processId, "TA01", metadataJson);
    }

    @Transaction(intent = Transaction.TYPE.SUBMIT)
    public ProcessState completeTA02Task2(
            final Context ctx,
            final String processId,
            final String metadataJson) {
        return completeTask(ctx, processId, "TA02", metadataJson);
    }

    @Transaction(intent = Transaction.TYPE.SUBMIT)
    public ProcessState completeTA03Task3(
            final Context ctx,
            final String processId,
            final String metadataJson) {
        return completeTask(ctx, processId, "TA03", metadataJson);
    }

    @Transaction(intent = Transaction.TYPE.SUBMIT)
    public ProcessState completeTA04Task4(
            final Context ctx,
            final String processId,
            final String metadataJson) {
        return completeTask(ctx, processId, "TA04", metadataJson);
    }

    @Transaction(intent = Transaction.TYPE.SUBMIT)
    public ProcessState completeTA05Task5(
            final Context ctx,
            final String processId,
            final String metadataJson) {
        return completeTask(ctx, processId, "TA05", metadataJson);
    }

    @Transaction(intent = Transaction.TYPE.SUBMIT)
    public ProcessState completeTA06Task6(
            final Context ctx,
            final String processId,
            final String metadataJson) {
        return completeTask(ctx, processId, "TA06", metadataJson);
    }

    @Transaction(intent = Transaction.TYPE.EVALUATE)
    public String GetEnabledActivities(final Context ctx, final String processId) {
        ProcessState state = loadState(ctx, processId);
        List<String> enabled = new ArrayList<>();
        for (String activeNodeId : state.getActiveNodeIds()) {
            if (TASK_IDS.contains(activeNodeId)) {
                enabled.add(activeNodeId);
            }
        }
        return GENSON.serialize(enabled);
    }

    @Transaction(intent = Transaction.TYPE.EVALUATE)
    public boolean IsAtEnd(final Context ctx, final String processId) {
        ProcessState state = loadState(ctx, processId);
        return state.isEnded();
    }

    @Transaction(intent = Transaction.TYPE.EVALUATE)
    public String GetNodeCatalog(final Context ctx) {
        return GENSON.serialize(NODE_LABEL);
    }

    private ProcessState completeTask(
            final Context ctx,
            final String processId,
            final String taskId,
            final String metadataJson) {
        ProcessState state = loadState(ctx, processId);
        requireTaskNode(taskId);
        if (!state.getActiveNodeIds().contains(taskId)) {
            throw new ChaincodeException("Task is not enabled: " + taskId);
        }

        Map<String, String> metadataPatch = parseMetadata(metadataJson);
        validateBooleanPatch(metadataPatch);
        if (!metadataPatch.isEmpty()) {
            state.getMetadata().putAll(metadataPatch);
        }

        state.getActiveNodeIds().remove(taskId);
        if (!state.getCompletedTaskIds().contains(taskId)) {
            state.getCompletedTaskIds().add(taskId);
        }

        ArrayDeque<Transition> queue = new ArrayDeque<>();
        for (String flowId : OUTGOING_FLOW_IDS.getOrDefault(taskId, Collections.emptyList())) {
            queue.add(new Transition(taskId, FLOW_TARGET.get(flowId)));
        }

        processQueue(state, queue);
        refreshEndedFlag(state);
        saveState(ctx, state);
        return state;
    }

    private void processQueue(final ProcessState state, final ArrayDeque<Transition> queue) {
        while (!queue.isEmpty()) {
            Transition transition = queue.removeFirst();
            String targetNodeId = transition.targetNodeId;
            String targetType = NODE_TYPE.get(targetNodeId);
            if (targetType == null) {
                throw new ChaincodeException("Unknown target node: " + targetNodeId);
            }

            switch (targetType) {
                case "startEvent":
                    followAllOutgoing(targetNodeId, queue);
                    break;
                case "task":
                    activateNode(state, targetNodeId);
                    break;
                case "endEvent":
                    activateNode(state, targetNodeId);
                    break;
                case "parallelGateway":
                    handleParallelGateway(state, transition, queue);
                    break;
                case "exclusiveGateway":
                    handleExclusiveGateway(state, targetNodeId, queue);
                    break;
                default:
                    throw new ChaincodeException("Unsupported node type at runtime: " + targetType);
            }
        }
    }

    private void handleParallelGateway(
            final ProcessState state,
            final Transition transition,
            final ArrayDeque<Transition> queue) {
        String gatewayId = transition.targetNodeId;
        List<String> incomingNodes = INCOMING_NODE_IDS.getOrDefault(gatewayId, Collections.emptyList());
        List<String> outgoingFlows = OUTGOING_FLOW_IDS.getOrDefault(gatewayId, Collections.emptyList());

        boolean isSplit = incomingNodes.size() == 1 && outgoingFlows.size() >= 2;
        boolean isJoin = incomingNodes.size() >= 2 && outgoingFlows.size() == 1;

        if (isSplit) {
            followAllOutgoing(gatewayId, queue);
            return;
        }

        if (isJoin) {
            List<String> arrivals = state.getJoinArrivals().computeIfAbsent(gatewayId, ignored -> new ArrayList<>());
            if (!arrivals.contains(transition.sourceNodeId)) {
                arrivals.add(transition.sourceNodeId);
            }

            if (arrivals.containsAll(incomingNodes)) {
                state.getJoinArrivals().remove(gatewayId);
                String outFlow = outgoingFlows.get(0);
                queue.add(new Transition(gatewayId, FLOW_TARGET.get(outFlow)));
            }
            return;
        }

        throw new ChaincodeException("Invalid parallel gateway shape: " + gatewayId);
    }

    private void handleExclusiveGateway(
            final ProcessState state,
            final String gatewayId,
            final ArrayDeque<Transition> queue) {
        List<String> outgoingFlows = OUTGOING_FLOW_IDS.getOrDefault(gatewayId, Collections.emptyList());
        if (outgoingFlows.isEmpty()) {
            throw new ChaincodeException("exclusiveGateway has no outgoing flows: " + gatewayId);
        }

        String selectedFlow = null;
        for (String flowId : outgoingFlows) {
            String variable = FLOW_CONDITION_VAR.get(flowId);
            if (variable == null) {
                continue;
            }
            boolean expected = Boolean.parseBoolean(FLOW_CONDITION_EXPECTED.get(flowId));
            boolean actual = parseBoolean(variable, state.getMetadata().get(variable));
            if (actual == expected) {
                if (selectedFlow != null) {
                    throw new ChaincodeException("Ambiguous exclusive routing at gateway " + gatewayId);
                }
                selectedFlow = flowId;
            }
        }

        if (selectedFlow == null) {
            String defaultFlow = EXCLUSIVE_DEFAULT_FLOW.get(gatewayId);
            if (defaultFlow != null) {
                selectedFlow = defaultFlow;
            }
        }

        if (selectedFlow == null && outgoingFlows.size() == 1) {
            String soleFlow = outgoingFlows.get(0);
            if (!FLOW_CONDITION_VAR.containsKey(soleFlow)) {
                selectedFlow = soleFlow;
            }
        }

        if (selectedFlow == null) {
            throw new ChaincodeException("No route selected at exclusiveGateway " + gatewayId + ". Provide metadata fields required by conditions.");
        }

        queue.add(new Transition(gatewayId, FLOW_TARGET.get(selectedFlow)));
    }

    private void followAllOutgoing(final String sourceNodeId, final ArrayDeque<Transition> queue) {
        for (String flowId : OUTGOING_FLOW_IDS.getOrDefault(sourceNodeId, Collections.emptyList())) {
            queue.add(new Transition(sourceNodeId, FLOW_TARGET.get(flowId)));
        }
    }

    private void activateNode(final ProcessState state, final String nodeId) {
        if (!state.getActiveNodeIds().contains(nodeId)) {
            state.getActiveNodeIds().add(nodeId);
        }
    }

    private void refreshEndedFlag(final ProcessState state) {
        if (state.getActiveNodeIds().isEmpty()) {
            state.setEnded(false);
            return;
        }

        for (String activeNodeId : state.getActiveNodeIds()) {
            if (!END_EVENT_IDS.contains(activeNodeId)) {
                state.setEnded(false);
                return;
            }
        }

        state.setEnded(state.getJoinArrivals().isEmpty());
    }

    private void requireTaskNode(final String nodeId) {
        if (!TASK_IDS.contains(nodeId)) {
            throw new ChaincodeException("Node is not a task/activity: " + nodeId);
        }
    }

    private ProcessState loadState(final Context ctx, final String processId) {
        String data = ctx.getStub().getStringState(stateKey(processId));
        if (data == null || data.isEmpty()) {
            throw new ChaincodeException("Process does not exist: " + processId);
        }

        ProcessState state = GENSON.deserialize(data, ProcessState.class);
        if (state.getActiveNodeIds() == null) {
            state.setActiveNodeIds(new ArrayList<>());
        }
        if (state.getCompletedTaskIds() == null) {
            state.setCompletedTaskIds(new ArrayList<>());
        }
        // Normalize maps even when the JSON deserializer returns unordered maps.
        state.setJoinArrivals(state.getJoinArrivals());
        state.setMetadata(state.getMetadata());
        return state;
    }

    private void saveState(final Context ctx, final ProcessState state) {
        ctx.getStub().putStringState(stateKey(state.getProcessId()), GENSON.serialize(state));
    }

    private static String stateKey(final String processId) {
        return PROCESS_KEY_PREFIX + processId;
    }

    private Map<String, String> parseMetadata(final String metadataJson) {
        if (metadataJson == null || metadataJson.isBlank()) {
            return new TreeMap<>();
        }
        try {
            return new TreeMap<>(GENSON.deserialize(metadataJson, MAP_TYPE));
        } catch (Exception ex) {
            throw new ChaincodeException("metadataJson must be a valid JSON object of string values.", ex);
        }
    }

    private static void validateBooleanPatch(final Map<String, String> patch) {
        for (String variable : FLOW_CONDITION_VAR.values()) {
            if (patch.containsKey(variable)) {
                parseBoolean(variable, patch.get(variable));
            }
        }
    }

    private static boolean parseBoolean(final String variable, final String value) {
        if (value == null) {
            throw new ChaincodeException("Missing or null Boolean value for " + variable);
        }
        switch (value.trim().toLowerCase(Locale.ROOT)) {
            case "true": case "1": case "yes": case "on":
                return true;
            case "false": case "0": case "no": case "off":
                return false;
            default:
                throw new ChaincodeException("Invalid Boolean value for " + variable + ": " + value);
        }
    }

    private static class Transition {
        private final String sourceNodeId;
        private final String targetNodeId;

        private Transition(final String sourceNodeId, final String targetNodeId) {
            this.sourceNodeId = sourceNodeId;
            this.targetNodeId = targetNodeId;
        }
    }
}
