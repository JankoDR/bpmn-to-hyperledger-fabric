package com.bpmntosmartc.generator.v2.validation;

import com.bpmntosmartc.generator.v2.model.*;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Global structural checks for the restricted acyclic BPMN subset.
 * Call only after successful local validation of IDs and references.
 * Structural reachability is not behavioural reachability.
 */
public final class GraphValidator {
    public void validate(final BpmnProcessModel model) {
        List<String> issues = new ArrayList<>();
        Set<String> forward = reachable(model, model.findNodes(BpmnNodeType.START_EVENT), false);
        Set<String> backward = reachable(model, model.findNodes(BpmnNodeType.END_EVENT), true);
        for (BpmnNode node : model.getNodes()) {
            String id = node.getId();
            if (!forward.contains(id)) {
                issues.add("GV01: Node " + id + " is not reachable from the start event.");
            }
            if (!backward.contains(id)) {
                issues.add("GV02: Node " + id + " cannot reach any end event.");
            }
        }
        validateAcyclic(model, issues);
        for (BpmnNode node : model.getNodes()) {
            String id = node.getId();
            int in = model.incoming(id).size();
            int out = model.outgoing(id).size();
            if (node.getType() == BpmnNodeType.TASK && (in != 1 || out != 1)) {
                issues.add("GV04: Task " + id + " must have exactly one incoming and one outgoing flow (in=" + in + ", out=" + out + ").");
            }
            if (node.getType() == BpmnNodeType.START_EVENT && out != 1) {
                issues.add("GV05: Start event " + id + " must have exactly one outgoing flow.");
            }
            if (node.getType() == BpmnNodeType.EXCLUSIVE_GATEWAY && in > 1 && out > 1) {
                issues.add("GV05: Mixed exclusive gateway " + id + " is outside the supported subset; use separate merge and split gateways.");
            }
        }
        if (!issues.isEmpty()) {
            throw new IllegalArgumentException("BPMN global graph validation failed:\n - " + String.join("\n - ", issues));
        }
    }

    private static Set<String> reachable(final BpmnProcessModel model,
            final List<BpmnNode> roots, final boolean reverse) {
        Set<String> visited = new HashSet<>();
        ArrayDeque<String> queue = new ArrayDeque<>();
        for (BpmnNode root : roots) {
            if (visited.add(root.getId())) queue.addLast(root.getId());
        }
        while (!queue.isEmpty()) {
            String id = queue.removeFirst();
            for (BpmnFlow flow : reverse ? model.incoming(id) : model.outgoing(id)) {
                String next = reverse ? flow.getSourceRef() : flow.getTargetRef();
                if (visited.add(next)) queue.addLast(next);
            }
        }
        return visited;
    }

    /** Kahn's algorithm; counts edges, not distinct predecessor IDs. */
    private static void validateAcyclic(final BpmnProcessModel model, final List<String> issues) {
        Map<String, Integer> indegree = new HashMap<>();
        ArrayDeque<String> queue = new ArrayDeque<>();
        for (BpmnNode node : model.getNodes()) {
            String id = node.getId();
            int count = model.incoming(id).size();
            indegree.put(id, count);
            if (count == 0) queue.addLast(id);
        }
        int processed = 0;
        while (!queue.isEmpty()) {
            String id = queue.removeFirst();
            processed++;
            for (BpmnFlow flow : model.outgoing(id)) {
                String next = flow.getTargetRef();
                if (indegree.merge(next, -1, Integer::sum) == 0) queue.addLast(next);
            }
        }
        if (processed != model.getNodes().size()) {
            List<String> residual = new ArrayList<>();
            for (BpmnNode node : model.getNodes()) {
                if (indegree.get(node.getId()) > 0) residual.add(node.getId());
            }
            issues.add("GV03: Directed cycle detected. Nodes remaining after topological sorting (cycle or downstream): " + residual);
        }
    }
}
