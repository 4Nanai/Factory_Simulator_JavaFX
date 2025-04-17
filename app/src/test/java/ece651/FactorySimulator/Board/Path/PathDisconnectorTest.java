package ece651.FactorySimulator.Board.Path;

import ece651.FactorySimulator.Board.Algorithm.AStarPathfinder;
import ece651.FactorySimulator.Board.PathFinder;
import ece651.FactorySimulator.Board.SimulationBoard;
import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Events.EventQueue;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.TestUtility;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class PathDisconnectorTest {
    private FactorySimulationData data;
    private SimulationBoard board;
    @BeforeEach
    void setUp() throws IOException {
        // Initialize any necessary objects or state before each test
        data = TestUtility.getBuiltData(TestUtility.doors1_with_route, new EventQueue());
        board = data.getSimulationBoard();
    }

    @Test
    void testSimpleDeleteConnection() throws IOException {
        Building D = data.getExactBuilding("D");
        Building Hi = data.getExactBuilding("Hi");
        assertTrue(D.isSourceConnected(Hi));
        assertTrue(PathDisconnector.deleteConnection(board, Hi, D).isEmpty());
        assertFalse(D.isSourceConnected(Hi));
        data.saveJsonToFile(TestUtility.doors1_with_route_after_delete_connection);
        assertThrows(IllegalArgumentException.class, () -> PathFinder.findShortestPath(board, Hi.getCoordinate(), D.getCoordinate()));
        assertTrue(D.findUndocumentedBuildingsProvidingRecipes().contains(Hi.getName()));
        assertTrue(D.findUnconnectedSource().contains(Hi.getName()));
        AStarPathfinder pathfinder = new AStarPathfinder(board);
        Path actualPath = assertDoesNotThrow(() -> pathfinder.astar(Hi.getCoordinate(), D.getCoordinate()));
        assertEquals(Path.fromString("(10, 10) -> (9, 10) -> (8, 10) -> (7, 10) -> (7, 9) -> (7, 8) -> (7, 7) -> (7, 6) -> (6, 6) -> (5, 6) -> (4, 6) -> (3, 6) -> (2, 6) -> (1, 6) -> (1, 5) -> (1, 4) -> (1, 3) -> (1, 2) -> (0, 2) -> (0, 1) -> (0, 0)"), actualPath);
    }

    @Test
    void testReturnFalse() {
        assertFalse(PathDisconnector.deleteConnection(null, new Building(), new Building()).isEmpty());
        assertFalse(PathDisconnector.deleteConnection(board, null, new Building()).isEmpty());
        assertFalse(PathDisconnector.deleteConnection(board, new Building(), null).isEmpty());
        assertFalse(PathDisconnector.deleteConnection(board, new Building(), data.getExactBuilding("D")).isEmpty());
        assertFalse(PathDisconnector.deleteConnection(board, data.getExactBuilding("D"), new Building()).isEmpty());
        assertFalse(PathDisconnector.deleteConnection(board, data.getExactBuilding("D"), data.getExactBuilding("D")).isEmpty());
    }
}