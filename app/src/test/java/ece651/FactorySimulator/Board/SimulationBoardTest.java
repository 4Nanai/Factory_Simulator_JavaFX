package ece651.FactorySimulator.Board;

import ece651.FactorySimulator.Board.Path.Path;
import ece651.FactorySimulator.Board.Path.Routes.Route;
import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Buildings.Factory;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SimulationBoardTest {

    @Test
    void testEquals() {
        SimulationBoard board1 = new SimulationBoard(10, 10);
        SimulationBoard board2 = new SimulationBoard(10, 10);
        SimulationBoard board3 = new SimulationBoard(5, 5);

        // Test equality for identical boards
        assertEquals(board1, board2);

        // Test inequality for boards with different dimensions
        assertNotEquals(board1, board3);
        board1.addPlaceable(new Coordinate(0, 1), new Building());
        board2.addPlaceable(new Coordinate(0, 1), new Building());
        assertEquals(board1, board2);

        board1.addPath(Path.fromString("(1,1) -> (2,2)"));
        board2.addPath(Path.fromString("(1,1) -> (2,2)"));
        assertEquals(board1, board2);

        board3.addPlaceable(new Coordinate(0, 1), new Factory());
        assertNotEquals(board1, board3);
    }

    @Test
    void testHashCode() {
        SimulationBoard board1 = new SimulationBoard(10, 10);
        SimulationBoard board2 = new SimulationBoard(10, 10);

        // Test hashCode consistency for identical boards
        assertEquals(board1.hashCode(), board2.hashCode());

        // Add placeables and paths to test hashCode consistency
        board1.addPlaceable(new Coordinate(1, 1), new Building());
        board2.addPlaceable(new Coordinate(1, 1), new Building());
        assertEquals(board1.hashCode(), board2.hashCode());

        board1.addPath(Path.fromString("(1,1) -> (2,2)"));
        board2.addPath(Path.fromString("(1,1) -> (2,2)"));
        assertEquals(board1.hashCode(), board2.hashCode());
        board1.removePlaceable(new Coordinate(1, 1));
        assertNotEquals(board1.hashCode(), board2.hashCode());
    }

    @Test
    void testRemovePassable() {
        SimulationBoard board = new SimulationBoard(10, 10);
        Route route = new Route(new Coordinate(1, 1), board);
        route.addToBoard(board);
        assertDoesNotThrow(() -> board.removePassable(new Coordinate(1, 1)));
    }
}