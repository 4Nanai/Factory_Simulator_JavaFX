package ece651.FactorySimulator.Buildings;

import ece651.FactorySimulator.Types.Type;

public class Factory extends Building{
    private final Type type;

    public Factory(Building building, Type type) {
        super(building);
        this.type = type;
    }
}
