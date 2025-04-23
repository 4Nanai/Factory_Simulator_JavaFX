package ece651.FactorySimulator.Buildings;

import ece651.FactorySimulator.Board.Algorithm.AStarPathfinder;
import ece651.FactorySimulator.Events.EventQueue;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.TestUtility;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class PhantomBuildingTest {
    @Test
    void testLoadUnderConstructionFile() throws IOException {
        FactorySimulationData data = TestUtility.getBuiltData(TestUtility.doors1_cost_load_under_construction, new EventQueue());
        assertNotNull(data);
    }

    @Test
    void testErrorCase1() throws IOException {
        FactorySimulationData data = TestUtility.getBuiltData("src/test/resources/ErrorCases/error_cannot_construct_route_from_W_to_D2.json", new EventQueue());
        assertNotNull(data);
        Building D2 = data.getExactBuilding("D2");
        Building W = data.getExactBuilding("W");
        AStarPathfinder pathfinder = new AStarPathfinder(data.getSimulationBoard());
        assertNotNull(pathfinder.astar(W.getCoordinate(), D2.getCoordinate()));
    }
}