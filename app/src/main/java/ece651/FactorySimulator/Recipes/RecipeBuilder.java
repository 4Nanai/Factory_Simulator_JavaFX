package ece651.FactorySimulator.Recipes;

import ece651.FactorySimulator.FactorySimulationData;

import java.util.List;

public class RecipeBuilder {
    /**
     * Builds the recipes based on their processed or raw state.
     * This method modifies the FactorySimulationData object.
     * This method should be call first before building Type & Building.
     *
     * @param data the FactorySimulationData containing the list of recipes
     */
    public static void build(FactorySimulationData data) {
        List<Recipe> allRecipes = data.getRecipes();
        int length = allRecipes.size();
        for (int i = length - 1; i >= 0; i--) {
            Recipe recipe = allRecipes.get(i);
            allRecipes.remove(i);
            if (recipe.isProcessed()) { // recipe has ingredients
                allRecipes.add(new ProcessedRecipe(recipe));
            } else if (recipe.isRaw()) { // recipe has no ingredient
                allRecipes.add(new RawRecipe(recipe));
            }
        }
    }
}