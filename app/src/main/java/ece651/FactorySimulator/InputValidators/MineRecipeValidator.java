package ece651.FactorySimulator.InputValidators;

import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.FactorySimulationData;

public class MineRecipeValidator extends InputValidator {
    public MineRecipeValidator(InputValidator next) {
        super(next);
    }

    @Override
    protected String checkMyRule(FactorySimulationData data) {
        for (Building building : data.getBuildings()) {
            if (building.isMine() && !building.getSourcesName().isEmpty()) {
                for (String name : building.getMineName()) {

                }
            }
        }
        return null;
    }
}
