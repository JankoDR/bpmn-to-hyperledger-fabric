package org.example.generated.v2.ar007;

import java.util.ArrayList;
import java.util.TreeMap;
import java.util.List;
import java.util.Map;
import org.hyperledger.fabric.contract.annotation.DataType;
import org.hyperledger.fabric.contract.annotation.Property;

@DataType()
public class ProcessState {
    @Property()
    private String processId;
    @Property()
    private List<String> activeNodeIds = new ArrayList<>();
    @Property()
    private List<String> completedTaskIds = new ArrayList<>();
    @Property()
    private Map<String, List<String>> joinArrivals = new TreeMap<>();
    @Property()
    private Map<String, String> metadata = new TreeMap<>();
    @Property()
    private boolean ended;

    public String getProcessId() {
        return processId;
    }

    public void setProcessId(final String processId) {
        this.processId = processId;
    }

    public List<String> getActiveNodeIds() {
        return activeNodeIds;
    }

    public void setActiveNodeIds(final List<String> activeNodeIds) {
        this.activeNodeIds = activeNodeIds;
    }

    public List<String> getCompletedTaskIds() {
        return completedTaskIds;
    }

    public void setCompletedTaskIds(final List<String> completedTaskIds) {
        this.completedTaskIds = completedTaskIds;
    }

    public Map<String, List<String>> getJoinArrivals() {
        return joinArrivals;
    }

    public void setJoinArrivals(final Map<String, List<String>> joinArrivals) {
        this.joinArrivals = joinArrivals == null ? new TreeMap<>() : new TreeMap<>(joinArrivals);
    }

    public Map<String, String> getMetadata() {
        return metadata;
    }

    public void setMetadata(final Map<String, String> metadata) {
        this.metadata = metadata == null ? new TreeMap<>() : new TreeMap<>(metadata);
    }

    public boolean isEnded() {
        return ended;
    }

    public void setEnded(final boolean ended) {
        this.ended = ended;
    }
}
