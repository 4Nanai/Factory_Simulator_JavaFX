package ece651.FactorySimulator.Builders;

import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Types.Type;

import java.util.List;
import java.util.Map;

public class TypeBuilder extends DataBuilder {
    public TypeBuilder(FactorySimulationData data) {
        super(data);
    }

    @Override
    public void build() {
        List<Type> types = data.getTypes();
        Map<String, Type> typeMap = data.getTypeMap();
        for (Type type : types) {
            typeMap.put(type.getName(), type);
        }
    }
}
