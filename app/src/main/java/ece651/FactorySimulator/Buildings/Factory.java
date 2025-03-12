package ece651.FactorySimulator.Buildings;

import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Recipes.Recipe;

public class Factory extends Building{

    public Factory(Building building, FactorySimulationData data) {
        super(building, data);
    }

    @Override
    public Recipe getMine() {
        return null;
    }
}
