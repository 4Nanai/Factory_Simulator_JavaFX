package ece651.FactorySimulator.InputValidators;

import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.FactorySimulationData;

public class FactoryIngredientAvailabilityValidator extends InputValidator {
    public FactoryIngredientAvailabilityValidator(InputValidator next) {
        super(next);
    }

    @Override
    protected String checkMyRule(FactorySimulationData data) {
        for (Building building : data.getBuildings()) {

        }
        return "";
    }
}
