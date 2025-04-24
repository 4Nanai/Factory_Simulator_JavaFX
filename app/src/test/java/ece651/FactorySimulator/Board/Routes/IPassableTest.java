package ece651.FactorySimulator.Board.Routes;

import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Board.IPlaceable;
import ece651.FactorySimulator.Board.Path.Routes.IPassable;
import ece651.FactorySimulator.Board.Path.Routes.Route;
import ece651.FactorySimulator.Board.SimulationBoard;
import ece651.FactorySimulator.Events.EventQueue;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.TestUtility;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class IPassableTest {
    @Test
    void testCast() throws IOException {
        FactorySimulationData data = TestUtility.getBuiltData(TestUtility.doors2, new EventQueue());
        SimulationBoard simulationBoard = data.getSimulationBoard();
        Route route33 = new Route(new Coordinate(3, 3), simulationBoard);
        Route route23 = new Route(new Coordinate(2, 3), simulationBoard);
        Route route43 = new Route(new Coordinate(4, 3), simulationBoard);
        Route route32 = new Route(new Coordinate(3, 2), simulationBoard);
        Route route34 = new Route(new Coordinate(3, 4), simulationBoard);
        route33.addToBoard(simulationBoard);
        route23.addToBoard(simulationBoard);
        route43.addToBoard(simulationBoard);
        route32.addToBoard(simulationBoard);
        route34.addToBoard(simulationBoard);
        IPassable route33Connectable = getIConnectable(simulationBoard, route33);
        IPassable route23Connectable = getIConnectable(simulationBoard, route23);
        IPassable route43Connectable = getIConnectable(simulationBoard, route43);
        IPassable route32Connectable = getIConnectable(simulationBoard, route32);
        IPassable route34Connectable = getIConnectable(simulationBoard, route34);
        assertTrue(route33Connectable.canBeConnected(route23Connectable.getCoordinate()));
        route33Connectable.connectPrevious(route23Connectable);
        assertTrue(route33Connectable.canBeConnected(route43Connectable.getCoordinate()));
        route33Connectable.connectPrevious(route43Connectable);
        assertTrue(route33Connectable.canBeConnected(route32Connectable.getCoordinate()));
        route33Connectable.connectPrevious(route32Connectable);
        assertFalse(route33Connectable.canBeConnected(route34Connectable.getCoordinate()));
        assertThrows(IllegalArgumentException.class, () -> route33Connectable.connectPrevious(route34Connectable));
        assertEquals(route32, route32Connectable);
        assertEquals(route23, route23Connectable);
        assertEquals(route43, route43Connectable);
        assertEquals(route34, route34Connectable);
        assertEquals(route33, route33Connectable);
    }

    private static IPassable getIConnectable(SimulationBoard simulationBoard, Route route33) {
        IPlaceable route33Placement = simulationBoard.getPlaceableAt(route33.getCoordinate());
        assertTrue(route33Placement.isPassable());
        IPassable route33Connectable = route33Placement.getPassable();
        return route33Connectable;
    }

    @Test
    void testInDegree() {
        Route route = new Route(new Coordinate(5, 4), null);
        assertEquals(0, route.getInDegree());
        route.addInDegree();
        assertEquals(1, route.getInDegree());
    }
}