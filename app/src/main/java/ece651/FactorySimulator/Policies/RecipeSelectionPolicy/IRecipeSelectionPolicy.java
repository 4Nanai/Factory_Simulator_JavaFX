package ece651.FactorySimulator.Policies.RecipeSelectionPolicy;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Requests.Request;

/**
 * This interface defines the recipe selection policy.
 * It is used to select the recipe for a building.
 */
@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = FIFORecipeSelectionPolicy.class, name = "FIFO"),
        @JsonSubTypes.Type(value = DefaultRecipeSelectionPolicyAdaptor.class, name = "DEFAULT"),
        @JsonSubTypes.Type(value = SJFRecipeSelectionPolicy.class, name = "SJF"),
        @JsonSubTypes.Type(value = ReadyRecipeSelectionPolicy.class, name = "READY")
})
public interface IRecipeSelectionPolicy {
    String getPolicyName();
    Request applyRecipeSelectionPolicy(Building building);
}
