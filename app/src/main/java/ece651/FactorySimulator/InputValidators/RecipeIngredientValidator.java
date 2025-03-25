package ece651.FactorySimulator.InputValidators;

import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Recipes.Recipe;

/**
 * Validator that ensures every ingredient specified in each recipe is defined
 * in the recipes section.
 * <p>
 * This validator iterates over all recipes in the provided factory simulation data.
 * For each recipe, it examines the ingredients required (via {@link Recipe#getIngredients()}).
 * It then verifies that each ingredient is present in the simulation's recipe map (via
 * {@code FactorySimulationData#getRecipeMap()}). If an ingredient is not defined,
 * an error message is returned indicating which ingredient (and in which recipe)
 * is missing from the recipes section.
 * </p>
 * <p>
 * If all ingredients in all recipes are properly defined, the validator returns {@code null},
 * indicating that this rule has passed.
 * </p>
 *
 * @see InputValidator
 * @see FactorySimulationData
 * @see Recipe
 */
public class RecipeIngredientValidator extends InputValidator {

    /**
     * Constructs a new {@code RecipeIngredientValidator} with the specified next validator in the chain.
     *
     * @param next the next {@code InputValidator} in the chain; may be {@code null} if this is the last validator.
     */
    public RecipeIngredientValidator(InputValidator next) {
        super(next);
    }

    /**
     * Checks that every ingredient specified in every recipe is defined in the recipes section.
     * <p>
     * The method iterates through all recipes contained in the provided simulation data. For each recipe,
     * it retrieves the list of ingredient names using {@link Recipe#getIngredients()} and verifies that each one
     * exists in the recipe map obtained via {@code FactorySimulationData#getRecipeMap()}. If an ingredient is not found,
     * an error message is returned detailing the missing ingredient and the corresponding recipe.
     * </p>
     *
     * @param data the factory simulation data that contains the recipes and their definitions.
     * @return an error message if any ingredient is not defined in the recipes section;
     *         {@code null} if all ingredients are properly defined.
     */
    @Override
    protected String checkMyRule(FactorySimulationData data) {
        for (Recipe recipe : data.getRecipes()) {
            for (String ingredient : recipe.getIngredients()) {
                if (!data.getRecipeMap().containsKey(ingredient)) {
                    return "Error: The Ingredient " + ingredient + " specified in " + recipe +
                            " is not defined in the recipes section";
                }
            }
        }
        return null;
    }
}