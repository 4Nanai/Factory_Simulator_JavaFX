package ece651.FactorySimulator.Builders;

import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Board.Path;
import ece651.FactorySimulator.Board.SimulationBoard;
import ece651.FactorySimulator.Events.EventQueue;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Board.Routes.IPassable;
import ece651.FactorySimulator.TestUtility;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class PathBuilderTest {
    @Test
    void testPathBuilder() throws IOException {
        FactorySimulationData data = TestUtility.getBuiltData(TestUtility.doors2, new EventQueue());
        SimulationBoard simulationBoard = data.getSimulationBoard();
        Path path1 = new Path();
        Path path2 = new Path();
        path1.setStartPoint(new Coordinate(0, 1));
        path1.pushBack(new Coordinate(0, 2));
        path1.pushBack(new Coordinate(0, 3));
        path1.pushBack(new Coordinate(1, 3));
        path1.setEndPoint(new Coordinate(1, 4));
        path2.setStartPoint(new Coordinate(1, 4));
        path2.pushBack(new Coordinate(1, 5));
        path2.pushBack(new Coordinate(2, 5));
        path2.pushBack(new Coordinate(3, 5));
        path2.setEndPoint(new Coordinate(4, 5));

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
        path1.setStartPoint(new Coordinate(0, 1));
        path1.pushBack(new Coordinate(0, 2));
        path1.pushBack(new Coordinate(0, 3));
        path1.pushBack(new Coordinate(1, 3));
        path1.setEndPoint(new Coordinate(1, 4));
        path2.setStartPoint(new Coordinate(1, 4));
        path2.pushBack(new Coordinate(1, 5));
        path2.pushBack(new Coordinate(2, 5));
        path2.pushBack(new Coordinate(3, 5));
        path2.setEndPoint(new Coordinate(4, 5));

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
        path1.setStartPoint(new Coordinate(1, 4));
        path1.pushBack(new Coordinate(2, 4));
        path1.setEndPoint(new Coordinate(3, 4));

        Path path2 = new Path();
        path2.setStartPoint(new Coordinate(3, 2));
        path2.pushBack(new Coordinate(3, 3));
        path2.setEndPoint(new Coordinate(3, 4));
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
}