package ece651.FactorySimulator.Builders;

import ece651.FactorySimulator.Buildings.BuildingType;
import ece651.FactorySimulator.FactorySimulationData;

import java.util.List;
import java.util.Map;

public class TypeBuilder extends DataBuilder {
    public TypeBuilder(FactorySimulationData data) {
        super(data);
    }

    @Override
    public void build() {
        List<BuildingType> types = data.getTypes();
        Map<String, BuildingType> typeMap = data.getTypeMap();
        for (BuildingType type : types) {
            typeMap.put(type.getName(), type);
        }
    }
}
