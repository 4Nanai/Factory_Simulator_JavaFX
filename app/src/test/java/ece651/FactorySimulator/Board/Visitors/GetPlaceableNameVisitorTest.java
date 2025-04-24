package ece651.FactorySimulator.Board.Visitors;

import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Board.IPlaceable;
import ece651.FactorySimulator.Board.SimulationBoard;
import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Events.EventQueue;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Board.Path.Routes.Route;
import ece651.FactorySimulator.TestUtility;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class GetPlaceableNameVisitorTest {
    @Test
    void testGetBuildingName() throws IOException {
        FactorySimulationData data = TestUtility.getBuiltData(TestUtility.doors2, new EventQueue());
        GetPlaceableNameVisitor visitor = new GetPlaceableNameVisitor();
        SimulationBoard simulationBoard = data.getSimulationBoard();
        IPlaceable hw1 = simulationBoard.getPlaceableAt(new Coordinate(5, 5));
        hw1.accept(visitor);
        assertEquals("Hw1", visitor.getName());
        IPlaceable m1 = simulationBoard.getPlaceableAt(new Coordinate(20, 20));
        m1.accept(visitor);
        assertEquals("M1", visitor.getName());
        Building test = new Building();
        test.accept(visitor);
        assertNull(visitor.getName());
        Route route = new Route();
        route.accept(visitor);
        assertEquals("Route", visitor.getName());
    }
}