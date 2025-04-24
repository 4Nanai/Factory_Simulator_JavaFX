package ece651.FactorySimulator.Builders;

import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Board.IPlaceable;
import ece651.FactorySimulator.Board.Path.Path;
import ece651.FactorySimulator.Board.SimulationBoard;
import ece651.FactorySimulator.Events.EventQueue;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Board.Path.Routes.IPassable;
import ece651.FactorySimulator.TestUtility;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PathBuilderTest {
    @Test
    void testPathBuilder() throws IOException {
        FactorySimulationData data = TestUtility.getBuiltData(TestUtility.doors2, new EventQueue());
        SimulationBoard simulationBoard = data.getSimulationBoard();
        Path path1 = new Path();
        Path path2 = new Path();
        path1.setStartPoint(new Coordinate(0, 0));
        path1.pushBack(new Coordinate(0, 1));
        path1.pushBack(new Coordinate(0, 2));
        path1.pushBack(new Coordinate(0, 3));
        path1.pushBack(new Coordinate(1, 3));
        path1.pushBack(new Coordinate(1, 4));
        path1.setEndPoint(new Coordinate(1, 5));
        path2.setStartPoint(new Coordinate(1, 3));
        path2.pushBack(new Coordinate(1, 4));
        path2.pushBack(new Coordinate(1, 5));
        path2.pushBack(new Coordinate(2, 5));
        path2.pushBack(new Coordinate(3, 5));
        path2.pushBack(new Coordinate(4, 5));
        path2.setEndPoint(new Coordinate(5, 5));

        simulationBoard.addPath(path1);
        simulationBoard.addPath(path2);

        PathBuilder pathBuilder = new PathBuilder(data);
        pathBuilder.build();

        // Check if the paths are built correctly
        IPassable route01 = (IPassable)simulationBoard.getPlaceableAt(new Coordinate(0, 1));
        IPassable route02 = (IPassable)simulationBoard.getPlaceableAt(new Coordinate(0, 2));
        IPassable route03 = (IPassable)simulationBoard.getPlaceableAt(new Coordinate(0, 3));
        IPassable route13 = (IPassable)simulationBoard.getPlaceableAt(new Coordinate(1, 3));
        IPassable route14 = (IPassable)simulationBoard.getPlaceableAt(new Coordinate(1, 4));
        IPassable route15 = (IPassable)simulationBoard.getPlaceableAt(new Coordinate(1, 5));
        IPassable route25 = (IPassable)simulationBoard.getPlaceableAt(new Coordinate(2, 5));
        IPassable route35 = (IPassable)simulationBoard.getPlaceableAt(new Coordinate(3, 5));
        IPassable route45 = (IPassable)simulationBoard.getPlaceableAt(new Coordinate(4, 5));
        assertRouteCorrectness(route01, 1, 2);
        assertRouteCorrectness(route02, 1, 1);
        assertRouteCorrectness(route03, 1, 1);
        assertRouteCorrectness(route13, 1, 1);
        assertRouteCorrectness(route14, 1, 1);
        assertRouteCorrectness(route15, 1, 1);
        assertRouteCorrectness(route25, 1, 1);
        assertRouteCorrectness(route35, 1, 1);
        assertRouteCorrectness(route45, 2, 1);
        assertTrue(route01.getRouteDirection().isEAST_OUT());
        assertTrue(route02.getRouteDirection().isEAST_OUT());
        assertTrue(route03.getRouteDirection().isSOUTH_OUT());
        assertTrue(route13.getRouteDirection().isEAST_OUT());
        assertTrue(route14.getRouteDirection().isEAST_OUT());
        assertTrue(route15.getRouteDirection().isSOUTH_OUT());
        assertTrue(route25.getRouteDirection().isSOUTH_OUT());
        assertTrue(route35.getRouteDirection().isSOUTH_OUT());
        assertTrue(route45.getRouteDirection().isSOUTH_OUT());
    }

    @Test
    void testPathBuilderReversely() throws IOException {
        FactorySimulationData data = TestUtility.getBuiltData(TestUtility.doors2, new EventQueue());
        SimulationBoard simulationBoard = data.getSimulationBoard();
        Path path1 = new Path();
        Path path2 = new Path();
        path1.setStartPoint(new Coordinate(0, 0));
        path1.pushBack(new Coordinate(0, 1));
        path1.pushBack(new Coordinate(0, 2));
        path1.pushBack(new Coordinate(0, 3));
        path1.pushBack(new Coordinate(1, 3));
        path1.pushBack(new Coordinate(1, 4));
        path1.setEndPoint(new Coordinate(1, 5));
        path2.setStartPoint(new Coordinate(1, 3));
        path2.pushBack(new Coordinate(1, 4));
        path2.pushBack(new Coordinate(1, 5));
        path2.pushBack(new Coordinate(2, 5));
        path2.pushBack(new Coordinate(3, 5));
        path2.pushBack(new Coordinate(4, 5));
        path2.setEndPoint(new Coordinate(5, 5));

        simulationBoard.addPath(path2);
        simulationBoard.addPath(path1);

        PathBuilder pathBuilder = new PathBuilder(data);
        pathBuilder.build();

        // Check if the paths are built correctly
        IPassable route01 = (IPassable)simulationBoard.getPlaceableAt(new Coordinate(0, 1));
        IPassable route02 = (IPassable)simulationBoard.getPlaceableAt(new Coordinate(0, 2));
        IPassable route03 = (IPassable)simulationBoard.getPlaceableAt(new Coordinate(0, 3));
        IPassable route13 = (IPassable)simulationBoard.getPlaceableAt(new Coordinate(1, 3));
        IPassable route14 = (IPassable)simulationBoard.getPlaceableAt(new Coordinate(1, 4));
        IPassable route15 = (IPassable)simulationBoard.getPlaceableAt(new Coordinate(1, 5));
        IPassable route25 = (IPassable)simulationBoard.getPlaceableAt(new Coordinate(2, 5));
        IPassable route35 = (IPassable)simulationBoard.getPlaceableAt(new Coordinate(3, 5));
        IPassable route45 = (IPassable)simulationBoard.getPlaceableAt(new Coordinate(4, 5));
        assertRouteCorrectness(route01, 1, 2);
        assertRouteCorrectness(route02, 1, 1);
        assertRouteCorrectness(route03, 1, 1);
        assertRouteCorrectness(route13, 1, 1);
        assertRouteCorrectness(route14, 1, 1);
        assertRouteCorrectness(route15, 1, 1);
        assertRouteCorrectness(route25, 1, 1);
        assertRouteCorrectness(route35, 1, 1);
        assertRouteCorrectness(route45, 2, 1);
        assertTrue(route01.getRouteDirection().isEAST_OUT());
        assertTrue(route02.getRouteDirection().isEAST_OUT());
        assertTrue(route03.getRouteDirection().isSOUTH_OUT());
        assertTrue(route13.getRouteDirection().isEAST_OUT());
        assertTrue(route14.getRouteDirection().isEAST_OUT());
        assertTrue(route15.getRouteDirection().isSOUTH_OUT());
        assertTrue(route25.getRouteDirection().isSOUTH_OUT());
        assertTrue(route35.getRouteDirection().isSOUTH_OUT());
        assertTrue(route45.getRouteDirection().isSOUTH_OUT());
    }

    private static void assertRouteCorrectness(IPassable route01, int indegree, int outDegree) {
        assertNotNull(route01);
        assertEquals(indegree, route01.getInDegree());
        assertEquals(outDegree, route01.getOutDegree());
    }

    @Test
    void testTwoPathMergeInOnePlace() throws IOException {
        FactorySimulationData data = TestUtility.getBuiltData(TestUtility.doors2, new EventQueue());
        SimulationBoard simulationBoard = data.getSimulationBoard();
        Path path1 = new Path();
        path1.setStartPoint(new Coordinate(0, 4));
        path1.pushBack(new Coordinate(1, 4));
        path1.pushBack(new Coordinate(2, 4));
        path1.pushBack(new Coordinate(3, 4));
        path1.setEndPoint(new Coordinate(4, 4));

        Path path2 = new Path();
        path2.setStartPoint(new Coordinate(3, 1));
        path2.pushBack(new Coordinate(3, 2));
        path2.pushBack(new Coordinate(3, 3));
        path2.pushBack(new Coordinate(3, 4));
        path2.setEndPoint(new Coordinate(3, 5));
        simulationBoard.addPath(path2);
        simulationBoard.addPath(path1);
        PathBuilder pathBuilder = new PathBuilder(data);
        pathBuilder.build();

        // Check if the paths are built correctly
        IPassable route14 = (IPassable)simulationBoard.getPlaceableAt(new Coordinate(1, 4));
        IPassable route24 = (IPassable)simulationBoard.getPlaceableAt(new Coordinate(2, 4));
        IPassable route34 = (IPassable)simulationBoard.getPlaceableAt(new Coordinate(3, 4));
        IPassable route32 = (IPassable)simulationBoard.getPlaceableAt(new Coordinate(3, 2));
        IPassable route33 = (IPassable)simulationBoard.getPlaceableAt(new Coordinate(3, 3));
        assertRouteCorrectness(route14, 0, 1);
        assertRouteCorrectness(route24, 1, 1);
        assertRouteCorrectness(route34, 2, 0);
        assertRouteCorrectness(route32, 0, 1);
        assertRouteCorrectness(route33, 1, 1);
        assertTrue(route34.getRouteDirection().isNORTH_IN());
        assertTrue(route34.getRouteDirection().isWEST_IN());
    }

    @Test
    void testBuildDoors1WithRouteCorrectly() throws IOException {
        FactorySimulationData data = TestUtility.getBuiltData(TestUtility.doors1, new EventQueue());
        Path path1 = Path.fromString("(15, 15) -> (15, 14) -> (15, 13) -> (15, 12) -> (14, 12) -> (13, 12) -> (12, 12) -> (11, 12) -> (10, 12) -> (9, 12) -> (9, 11) -> (8, 11) -> (8, 10) -> (7, 10) -> (7, 9) -> (7, 8) -> (7, 7) -> (6, 7) -> (5, 7) -> (4, 7) -> (4, 6) -> (3, 6) -> (2, 6) -> (1, 6) -> (1, 5) -> (1, 4) -> (1, 3) -> (0, 3) -> (0, 2) -> (0, 1) -> (0, 0)");
        Path path2 = Path.fromString("(10, 10) -> (9, 10) -> (8, 10) -> (8, 9) -> (8, 8) -> (7, 8) -> (6, 8) -> (5, 8) -> (4, 8) -> (3, 8) -> (2, 8) -> (1, 8) -> (0, 8) -> (0, 7) -> (0, 6) -> (0, 5) -> (0, 4) -> (0, 3) -> (0, 2) -> (0, 1) -> (0, 0)");
        SimulationBoard simulationBoard = data.getSimulationBoard();
        path1.addToBoard(simulationBoard);
        path2.addToBoard(simulationBoard);
        IPassable coord78 = (IPassable) simulationBoard.getPlaceableAt(new Coordinate(7, 8));
        assertEquals(2, coord78.getInDegree());
        assertEquals(2, coord78.getOutDegree());
    }

    @Test
    void testBuildDoor1WithRouteStepByStep() throws IOException {
        FactorySimulationData data = FactorySimulationData.loadJsonToData(TestUtility.doors1_with_route);
        DataBuilder dataBuilder = new DataBuilder(data);
        dataBuilder.buildMetaData();
        SimulationBoardBuilder simulationBoardBuilder = new SimulationBoardBuilder(data);
        simulationBoardBuilder.build();

        SimulationBoard simulationBoard = data.getSimulationBoard();
        List<Path> paths = simulationBoard.getPaths();
        paths.stream().limit(2).forEach(path -> path.build(simulationBoard));
        paths.get(2).build(simulationBoard);
        IPlaceable coord01 = simulationBoard.getPlaceableAt(new Coordinate(0, 1));
        paths.get(3).build(simulationBoard);

        paths.get(4).build(simulationBoard);
    }
}