package ece651.FactorySimulator.Board.Visitors;

import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Buildings.Factory;
import ece651.FactorySimulator.Buildings.Mine;

public class GetPlaceableNameVisitor implements IPlaceableVisitor {
    private String name;
    @Override
    public void visit(Building building) {
        name = building.getName();
    }

    @Override
    public void visit(Factory factory) {
        name = factory.getName();
    }

    @Override
    public void visit(Mine mine) {
        name = mine.getName();
    }

    public String getName() {
        return name;
    }
}
