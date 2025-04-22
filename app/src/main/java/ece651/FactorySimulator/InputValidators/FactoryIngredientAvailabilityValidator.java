package ece651.FactorySimulator.InputValidators;

import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Buildings.BuildingType;
import ece651.FactorySimulator.Buildings.Factory;
import ece651.FactorySimulator.Buildings.Mine;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Recipes.Recipe;

/**
 * Validator that ensures for every factory, all ingredients required for any recipe it can produce
 * are available from at least one of its source buildings.
 * <p>
 * For each factory (i.e. a building with a type), the validator iterates over every recipe that
 * the factory's type can produce. For each recipe, it verifies that every ingredient required
 * is produced by at least one of the factory's source buildings.
 * </p>
 * <p>
 * If an ingredient is missing from all the sources, an error message is returned indicating which
 * factory, ingredient, and recipe failed the check. If all factories pass this validation rule,
 * the method returns {@code null}.
 * </p>
 *
 * @see InputValidator
 * @see FactorySimulationData
 * @see Building
 * @see Recipe
 * @see BuildingType
 */
public class FactoryIngredientAvailabilityValidator extends InputValidator {

    /**
     * Constructs a new FactoryIngredientAvailabilityValidator with the specified next validator in the chain.
     *
     * @param next the next InputValidator in the chain, or {@code null} if this is the last validator.
     */
    public FactoryIngredientAvailabilityValidator(InputValidator next) {
        super(next);
    }

    /**
     * Checks that for each factory in the simulation data, all ingredients required by any recipe it can produce
     * are available from at least one of its source buildings.
     * <p>
     * The method iterates over every building in the simulation data. If the building is a factory,
     * it calls {@link #checkFactoryIngredients(Factory, FactorySimulationData)}. If an error is found,
     * it is immediately returned. If no error is found, {@code null} is returned.
     * </p>
     *
     * @param data the factory simulation data.
     * @return an error message if an ingredient requirement is not met; {@code null} otherwise.
     */
    @Override
    protected String checkMyRule(FactorySimulationData data) {
        for (Building factory : data.getBuildings()) {
            if (!factory.isFactory()) continue;
            String error = checkFactoryIngredients(((Factory)factory), data);
            if (error != null) {
                return error;
            }
        }
        return null;
    }

    /**
     * Checks that for the given factory, every recipe it can produce has all its required ingredients available
     * from at least one of its source buildings.
     * <p>
     * This method obtains the factory's type and iterates over each recipe name listed in the type. It then
     * retrieves the corresponding Recipe from the simulation data and delegates to {@link #checkRecipeIngredients(Building, Recipe, FactorySimulationData)}.
     * </p>
     *
     * @param factory the factory building to check.
     * @param data    the factory simulation data.
     * @return an error message if an ingredient requirement is not met; {@code null} otherwise.
     */
    private String checkFactoryIngredients(Factory factory, FactorySimulationData data) {
        BuildingType factoryType = factory.getType();
        for (String recipeName : factoryType.getRecipesName()) {
            Recipe recipe = data.getRecipeMap().get(recipeName);
            String error = checkRecipeIngredients(factory, recipe, data);
            if (error != null) {
                return error;
            }
        }
        return null;
    }

    /**
     * Checks that all ingredients required by the given recipe are available from at least one of the factory's source buildings.
     * <p>
     * Iterates over each ingredient in the recipe and uses {@link #isIngredientAvailable(Building, String, FactorySimulationData)}
     * to determine if the ingredient is produced by any of the factory's sources.
     * </p>
     *
     * @param factory the factory building requiring the ingredients.
     * @param recipe  the recipe to check.
     * @param data    the factory simulation data.
     * @return an error message if an ingredient is missing from all source buildings; {@code null} otherwise.
     */
    private String checkRecipeIngredients(Building factory, Recipe recipe, FactorySimulationData data) {
        for (String ingredient : recipe.getIngredients()) {
            if (!isIngredientAvailable(factory, ingredient, data)) {
                return "Error: Factory " + factory.getName() +
                        " requires ingredient " + ingredient +
                        " for recipe " + recipe.getOutput() +
                        ", but no source building can produce it.";
            }
        }
        return null;
    }

    /**
     * Determines whether the specified ingredient is available from at least one of the factory's source buildings.
     * <p>
     * This method iterates over all source building names declared in the factory. For each source, if the building exists,
     * it checks whether the building is capable of producing the ingredient by invoking {@link #canSourceProduceIngredient(Building, String)}.
     * </p>
     *
     * @param factory    the factory building whose sources are to be checked.
     * @param ingredient the ingredient to check for.
     * @param data       the factory simulation data.
     * @return {@code true} if at least one source building can produce the ingredient; {@code false} otherwise.
     */
    private boolean isIngredientAvailable(Building factory, String ingredient, FactorySimulationData data) {
        for (String sourceName : factory.getSourcesName()) {
            Building sourceBuilding = data.getExactBuilding(sourceName);
            if (canSourceProduceIngredient(sourceBuilding, ingredient)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Determines whether the specified source building is capable of producing the given ingredient.
     * <p>
     * If the source is a factory, it checks if the factory's type includes the ingredient in its recipe list.
     * If the source is a mine, it checks if the mine produces the ingredient (via its mine names).
     * </p>
     *
     * @param sourceBuilding the source building to check.
     * @param ingredient     the ingredient to verify.
     * @return {@code true} if the source building can produce the ingredient; {@code false} otherwise.
     */
    private boolean canSourceProduceIngredient(Building sourceBuilding, String ingredient) {
        if (sourceBuilding.isFactory() && ((Factory)sourceBuilding).getType().getRecipesName().contains(ingredient)) {
            return true;
        }
        return sourceBuilding.isMine() && ((Mine)sourceBuilding).getMineName().contains(ingredient);
    }
}