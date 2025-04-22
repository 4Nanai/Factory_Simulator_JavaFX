package ece651.FactorySimulator.InputValidators;

import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Buildings.BuildingType;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Recipes.Recipe;

import java.util.List;
import java.util.function.Function;

/**
 * Validator that checks for the presence of an invalid character (the single quote, ')
 * in the names of Buildings, Recipes, and Types.
 * <p>
 * This validator implements a specific rule: no name in the simulation (be it a building name,
 * recipe output, or type name) may contain the invalid character. It does so by using a helper
 * method that scans a list of items (using a provided name extraction function) and returns the
 * first offending name if one is found.
 * </p>
 *
 * <p>
 * If an invalid character is detected, the validator returns an error message indicating which
 * category (Building, Recipe, or Type) has the offending name.
 * </p>
 *
 * <p>
 * This validator is typically used as part of a chain-of-responsibility for input validation.
 * </p>
 *
 * @see InputValidator
 * @see FactorySimulationData
 */
public class CharacterValidator extends InputValidator {

    /**
     * Constructs a new CharacterValidator with the given next validator in the chain.
     *
     * @param next the next InputValidator in the chain, or {@code null} if this is the last validator.
     */
    public CharacterValidator(InputValidator next) {
        super(next);
    }

    /**
     * Checks that the names of all Buildings, Recipes, and Types do not contain the single quote character (').
     * <p>
     * The method examines:
     * <ul>
     *   <li>Each Building's name, returning an error message if a name contains the invalid character.</li>
     *   <li>Each Recipe's output (name), returning an error message if the output contains the invalid character.</li>
     *   <li>Each Type's name, returning an error message if the name contains the invalid character.</li>
     * </ul>
     * If all names pass the validation, {@code null} is returned.
     * </p>
     *
     * @param data the factory simulation data containing Buildings, Recipes, and Types.
     * @return an error message if an invalid character is found, or {@code null} if validation passes.
     */
    @Override
    protected String checkMyRule(FactorySimulationData data) {
        String error;
        error = containsSingleQuotationMark(data.getBuildings(), Building::getName);
        if (error != null) return "Error: Invalid character ' found in Building: " + error;
        error = containsSingleQuotationMark(data.getRecipes(), Recipe::getOutput);
        if (error != null) return "Error: Invalid character ' found in Recipe: " + error;
        error = containsSingleQuotationMark(data.getTypes(), BuildingType::getName);
        if (error != null) return "Error: Invalid character ' found in Type: " + error;
        return null;
    }

    /**
     * Scans through a list of items and checks if any of the names (obtained via the provided function)
     * contain a single quote character (').
     *
     * @param items   the list of items to check.
     * @param getName a function that extracts the name (as a String) from an item.
     * @param <T>     the type of the items in the list.
     * @return the first name found that contains a single quote, or {@code null} if no such name is found.
     */
    private <T> String containsSingleQuotationMark(List<T> items, Function<T, String> getName) {
        for (T item : items) {
            String name = getName.apply(item);
            if (name != null && name.contains("'")) {
                return name;
            }
        }
        return null;
    }
}