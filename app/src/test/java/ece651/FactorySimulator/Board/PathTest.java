package ece651.FactorySimulator.Board;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PathTest {
    @Test
    void testInitialization() {
        Path path = new Path();
        assertNotNull(path.getPath());
        assertEquals(0, path.getPathLength());
        path.pushBack(new Coordinate(1, 1));
        assertEquals(1, path.getPath().size());
        assertEquals(new Coordinate(1, 1), path.getPath().get(0));
    }

    @Test
    void testRecordInBoard() {
        SimulationBoard board = new SimulationBoard(5, 5);
        Path path = new Path();
        path.pushBack(new Coordinate(1, 1));
        path.recordInBoard(board);
        assertEquals(1, board.getPaths().size());
        assertEquals(path, board.getPaths().get(0));
    }

    @Test
    void testStartPointAndEndPoint() {
        Path path = new Path();
        path.setStartPoint(new Coordinate(1, 1));
        path.pushBack(new Coordinate(1, 2));
        path.setEndPoint(new Coordinate(1, 3));
        assertEquals(1, path.getPathLength());
        assertEquals(new Coordinate(1, 1), path.getStartPoint());
        assertEquals(new Coordinate(1, 3), path.getEndPoint());
    }
}