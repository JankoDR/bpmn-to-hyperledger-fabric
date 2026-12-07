package com.bpmntosmartc.generator.v2.validation;

import com.bpmntosmartc.generator.v2.model.*;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Conservative, data-independent topology analysis of the acyclic subset.
 * Call after local and global structural validation. This is not a runtime
 * simulator: XOR choices are over-approximated and task schedules are not
 * enumerated. Unknown (budget exhaustion) never counts as acceptance.
 */
public final class RuntimeCompatibilityValidator {
    private static final long DEFAULT_MAX_NODE_VISITS = 1_000_000L;
    private static final int DEFAULT_MAX_BRANCHES = 10_000;
    private final long maxNodeVisits;
    private final int maxBranches;

    public RuntimeCompatibilityValidator() {
        this(DEFAULT_MAX_NODE_VISITS, DEFAULT_MAX_BRANCHES);
    }

    // Smaller budgets permit reproducible boundary tests.
    RuntimeCompatibilityValidator(long maxNodeVisits, int maxBranches) {
        if (maxNodeVisits < 1 || maxBranches < 1) {
            throw new IllegalArgumentException("Analysis budgets must be positive.");
        }
        this.maxNodeVisits = maxNodeVisits;
        this.maxBranches = maxBranches;
    }

    public void validate(final BpmnProcessModel model) {
        List<BpmnNode> order = topologicalOrder(model);
        Map<String, Integer> flowIndex = new HashMap<>();
        for (BpmnFlow flow : model.getFlows()) flowIndex.put(flow.getId(), flowIndex.size());

        // The current chaincode records join arrivals by predecessor node ID,
        // not sequence-flow ID. Reject duplicate predecessor IDs unconditionally.
        for (BpmnNode node : order) {
            if (!isJoin(model, node)) continue;
            Set<String> seen = new HashSet<>();
            for (BpmnFlow flow : model.incoming(node.getId())) {
                if (!seen.add(flow.getSourceRef())) {
                    throw rejection("RC02: AND join " + node.getId()
                            + " has more than one incoming flow from predecessor "
                            + flow.getSourceRef() + "; the runtime cannot distinguish these arrivals.");
                }
            }
        }

        ArrayDeque<Scenario> pending = new ArrayDeque<>();
        pending.push(new Scenario(0, new BitSet(flowIndex.size()), null));
        long visits = 0;
        int branches = 1;
        while (!pending.isEmpty()) {
            Scenario scenario = pending.pop();
            BitSet selected = scenario.selected();
            for (int i = scenario.nextNode(); i < order.size(); i++) {
                if (++visits > maxNodeVisits) throw limit("node visits", maxNodeVisits);
                BpmnNode node = order.get(i);
                String id = node.getId();
                List<BpmnFlow> incoming = model.incoming(id);
                List<BpmnFlow> outgoing = model.outgoing(id);
                List<String> arrived = new ArrayList<>();
                for (BpmnFlow flow : incoming) {
                    if (selected.get(flowIndex.get(flow.getId()))) arrived.add(flow.getId());
                }
                int count = arrived.size();
                if (node.getType() != BpmnNodeType.START_EVENT && count == 0) continue;

                if (isJoin(model, node)) {
                    // A join not reached at all is legal (e.g. unselected XOR branch).
                    // A partially reached join cannot finish in this abstract scenario.
                    if (count != incoming.size()) {
                        throw rejection("RC04: Potential incomplete synchronization at AND join "
                                + id + "; arrived on " + arrived + " (" + count + "/"
                                + incoming.size() + "). " + describe(scenario.choices()));
                    }
                } else if (count > 1) {
                    if (node.getType() == BpmnNodeType.EXCLUSIVE_GATEWAY) {
                        throw rejection("RC03: Exclusive merge " + id + " can receive multiple arrivals "
                                + arrived + " without synchronization (RC01: possible repeated activation of downstream node "
                                + outgoing.get(0).getTargetRef() + "). " + describe(scenario.choices()));
                    }
                    throw rejection("RC01: Node " + id + " can receive multiple arrivals " + arrived
                            + "; repeated activation is outside the runtime subset. " + describe(scenario.choices()));
                }

                if (node.getType() == BpmnNodeType.EXCLUSIVE_GATEWAY && outgoing.size() > 1) {
                    // Include all alternatives, even those not feasible under the data.
                    // This is a conservative structural over-approximation.
                    if (outgoing.size() > maxBranches - branches) throw limit("branch states", maxBranches);
                    branches += outgoing.size();
                    for (int j = outgoing.size() - 1; j >= 0; j--) {
                        BpmnFlow flow = outgoing.get(j);
                        BitSet next = (BitSet) selected.clone();
                        next.set(flowIndex.get(flow.getId()));
                        pending.push(new Scenario(i + 1, next, new Choice(id, flow.getId(), scenario.choices())));
                    }
                    break;
                }
                // Start, task, AND split/join and single-outgoing XOR pass-through.
                // End events have no outgoing flow.
                for (BpmnFlow flow : outgoing) selected.set(flowIndex.get(flow.getId()));
            }
        }
    }

    private static boolean isJoin(BpmnProcessModel model, BpmnNode node) {
        return node.getType() == BpmnNodeType.PARALLEL_GATEWAY
                && model.incoming(node.getId()).size() >= 2;
    }

    private static List<BpmnNode> topologicalOrder(BpmnProcessModel model) {
        Map<String, Integer> indegree = new HashMap<>();
        ArrayDeque<BpmnNode> ready = new ArrayDeque<>();
        List<BpmnNode> order = new ArrayList<>();
        for (BpmnNode node : model.getNodes()) {
            int count = model.incoming(node.getId()).size();
            indegree.put(node.getId(), count);
            if (count == 0) ready.addLast(node);
        }
        while (!ready.isEmpty()) {
            BpmnNode node = ready.removeFirst();
            order.add(node);
            for (BpmnFlow flow : model.outgoing(node.getId())) {
                if (indegree.merge(flow.getTargetRef(), -1, Integer::sum) == 0) {
                    ready.addLast(model.getNode(flow.getTargetRef()));
                }
            }
        }
        if (order.size() != model.getNodes().size()) {
            throw new IllegalArgumentException("Runtime compatibility analysis requires an acyclic graph.");
        }
        return order;
    }

    private static String describe(Choice choice) {
        ArrayDeque<String> trace = new ArrayDeque<>();
        for (Choice current = choice; current != null; current = current.previous()) {
            trace.addFirst(current.gateway() + " -> " + current.flow());
        }
        return "Abstract XOR choices: " + trace;
    }

    private static IllegalArgumentException rejection(String message) {
        return new IllegalArgumentException("BPMN runtime compatibility validation failed:\n - " + message);
    }

    private static InconclusiveException limit(String budget, long value) {
        return new InconclusiveException("RC06: Analysis limit reached (" + budget + "=" + value
                + "); runtime compatibility was not established. Generation blocked.");
    }

    private record Choice(String gateway, String flow, Choice previous) {}
    private record Scenario(int nextNode, BitSet selected, Choice choices) {}

    public static final class InconclusiveException extends IllegalArgumentException {
        private InconclusiveException(String message) { super(message); }
    }
}
