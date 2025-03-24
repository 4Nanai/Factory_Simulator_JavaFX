package ece651.FactorySimulator.InputValidators;

import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Recipes.Recipe;
import ece651.FactorySimulator.Types.Type;

public class FactoryRecipeValidator extends InputValidator {
    public FactoryRecipeValidator(InputValidator next) {
        super(next);
    }

    @Override
    protected String checkMyRule(FactorySimulationData data) {
        for (Type type : data.getTypes()) {
            for (String recipe : type.getRecipesName()) {
                if (data.getRecipeMap().get(recipe).getIngredients().isEmpty()) {
                    return "Error: The Recipe " + recipe + " doesn't have any input ingredient";
                }
            }
        }
        return null;
    }
}
