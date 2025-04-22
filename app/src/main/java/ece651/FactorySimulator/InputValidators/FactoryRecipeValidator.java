package ece651.FactorySimulator.InputValidators;

import ece651.FactorySimulator.Buildings.BuildingType;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Recipes.Recipe;

/**
 * Validator that ensures that every recipe used by a factory has at least one input ingredient.
 * <p>
 * This validator iterates over all types defined in the simulation data. For each type, it goes through
 * every recipe name listed in that type. It retrieves the corresponding {@link Recipe} from the simulation data,
 * and checks if its ingredient list is empty.
 * </p>
 * <p>
 * In the context of a factory, a recipe must have at least one input ingredient. If a recipe is found to have
 * an empty ingredients list, this validator returns an error message indicating that the recipe does not have
 * any input ingredients. Otherwise, if all recipes have the required ingredients, the validator returns {@code null}.
 * </p>
 *
 * @see InputValidator
 * @see FactorySimulationData
 * @see Recipe
 * @see BuildingType
 */
public class FactoryRecipeValidator extends InputValidator {

    /**
     * Constructs a new {@code FactoryRecipeValidator} with the specified next validator in the chain.
     *
     * @param next the next {@code InputValidator} in the chain; may be {@code null} if this is the last validator.
     */
    public FactoryRecipeValidator(InputValidator next) {
        super(next);
    }

    /**
     * Checks that every recipe used by each type in the simulation data has at least one input ingredient.
     * <p>
     * For each {@link BuildingType} in the simulation data, this method iterates over each recipe name (obtained
     * via {@link BuildingType#getRecipesName()}). It retrieves the corresponding {@link Recipe} from the recipe map.
     * If a recipe's ingredients list is empty, an error message is immediately returned indicating that the
     * recipe does not have any input ingredients.
     * </p>
     *
     * @param data the factory simulation data containing types and recipes.
     * @return an error message if a recipe used by a factory has an empty ingredients list; {@code null} otherwise.
     */
    @Override
    protected String checkMyRule(FactorySimulationData data) {
        for (BuildingType type : data.getTypes()) {
            if (type.getType().equals(BuildingType.TYPE_FACTORY)) {
                for (String recipe : type.getRecipesName()) {
                    if (data.getRecipeMap().get(recipe).getIngredients().isEmpty()) {
                        return "Error: The Recipe " + recipe + " doesn't have any input ingredient";
                    }
                }
            }
        }
        return null;
    }
}