package ece651.FactorySimulator.Builders;

import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Recipes.ProcessedRecipe;
import ece651.FactorySimulator.Recipes.RawRecipe;
import ece651.FactorySimulator.Recipes.Recipe;

import java.util.List;

public class RecipeBuilder extends AbstractBuilder {
    public RecipeBuilder(FactorySimulationData data) {
        super(data);
    }

    /**
     * Builds the recipes based on their processed or raw state.
     * This method modifies the FactorySimulationData object.
     * This method should be call first before building Type & Building.
     */
    @Override
    public void build() {
        List<Recipe> allRecipes = data.getRecipes();
        int length = allRecipes.size();
        for (int i = length - 1; i >= 0; i--) {
            Recipe recipe = allRecipes.get(i);
            allRecipes.remove(i);
            if (recipe.isProcessed()) { // recipe has ingredients
                allRecipes.add(new ProcessedRecipe(recipe, data));
            } else if (recipe.isRaw()) { // recipe has no ingredient
                allRecipes.add(new RawRecipe(recipe, data));
            }
        }
    }
}