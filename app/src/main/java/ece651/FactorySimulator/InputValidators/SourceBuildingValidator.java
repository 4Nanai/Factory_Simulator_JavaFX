package ece651.FactorySimulator.InputValidators;

import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.FactorySimulationData;

public class SourceBuildingValidator extends InputValidator {

    public SourceBuildingValidator(InputValidator next) {
        super(next);
    }

    @Override
    protected String checkMyRule(FactorySimulationData data) {
        for (Building building : data.getBuildings()) {
            for (String source : building.getSourcesName()) {
                if (!data.getBuildingMap().containsKey(source)) {
                    return "Error: The source " + source + " is not defined in the buildings section";
                }
            }
        }
        return null;
    }
}
