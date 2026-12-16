package org.example.generated.v2.ar007;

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

@Contract(name = "Ar007", info = @Info(
        title = "Ar007",
        description = "Generated from BPMN process Process_hsuippg",
        version = "2.0.0"))
@Default
public class Ar007Contract implements ContractInterface {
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
        NODE_TYPE.put("TN01", "task");
        NODE_LABEL.put("TN01", "Task1");
        TASK_IDS.add("TN01");
        NODE_TYPE.put("GW01", "exclusiveGateway");
        NODE_LABEL.put("GW01", "GW01");
        EXCLUSIVE_DEFAULT_FLOW.put("GW01", "Flow_Default");
        NODE_TYPE.put("TN02", "task");
        NODE_LABEL.put("TN02", "Task2");
        TASK_IDS.add("TN02");
        NODE_TYPE.put("TN03", "task");
        NODE_LABEL.put("TN03", "Task3");
        TASK_IDS.add("TN03");
        NODE_TYPE.put("GW02", "exclusiveGateway");
        NODE_LABEL.put("GW02", "GW02");
        NODE_TYPE.put("End1", "endEvent");
        NODE_LABEL.put("End1", "End1");
        END_EVENT_IDS.add("End1");
        NODE_TYPE.put("End2", "endEvent");
        NODE_LABEL.put("End2", "End2");
        END_EVENT_IDS.add("End2");
        NODE_TYPE.put("TN04", "task");
        NODE_LABEL.put("TN04", "Task4");
        TASK_IDS.add("TN04");
        OUTGOING_FLOW_IDS.computeIfAbsent("StartEvent_1", k -> new ArrayList<>()).add("Flow_1");
        INCOMING_NODE_IDS.computeIfAbsent("TN01", k -> new ArrayList<>()).add("StartEvent_1");
        FLOW_TARGET.put("Flow_1", "TN01");
        OUTGOING_FLOW_IDS.computeIfAbsent("TN01", k -> new ArrayList<>()).add("Flow_2");
        INCOMING_NODE_IDS.computeIfAbsent("GW01", k -> new ArrayList<>()).add("TN01");
        FLOW_TARGET.put("Flow_2", "GW01");
        OUTGOING_FLOW_IDS.computeIfAbsent("GW01", k -> new ArrayList<>()).add("Flow_Yes");
        INCOMING_NODE_IDS.computeIfAbsent("TN02", k -> new ArrayList<>()).add("GW01");
        FLOW_TARGET.put("Flow_Yes", "TN02");
        FLOW_CONDITION_VAR.put("Flow_Yes", "isYes");
        FLOW_CONDITION_EXPECTED.put("Flow_Yes", "true");
        OUTGOING_FLOW_IDS.computeIfAbsent("GW01", k -> new ArrayList<>()).add("Flow_No");
        INCOMING_NODE_IDS.computeIfAbsent("TN03", k -> new ArrayList<>()).add("GW01");
        FLOW_TARGET.put("Flow_No", "TN03");
        FLOW_CONDITION_VAR.put("Flow_No", "isNo");
        FLOW_CONDITION_EXPECTED.put("Flow_No", "true");
        OUTGOING_FLOW_IDS.computeIfAbsent("TN02", k -> new ArrayList<>()).add("Flow_6");
        INCOMING_NODE_IDS.computeIfAbsent("GW02", k -> new ArrayList<>()).add("TN02");
        FLOW_TARGET.put("Flow_6", "GW02");
        OUTGOING_FLOW_IDS.computeIfAbsent("GW02", k -> new ArrayList<>()).add("Flow_7");
        INCOMING_NODE_IDS.computeIfAbsent("TN04", k -> new ArrayList<>()).add("GW02");
        FLOW_TARGET.put("Flow_7", "TN04");
        OUTGOING_FLOW_IDS.computeIfAbsent("GW01", k -> new ArrayList<>()).add("Flow_Default");
        INCOMING_NODE_IDS.computeIfAbsent("GW02", k -> new ArrayList<>()).add("GW01");
        FLOW_TARGET.put("Flow_Default", "GW02");
        OUTGOING_FLOW_IDS.computeIfAbsent("TN03", k -> new ArrayList<>()).add("Flow_8");
        INCOMING_NODE_IDS.computeIfAbsent("End2", k -> new ArrayList<>()).add("TN03");
        FLOW_TARGET.put("Flow_8", "End2");
        OUTGOING_FLOW_IDS.computeIfAbsent("TN04", k -> new ArrayList<>()).add("Flow_9");
        INCOMING_NODE_IDS.computeIfAbsent("End1", k -> new ArrayList<>()).add("TN04");
        FLOW_TARGET.put("Flow_9", "End1");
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
    public ProcessState completeTN01Task1(
            final Context ctx,
            final String processId,
            final String metadataJson) {
        return completeTask(ctx, processId, "TN01", metadataJson);
    }

    @Transaction(intent = Transaction.TYPE.SUBMIT)
    public ProcessState completeTN02Task2(
            final Context ctx,
            final String processId,
            final String metadataJson) {
        return completeTask(ctx, processId, "TN02", metadataJson);
    }

    @Transaction(intent = Transaction.TYPE.SUBMIT)
    public ProcessState completeTN03Task3(
            final Context ctx,
            final String processId,
            final String metadataJson) {
        return completeTask(ctx, processId, "TN03", metadataJson);
    }

    @Transaction(intent = Transaction.TYPE.SUBMIT)
    public ProcessState completeTN04Task4(
            final Context ctx,
            final String processId,
            final String metadataJson) {
        return completeTask(ctx, processId, "TN04", metadataJson);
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
