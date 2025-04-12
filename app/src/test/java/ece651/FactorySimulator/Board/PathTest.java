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

    @Test
    void testFromString() {
        String pathString = "(1,1) -> (2,1) -> (3,1)";
        Path path = Path.fromString(pathString);
        assertEquals(new Coordinate(1, 1), path.getStartPoint());
        assertEquals(new Coordinate(3, 1), path.getEndPoint());
        assertEquals(1, path.getPathLength());
        assertEquals(new Coordinate(2, 1), path.getPath().get(0));

        String pathString1 = "(1, 1)";
        Path path1 = Path.fromString(pathString1);
        assertEquals(new Coordinate(1, 1), path1.getStartPoint());
        assertEquals(new Coordinate(1, 1), path1.getEndPoint());
        assertEquals(0, path1.getPathLength());
    }
    @Test
    void toStringIncludesStartPointPathAndEndPoint() {
        Path path = new Path();
        path.setStartPoint(new Coordinate(0, 0));
        path.pushBack(new Coordinate(1, 1));
        path.pushBack(new Coordinate(2, 2));
        path.setEndPoint(new Coordinate(3, 3));
        assertEquals("(0, 0) -> (1, 1) -> (2, 2) -> (3, 3)", path.toString());
    }

    @Test
    void toStringHandlesEmptyPath() {
        Path path = new Path();
        assertEquals("", path.toString());
    }

    @Test
    void toStringHandlesOnlyStartPoint() {
        Path path = new Path();
        path.setStartPoint(new Coordinate(0, 0));
        assertEquals("(0, 0) -> ", path.toString());
    }

    @Test
    void toStringHandlesOnlyEndPoint() {
        Path path = new Path();
        path.setEndPoint(new Coordinate(3, 3));
        assertEquals(" -> (3, 3)", path.toString());
    }

    @Test
    void equalsReturnsTrueForIdenticalPaths() {
        Path path1 = new Path();
        path1.setStartPoint(new Coordinate(0, 0));
        path1.pushBack(new Coordinate(1, 1));
        path1.setEndPoint(new Coordinate(2, 2));

        Path path2 = new Path();
        path2.setStartPoint(new Coordinate(0, 0));
        path2.pushBack(new Coordinate(1, 1));
        path2.setEndPoint(new Coordinate(2, 2));

        assertEquals(path1, path2);
    }

    @Test
    void equalsReturnsFalseForDifferentPaths() {
        Path path1 = new Path();
        path1.setStartPoint(new Coordinate(0, 0));
        path1.pushBack(new Coordinate(1, 1));
        path1.setEndPoint(new Coordinate(2, 2));

        Path path2 = new Path();
        path2.setStartPoint(new Coordinate(0, 0));
        path2.pushBack(new Coordinate(1, 2));
        path2.setEndPoint(new Coordinate(2, 2));

        assertNotEquals(path1, path2);
    }

    @Test
    void hashCodeIsConsistentWithEquals() {
        Path path1 = new Path();
        path1.setStartPoint(new Coordinate(0, 0));
        path1.pushBack(new Coordinate(1, 1));
        path1.setEndPoint(new Coordinate(2, 2));

        Path path2 = new Path();
        path2.setStartPoint(new Coordinate(0, 0));
        path2.pushBack(new Coordinate(1, 1));
        path2.setEndPoint(new Coordinate(2, 2));

        assertEquals(path1.hashCode(), path2.hashCode());
    }

    @Test
    void testStartPointAndEndPointConstruction() {
        SimulationBoard board = new SimulationBoard(6, 6);
        Path path = Path.fromString("(1, 1) -> (1, 2)");
        assertEquals(new Coordinate(1, 1), path.getStartPoint());
        assertEquals(new Coordinate(1, 2), path.getEndPoint());
        assertEquals(0, path.getPathLength());
        path.addToBoard(board);
        assertNotNull(board.getPlaceableAt(new Coordinate(1, 1)));
        assertNotNull(board.getPlaceableAt(new Coordinate(1, 2)));

        SimulationBoard board1 = new SimulationBoard(6, 6);
        Path path1 = new Path();
        path1.pushBack(new Coordinate(1, 1));
        path1.pushBack(new Coordinate(1, 2));
        path1.addToBoard(board1);
        assertNotNull(board1.getPlaceableAt(new Coordinate(1, 1)));
        assertNotNull(board1.getPlaceableAt(new Coordinate(1, 2)));
        assertNotEquals(board, board1);
    }
}