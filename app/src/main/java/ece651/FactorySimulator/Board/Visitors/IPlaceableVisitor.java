package ece651.FactorySimulator.Board.Visitors;

import ece651.FactorySimulator.Board.Path.Routes.Route;
import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Buildings.Factory;
import ece651.FactorySimulator.Buildings.Mine;

/**
 * The interface for the placeable visitor.
 * This interface is used to visit the placeable on the board.
 */
public interface IPlaceableVisitor {
    void visit(Building building);
    void visit(Factory factory);
    void visit(Mine mine);
    void visit(Route route);
}
