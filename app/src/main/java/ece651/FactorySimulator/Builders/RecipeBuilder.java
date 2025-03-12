package ece651.FactorySimulator.Builders;

import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Recipes.ProcessedRecipe;
import ece651.FactorySimulator.Recipes.RawRecipe;
import ece651.FactorySimulator.Recipes.Recipe;

import java.util.List;
import java.util.Map;

public class RecipeBuilder extends DataBuilder {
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
        List<Recipe> recipes = data.getRecipes();
        Map<String, Recipe> recipeMap = data.getRecipeMap();
        int length = recipes.size();
        for (int i = length - 1; i >= 0; i--) {
            Recipe recipe = recipes.get(i);
            recipes.remove(i);
            if (recipe.isProcessed()) { // recipe has ingredients
                ProcessedRecipe processedRecipe = new ProcessedRecipe(recipe, data);
                recipes.add(processedRecipe);
                recipeMap.put(processedRecipe.getOutput(), processedRecipe);
            } else if (recipe.isRaw()) { // recipe has no ingredient
                RawRecipe rawRecipe = new RawRecipe(recipe, data);
                recipes.add(rawRecipe);
                recipeMap.put(rawRecipe.getOutput(), rawRecipe);
            }
        }
    }
}