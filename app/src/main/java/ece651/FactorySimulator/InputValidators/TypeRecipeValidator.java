package ece651.FactorySimulator.InputValidators;

import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Recipes.Recipe;
import ece651.FactorySimulator.Types.Type;

public class TypeRecipeValidator extends InputValidator {

    public TypeRecipeValidator(InputValidator next) {
        super(next);
    }

    @Override
    protected String checkMyRule(FactorySimulationData data) {
        for (Type type : data.getTypes()) {
            for (String recipeName : type.getRecipesName()) {
                if (!data.getTypeMap().containsKey(recipeName)) {
                    return "Error: The recipe " + recipeName + " specified in Type " + type + " is not defined in Types section";
                }
            }
        }
        return null;
    }
}
