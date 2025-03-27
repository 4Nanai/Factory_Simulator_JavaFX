package ece651.FactorySimulator.Policies.RecipeSelectionPolicy;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Requests.Request;

/**
 * This class is the default recipe selection policy.
 * It contains a default policy that is used when no other policy is specified.
 */
public class DefaultRecipeSelectionPolicy implements IRecipeSelectionPolicy{
    @JsonProperty("actual_policy")
    private IRecipeSelectionPolicy actualPolicy;

    public DefaultRecipeSelectionPolicy() {
    }

    public void setActualPolicy(IRecipeSelectionPolicy actualPolicy) {
        this.actualPolicy = actualPolicy;
    }

    @JsonIgnore
    @Override
    public String getPolicyName() {
        return this.actualPolicy.getPolicyName();
    }

    @Override
    public Request applyRecipeSelectionPolicy(Building building) {
        return actualPolicy.applyRecipeSelectionPolicy(building);
    }
}
