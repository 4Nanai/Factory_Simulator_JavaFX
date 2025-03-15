package ece651.FactorySimulator.Recipes;

import ece651.FactorySimulator.FactorySimulationData;

public class ProcessedRecipe extends Recipe{
    // Copy constructor
    public ProcessedRecipe(Recipe recipe, FactorySimulationData data) {
        super(recipe, data);
    }
}
