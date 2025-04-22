package ece651.FactorySimulator.InputValidators;

import ece651.FactorySimulator.Buildings.BuildingType;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Recipes.Recipe;

/**
 * Validator that ensures every recipe name referenced in the types section is defined.
 * <p>
 * This validator iterates through each {@link BuildingType} in the simulation data. For each type,
 * it examines the list of recipe names (obtained via {@link BuildingType#getRecipesName()}) and verifies that each
 * recipe name exists in the simulation data’s type map (obtained via {@code FactorySimulationData#getTypeMap()}).
 * If a recipe name is not found, the validator returns an error message indicating that the recipe specified in the type
 * is not defined in the types section.
 * </p>
 * <p>
 * <strong>Note:</strong> According to the specification, every recipe mentioned in the types section should be defined in the recipes section.
 * However, this implementation checks against the type map. Verify that this behavior matches your intended design.
 * </p>
 *
 * @see InputValidator
 * @see FactorySimulationData
 * @see Recipe
 * @see BuildingType
 */
public class TypeRecipeValidator extends InputValidator {

    /**
     * Constructs a new {@code TypeRecipeValidator} with the specified next validator in the chain.
     *
     * @param next the next {@code InputValidator} in the chain; may be {@code null} if this is the last validator.
     */
    public TypeRecipeValidator(InputValidator next) {
        super(next);
    }

    /**
     * Checks that every recipe name specified in each {@link BuildingType} in the simulation data is defined
     * in the simulation data’s type map.
     * <p>
     * For each type, the validator iterates over the list of recipe names (via {@link BuildingType#getRecipesName()}).
     * If any recipe name is not present in the type map (via {@code FactorySimulationData#getTypeMap()}), an error message
     * is returned indicating which recipe is undefined. If all recipe names are found, the method returns {@code null}.
     * </p>
     *
     * @param data the factory simulation data containing types and the type map.
     * @return an error message if a recipe name is undefined; {@code null} if all recipe names are valid.
     */
    @Override
    protected String checkMyRule(FactorySimulationData data) {
        for (BuildingType type : data.getTypes()) {
            for (String recipeName : type.getRecipesName()) {
                if (!data.getRecipeMap().containsKey(recipeName)) {
                    return "Error: The Recipe " + recipeName + " specified in Type " + type +
                            " is not defined in Recipe section";
                }
            }
        }
        return null;
    }
}