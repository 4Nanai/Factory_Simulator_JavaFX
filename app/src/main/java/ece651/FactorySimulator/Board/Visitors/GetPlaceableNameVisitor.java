package ece651.FactorySimulator.Board.Visitors;

import ece651.FactorySimulator.Board.Path.Routes.Route;
import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Buildings.Factory;
import ece651.FactorySimulator.Buildings.Mine;
import ece651.FactorySimulator.Buildings.DronePort;

/**
 * The visitor that gets the name of the placeable (As an example for testing).
 * This visitor is used to get the name of the placeable on the board.
 */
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

    @Override
    public void visit(DronePort dronePort) {
        name = dronePort.getName();
    }

    @Override
    public void visit(Route route) {
        name = "Route";
    }

    public String getName() {
        return name;
    }
}
