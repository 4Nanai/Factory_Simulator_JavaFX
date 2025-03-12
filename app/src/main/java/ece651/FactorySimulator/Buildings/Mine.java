package ece651.FactorySimulator.Buildings;

import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Types.Type;

public class Mine extends Building{

    public Mine(Building building, FactorySimulationData data) {
        super(building, data);
    }

    @Override
    public Type getType() {
        return null;
    }
}
