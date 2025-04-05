package ece651.FactorySimulator.Builders;

import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Board.SimulationBoard;
import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Events.EventQueue;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.TestUtility;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SimulationBoardBuilderTest {
    @Test
    void testBuild() throws IOException {
        FactorySimulationData data = TestUtility.getBuiltData(TestUtility.doors2, new EventQueue());
        SimulationBoard simulationBoard = data.getSimulationBoard();
        Map<Coordinate, Building> buildingPlacements = simulationBoard.getBuildingPlacements();
        assertFalse(buildingPlacements.isEmpty());
        Building d = data.getExactBuilding("D");
        Building hw1 = data.getExactBuilding("Hw1");
        Building hw2 = data.getExactBuilding("Hw2");
        Building w = data.getExactBuilding("W");
        Building m1 = data.getExactBuilding("M1");
        Building m2 = data.getExactBuilding("M2");
        assertEquals(buildingPlacements.get(new Coordinate(0, 0)), d);
        assertEquals(buildingPlacements.get(new Coordinate(5, 5)), hw1);
        assertEquals(buildingPlacements.get(new Coordinate(10, 10)), hw2);
        assertEquals(buildingPlacements.get(new Coordinate(15, 15)), w);
        assertEquals(buildingPlacements.get(new Coordinate(20, 20)), m1);
        assertEquals(buildingPlacements.get(new Coordinate(25, 25)), m2);
    }
}