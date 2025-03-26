package ece651.FactorySimulator.InputValidators;

import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Recipes.Recipe;

/**
 * Validator that ensures every recipe's latency is within the valid range.
 * <p>
 * In the context of the factory simulation, each recipe must have a latency of at least 1.
 * Since recipe latencies are stored as {@code int}, they are inherently bounded above by {@link Integer#MAX_VALUE}.
 * This validator iterates through all recipes in the simulation data and checks that each recipe's latency
 * is not less than 1. If a recipe is found with a latency less than 1, an error message is returned.
 * Otherwise, if all recipes meet the requirement, the validator returns {@code null}.
 * </p>
 *
 * @see InputValidator
 * @see FactorySimulationData
 * @see Recipe
 */
public class RecipeLatencyValidator extends InputValidator {

    /**
     * Constructs a new {@code RecipeLatencyValidator} with the specified next validator in the chain.
     *
     * @param next the next {@code InputValidator} in the chain; may be {@code null} if this is the last validator.
     */
    public RecipeLatencyValidator(InputValidator next) {
        super(next);
    }

    /**
     * Checks that every recipe in the simulation data has a latency of at least 1.
     * <p>
     * This method iterates over all recipes provided by the simulation data. For each recipe,
     * it retrieves the latency (using {@link Recipe#getLatency()}) and verifies that it is not less than 1.
     * If a recipe's latency is less than 1, the validator returns an error message specifying the recipe
     * and its invalid latency. If all recipes have a valid latency, {@code null} is returned.
     * </p>
     *
     * @param data the factory simulation data containing the recipes.
     * @return an error message if any recipe's latency is less than 1; {@code null} otherwise.
     */
    @Override
    protected String checkMyRule(FactorySimulationData data) {
        for (Recipe recipe : data.getRecipes()) {
            int latency = recipe.getLatency();
            if (latency < 1) {
                return "Error: The latency for recipe \"" + recipe.getOutput() +
                        "\" must be at least 1 and not more than Integer.MAX_VALUE, but was: " + latency;
            }
        }
        return null;
    }
}