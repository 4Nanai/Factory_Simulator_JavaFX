package ece651.FactorySimulator.InputValidators;

import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.FactorySimulationData;

public class MineSourceValidator extends InputValidator {

    public MineSourceValidator(InputValidator next) {
        super(next);
    }

    @Override
    protected String checkMyRule(FactorySimulationData data) {
        for (Building building : data.getBuildings()) {
            if (building.isMine() && !building.getSourcesName().isEmpty()) {
                return "Error: The mine " + building.getName() +  " is not supposed to have any source, but it has: "
                        + building.getSourcesName().toString();
            }
        }
        return null;
    }
}
