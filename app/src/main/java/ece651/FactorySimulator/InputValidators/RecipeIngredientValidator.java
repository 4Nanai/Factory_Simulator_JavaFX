package ece651.FactorySimulator.InputValidators;

import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Recipes.Recipe;

public class RecipeIngredientValidator extends InputValidator {
    public RecipeIngredientValidator(InputValidator next) {
        super(next);
    }

    @Override
    protected String checkMyRule(FactorySimulationData data) {
        for (Recipe recipe : data.getRecipes()) {
            for (String ingredient : recipe.getIngredients()) {
                if (!data.getRecipeMap().containsKey(ingredient)) {
                    return "Error: The Ingredient " + ingredient + " specified in " + recipe + " is not defined in the recipes section";
                }
            }
        }
        return null;
    }
}
