package ece651.FactorySimulator.Policies.RecipeSelectionPolicy;

import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Requests.Request;

public class DefaultRecipeSelectionPolicy implements IRecipeSelectionPolicy{
    public static String policyName = "default";
    @JsonProperty("actual_policy")
    private IRecipeSelectionPolicy actualPolicy;

    public DefaultRecipeSelectionPolicy() {
    }

    public DefaultRecipeSelectionPolicy(IRecipeSelectionPolicy actualPolicy) {
        this.actualPolicy = actualPolicy;
    }

    public void setActualPolicy(IRecipeSelectionPolicy actualPolicy) {
        this.actualPolicy = actualPolicy;
    }

    @Override
    public Request applyRecipeSelectionPolicy(Building building) {
        return actualPolicy.applyRecipeSelectionPolicy(building);
    }
}
