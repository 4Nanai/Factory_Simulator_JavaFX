package ece651.FactorySimulator.Policies.SourceSelectionPolicy;

import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.Buildings.Building;

public class DefaultSourceSelectionPolicy implements ISourceSelectionPolicy {
    @JsonProperty("actual_policy")
    private ISourceSelectionPolicy actualPolicy;

    public DefaultSourceSelectionPolicy() {
    }

    public DefaultSourceSelectionPolicy(ISourceSelectionPolicy actualPolicy) {
        this.actualPolicy = actualPolicy;
    }

    public void setActualPolicy(ISourceSelectionPolicy actualPolicy) {
        this.actualPolicy = actualPolicy;
    }

    @Override
    public Building applySourcePolicy(Building thisBuilding) {
        return this.actualPolicy.applySourcePolicy(thisBuilding);
    }
}
