package ece651.FactorySimulator.InputValidators;

import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Recipes.Recipe;
import ece651.FactorySimulator.Types.Type;

import java.util.List;
import java.util.function.Function;

public class CharacterValidator extends InputValidator {

    public CharacterValidator(InputValidator next) {
        super(next);
    }

    @Override
    protected String checkMyRule(FactorySimulationData data) {
        String error;
        error = containsSingleQuotationMark(data.getBuildings(), Building::getName);
        if (error != null) return "Error: Invalid character ' found in Building: " + error;
        error = containsSingleQuotationMark(data.getRecipes(), Recipe::getOutput);
        if (error != null) return "Error: Invalid character ' found in Recipe: " + error;
        error = containsSingleQuotationMark(data.getTypes(), Type::getName);
        if (error != null) return "Error: Invalid character ' found in Type: " + error;
        return null;
    }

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
