package ece651.FactorySimulator.InputValidators;

import ece651.FactorySimulator.Buildings.BuildingType;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Recipes.Recipe;
import ece651.FactorySimulator.Buildings.Building;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Function;

/**
 * The {@code UniqueNameValidator} checks for uniqueness of names in the factory simulation data.
 * <p>
 * Specifically, this validator ensures that:
 * <ul>
 *     <li>All recipe outputs (names) are unique.</li>
 *     <li>All type names are unique.</li>
 *     <li>All building names are unique.</li>
 * </ul>
 * <p>
 * It uses a generic helper method to inspect any collection of items by extracting their names via
 * a provided function. If any duplicate is found, an appropriate error message is returned.
 * Otherwise, if all names are unique, the validator returns {@code null}.
 * <p>
 * This validator is intended to be used in a chain-of-responsibility with other validators.
 * </p>
 *
 * @see ece651.FactorySimulator.FactorySimulationData
 * @see Recipe
 * @see BuildingType
 * @see Building
 */
public class UniqueNameValidator extends InputValidator {

    /**
     * Constructs a {@code UniqueNameValidator} with the specified next validator in the chain.
     *
     * @param next the next {@code InputValidator} in the chain; may be {@code null} if this is the last validator.
     */
    public UniqueNameValidator(InputValidator next) {
        super(next);
    }

    /**
     * Checks that the names in the recipes, types, and buildings are all unique.
     * <p>
     * The method verifies uniqueness by:
     * <ul>
     *     <li>Ensuring all recipe outputs (from {@code Recipe::getOutput}) are unique.</li>
     *     <li>Ensuring all type names (from {@code Type::getName}) are unique.</li>
     *     <li>Ensuring all building names (from {@code Building::getName}) are unique.</li>
     * </ul>
     * <p>
     * If a duplicate is found in any category, an error message is immediately returned.
     * If all names are unique, {@code null} is returned.
     * </p>
     *
     * @param data the factory simulation data containing recipes, types, and buildings.
     * @return an error message if a duplicate is detected; otherwise, {@code null}.
     */
    @Override
    protected String checkMyRule(FactorySimulationData data) {
        String error;
        error = checkUniqueNames(data.getRecipes(), Recipe::getOutput, "recipe");
        if (error != null) return error;

        error = checkUniqueNames(data.getTypes(), BuildingType::getName, "type");
        if (error != null) return error;

        error = checkUniqueNames(data.getBuildings(), Building::getName, "building");
        return error;
    }

    /**
     * Checks that all items in the provided collection have unique names.
     * <p>
     * The method iterates over each item in the collection, extracting the name using the provided
     * function. It uses a {@code HashSet} to track names that have been seen. If a name is encountered
     * more than once, an error message indicating the duplicate is returned immediately.
     * </p>
     *
     * @param items   the collection of items to check.
     * @param getName a function that extracts the name (as a {@code String}) from an item.
     * @param label   a label used in the error message to indicate the type of item (e.g., "recipe", "type", "building").
     * @param <T>     the type of the items in the collection.
     * @return an error message if a duplicate name is found; otherwise, {@code null}.
     */
    private <T> String checkUniqueNames(Collection<T> items, Function<T, String> getName, String label) {
        Set<String> seen = new HashSet<>();
        for (T item : items) {
            String name = getName.apply(item);
            if (!seen.add(name)) {
                return "Error: Duplicate " + label + " name found: " + name;
            }
        }
        return null;
    }
}