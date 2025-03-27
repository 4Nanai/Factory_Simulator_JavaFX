package ece651.FactorySimulator.Policies.SourceSelectionPolicy;

import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.Buildings.Building;

public class SimplelatSourceSelectionPolicy implements ISourceSelectionPolicy {
    @JsonProperty("policy_name")
    private String policyName = "simplelat";

    public String getPolicyName() {
        return policyName;
    }

    @Override
    public Building applySourcePolicy(Building thisBuilding) {
        return null;
    }
}
