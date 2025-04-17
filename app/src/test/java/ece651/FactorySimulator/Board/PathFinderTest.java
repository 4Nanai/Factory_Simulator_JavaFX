package ece651.FactorySimulator.Board;

import ece651.FactorySimulator.Board.Path.Path;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PathFinderTest {

    @Test
    void testFindShortestPath() {
        SimulationBoard board = new SimulationBoard(6, 6);
        Coordinate start = new Coordinate(0, 0);
        Coordinate end = new Coordinate(5, 5);
        Path path1 = Path.fromString("(0,0) -> (1,0) -> (2,0) -> (3,0) -> (4,0) -> (5,0) -> (5,1) -> (5,2) -> (5,3) -> (5,4) -> (4, 4) -> (4, 3) -> (4, 2) -> (4, 1) -> (3, 1) -> (3, 2) -> (3, 3) -> (3, 4) -> (3, 5) -> (4, 5) -> (5, 5)");
        Path path2 = Path.fromString("(0,0) -> (0,1) -> (0,2) -> (0,3) -> (0,4) -> (0,5) -> (1,5) -> (1,4) -> (1,3) -> (1,2) -> (1,1) -> (2, 1) -> (2, 2) -> (2, 3) -> (2, 4) -> (2, 5) -> (3, 5)");
        path1.addToBoard(board);
        path2.addToBoard(board);
        Path path = PathFinder.findShortestPath(board, start, end);
        Path expected = Path.fromString("(0,0) -> (0,1) -> (0,2) -> (0,3) -> (0,4) -> (0,5) -> (1,5) -> (1,4) -> (1,3) -> (1,2) -> (1,1) -> (2, 1) -> (2, 2) -> (2, 3) -> (2, 4) -> (2, 5) -> (3, 5) -> (4,5) -> (5,5)");
        assertNotNull(path);
        assertEquals(expected, path);
    }
}