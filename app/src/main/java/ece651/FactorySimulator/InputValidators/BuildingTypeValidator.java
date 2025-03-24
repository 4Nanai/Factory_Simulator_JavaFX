package ece651.FactorySimulator.InputValidators;

import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Types.Type;

import java.util.Map;

public class BuildingTypeValidator extends InputValidator {

    public BuildingTypeValidator(InputValidator next) {
        super(next);
    }

    @Override
    protected String checkMyRule(FactorySimulationData data) {
        Map<String, Type> typeMap = data.getTypeMap();
        for (Building building : data.getBuildings()) {
            if (building.isFactory() && !typeMap.containsKey(building.getTypeName())) {
                return "Error: The type " + building.getTypeName() + " of building " + building.getName() + " is not defined";
            }
        }
        return null;
    }
}
