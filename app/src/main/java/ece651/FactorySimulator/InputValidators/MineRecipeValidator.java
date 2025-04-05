package ece651.FactorySimulator.InputValidators;

import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Buildings.Mine;
import ece651.FactorySimulator.FactorySimulationData;

import java.util.List;

/**
 * Validator that ensures that every mine in the simulation has recipes with no ingredients.
 * <p>
 * In this simulation, mines are expected to produce raw materials and thus their associated recipes
 * must not require any input ingredients. This validator iterates over all buildings, and for each building
 * identified as a mine (via {@link Building#isMine()}), it examines each recipe name associated with the mine
 * (obtained from {@link Mine#getMineName()}). It retrieves the corresponding {@code Recipe} from the recipe map
 * in the simulation data and checks that the recipe's ingredients list is empty.
 * </p>
 * <p>
 * If any mine is found to have a recipe with one or more ingredients, an error message is returned indicating
 * which mine and recipe violated this rule. If all mine recipes are valid, the validator returns {@code null}.
 * </p>
 *
 * @see InputValidator
 * @see FactorySimulationData
 * @see Building
 */
public class MineRecipeValidator extends InputValidator {

    /**
     * Constructs a new MineRecipeValidator with the specified next validator in the chain.
     *
     * @param next the next {@code InputValidator} in the chain; may be {@code null} if this is the last validator.
     */
    public MineRecipeValidator(InputValidator next) {
        super(next);
    }

    /**
     * Checks that for every mine building in the simulation data, each recipe associated with the mine
     * has no ingredients.
     * <p>
     * The method iterates over all buildings in the simulation data. For each building that is identified as a mine
     * (i.e. {@code building.isMine()} returns {@code true}) and whose source list is empty, it iterates over each recipe
     * name returned by {@link Mine#getMineName()}. It then retrieves the corresponding recipe from the recipe map in
     * the simulation data and examines its ingredients via {@code getIngredients()}. If the ingredients list is not empty,
     * the validator returns an error message indicating that the mine's recipe must have no ingredients.
     * </p>
     *
     * @param data the factory simulation data containing buildings and recipes.
     * @return an error message if any mine's recipe contains ingredients; {@code null} if all mine recipes are valid.
     */
    @Override
    protected String checkMyRule(FactorySimulationData data) {
        for (Building building : data.getBuildings()) {
            if (building.isMine() && building.getSourcesName().isEmpty()) {
                for (String recipeName : ((Mine)building).getMineName()) {
                    List<String> ingredients = data.getRecipeMap().get(recipeName).getIngredients();
                    if (!ingredients.isEmpty()) {
                        return "Error: The Recipe " + recipeName + " of the Mine " + building.getName() +
                                " must have no ingredients, but it has: " + ingredients;
                    }
                }
            }
        }
        return null;
    }
}