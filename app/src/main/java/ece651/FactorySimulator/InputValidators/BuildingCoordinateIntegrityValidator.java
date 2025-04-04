package ece651.FactorySimulator.InputValidators;

import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.FactorySimulationData;

/**
 * Validator that ensures each building either have no coordinate information or have both x and y coordinates
 * Only having one of the two coordinates is not allowed
 */
public class BuildingCoordinateIntegrityValidator extends InputValidator {
    public BuildingCoordinateIntegrityValidator(InputValidator next) {
        super(next);
    }

    @Override
    protected String checkMyRule(FactorySimulationData data) {
        for (Building b : data.getBuildings()) {
            if(b.getRow() == null ^ b.getColumn() == null) {
                return "Building " + b.getName() + " has incomplete coordinate information";
            }
        }
        return null;
    }
}
