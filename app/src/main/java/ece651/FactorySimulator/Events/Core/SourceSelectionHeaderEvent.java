package ece651.FactorySimulator.Events.Core;

import ece651.FactorySimulator.Events.IEventVisitor;
import ece651.FactorySimulator.Events.IVerbosityLimited;

import java.util.Objects;

public class SourceSelectionHeaderEvent extends EventBase implements IVerbosityLimited {
    private final String buildingName;
    private final String policyName;
    private final String recipeName;
    private final int timestamp;

    public String getBuildingName() {
        return buildingName;
    }

    public String getPolicyName() {
        return policyName;
    }

    public String getRecipeName() {
        return recipeName;
    }

    public int getTimestamp() {
        return timestamp;
    }

    public SourceSelectionHeaderEvent(String buildingName, String policyName, String recipeName, int timestamp) {
        this.buildingName = buildingName;
        this.policyName = policyName;
        this.recipeName = recipeName;
        this.timestamp = timestamp;
    }

    @Override
    public int getVerbosity() {
        return 2;
    }

    @Override
    public void accept (IEventVisitor visitor) {
        visitor.visit(this);
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        SourceSelectionHeaderEvent that = (SourceSelectionHeaderEvent) o;
        return timestamp == that.timestamp && Objects.equals(buildingName, that.buildingName) && Objects.equals(policyName, that.policyName) && Objects.equals(recipeName, that.recipeName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(buildingName, policyName, recipeName, timestamp);
    }
}
