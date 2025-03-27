package ece651.FactorySimulator.Policies.SourceSelectionPolicy;

import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.Buildings.Building;

public class RecursivelatSourceSelectionPolicy implements ISourceSelectionPolicy {
    @JsonProperty("policy_name")
    private String policyName = "recursivelat";

    public String getPolicyName() {
        return policyName;
    }

    @Override
    public Building applySourcePolicy(Building thisBuilding) {
        return null;
    }
}
