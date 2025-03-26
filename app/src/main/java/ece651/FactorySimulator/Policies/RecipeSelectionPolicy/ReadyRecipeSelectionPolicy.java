package ece651.FactorySimulator.Policies.RecipeSelectionPolicy;

import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Requests.Request;

public class ReadyRecipeSelectionPolicy implements IRecipeSelectionPolicy{
    @JsonProperty("policy_name")
    private String policyName = "ready";

    public String getPolicyName() {
        return policyName;
    }
    @Override
    public Request applyRecipeSelectionPolicy(Building building) {
        return null;
    }
}
