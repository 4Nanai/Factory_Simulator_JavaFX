package ece651.FactorySimulator.InputValidators;

import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Buildings.Storage;
import ece651.FactorySimulator.FactorySimulationData;

public class StorageRecipeMustDefineValidator extends InputValidator {

    /**
     * Constructs an {@code InputValidator} with the specified next validator in the chain.
     *
     * @param next the next validator in the chain; may be {@code null} if this is the last validator.
     */
    public StorageRecipeMustDefineValidator(InputValidator next) {
        super(next);
    }

    /**
     * Checks the specific validation rule implemented by this validator.
     *
     * @param data the factory simulation data to validate.
     * @return an error message if the validation fails; {@code null} if the validation passes.
     */
    @Override
    protected String checkMyRule(FactorySimulationData data) {
        for (Building b : data.getBuildings()) {
            if (b instanceof Storage) {
                String recipe = ((Storage) b).getItemTypeStored();
                if (!data.getRecipeMap().containsKey(recipe)) {
                    return "Error: The Storage " + b.getName() + " stores " + recipe + " , but the item stored is not " +
                            "defined in the Recipes section";
                }
            }
        }
        return null;
    }
}
