package ece651.FactorySimulator.Board.Visitors;

import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Buildings.Factory;
import ece651.FactorySimulator.Buildings.Mine;

public interface IPlaceableVisitor {
    void visit(Building building);
    void visit(Factory factory);
    void visit(Mine mine);
}
