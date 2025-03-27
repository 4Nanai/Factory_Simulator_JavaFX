package ece651.FactorySimulator.Builders;

import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Policies.RecipeSelectionPolicy.*;

import java.util.Map;

public class RecipeSelectionPolicyBuilder extends DataBuilder {
    /**
     * Constructor for DataBuilder.
     *
     * @param data the FactorySimulationData contains all data
     */
    public RecipeSelectionPolicyBuilder(FactorySimulationData data) {
        super(data);
    }

    /**
     * Build the RecipeSelectionPolicy.
     *
     * @return the RecipeSelectionPolicy
     */
    @Override
    public void build() {
        // Initialize the RecipeSelectionPolicies
        FIFORecipeSelectionPolicy fifoRecipeSelectionPolicy = new FIFORecipeSelectionPolicy();
        SJFRecipeSelectionPolicy sjfRecipeSelectionPolicy = new SJFRecipeSelectionPolicy();
        ReadyRecipeSelectionPolicy readyRecipeSelectionPolicy = new ReadyRecipeSelectionPolicy();

        // Set the recipe selection policies to the data
        Map<String, IRecipeSelectionPolicy> recipeSelectionPolicyMap = data.getRecipeSelectionPolicyMap();
        recipeSelectionPolicyMap.put(fifoRecipeSelectionPolicy.getPolicyName(), fifoRecipeSelectionPolicy);
        recipeSelectionPolicyMap.put(sjfRecipeSelectionPolicy.getPolicyName(), sjfRecipeSelectionPolicy);
        recipeSelectionPolicyMap.put(readyRecipeSelectionPolicy.getPolicyName(), readyRecipeSelectionPolicy);

        // Set default actual policy to FIFO if not initialized
        if(data.getDefaultRecipeSelectionPolicy() == null) {
            data.setDefaultRecipeSelectionPolicy(new DefaultRecipeSelectionPolicyAdaptor());
            data.setDefaultRecipeSelectionActualPolicy(fifoRecipeSelectionPolicy);
        }

        // Reconnect all the building's default policy to FSD's
        for(Building building : data.getBuildings()) {
            if(building.getRecipeSelectionPolicy() instanceof DefaultRecipeSelectionPolicyAdaptor) {
                building.setRecipeSelectionPolicy(data.getDefaultRecipeSelectionPolicy());
            }
        }
    }
}
