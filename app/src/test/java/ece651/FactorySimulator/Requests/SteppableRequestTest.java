package ece651.FactorySimulator.Requests;

import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Board.Path;
import ece651.FactorySimulator.Board.SimulationBoard;
import ece651.FactorySimulator.Events.EventQueue;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.TestUtility;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class SteppableRequestTest {
    @Test
    void testFindSimplePath() throws IOException {
        FactorySimulationData data = TestUtility.getBuiltData(TestUtility.doors2, new EventQueue());
        Path path1 = new Path();
        Path path2 = new Path();

        path1.setStartPoint(new Coordinate(0 , 0));
        path1.pushBack(new Coordinate(0, 1));
        path1.pushBack(new Coordinate(0, 2));
        path1.pushBack(new Coordinate(0, 3));
        path1.pushBack(new Coordinate(0, 4));
        path1.pushBack(new Coordinate(0, 5));
        path1.setEndPoint(new Coordinate(1, 5));
        path2.setStartPoint(new Coordinate(1, 5));
        path2.pushBack(new Coordinate(2, 5));
        path2.pushBack(new Coordinate(3, 5));
        path2.pushBack(new Coordinate(4, 5));

        SimulationBoard simulationBoard = data.getSimulationBoard();
        path1.addToBoard(simulationBoard);
        path2.addToBoard(simulationBoard);

        assertDoesNotThrow(() -> {
            new SteppableRequest("door", "D", "Hw1", 0, data, new Coordinate(0, 0), new Coordinate(5, 5));
        });
    }

    @Test
    void testFindPathMorePossibility() throws IOException {
        FactorySimulationData data = TestUtility.getBuiltData(TestUtility.doors2, new EventQueue());
        Path path1 = new Path();
        Path path2 = new Path();
        Path path3 = new Path();
        Path path4 = new Path();

        path1.setStartPoint(new Coordinate(0 , 0));
        path1.pushBack(new Coordinate(0, 1));
        path1.pushBack(new Coordinate(0, 2));
        path1.pushBack(new Coordinate(0, 3));
        path1.pushBack(new Coordinate(0, 4));
        path1.pushBack(new Coordinate(0, 5));
        path1.setEndPoint(new Coordinate(1, 5));
        path2.setStartPoint(new Coordinate(1, 5));
        path2.pushBack(new Coordinate(2, 5));
        path2.pushBack(new Coordinate(3, 5));
        path2.pushBack(new Coordinate(3, 4));
        path2.pushBack(new Coordinate(4, 4));
        path2.pushBack(new Coordinate(3, 4));
        path2.setEndPoint(new Coordinate(3, 3));

        path3.setStartPoint(new Coordinate(0 , 0));
        path3.pushBack(new Coordinate(1, 0));
        path3.pushBack(new Coordinate(2, 0));
        path3.pushBack(new Coordinate(3, 0));
        path3.pushBack(new Coordinate(3, 1));
        path3.pushBack(new Coordinate(3, 2));
        path3.pushBack(new Coordinate(3, 3));
        path3.pushBack(new Coordinate(2, 3));
        path3.pushBack(new Coordinate(1, 3));
        path3.pushBack(new Coordinate(0, 3));

        path4.setStartPoint(new Coordinate(3, 1));
        path4.pushBack(new Coordinate(3, 2));
        path4.pushBack(new Coordinate(3, 3));
        path4.pushBack(new Coordinate(3, 4));
        path4.pushBack(new Coordinate(3, 5));
        path4.setEndPoint(new Coordinate(4, 5));

        SimulationBoard simulationBoard = data.getSimulationBoard();
        path1.addToBoard(simulationBoard);
        path2.addToBoard(simulationBoard);
        path3.addToBoard(simulationBoard);
        path4.addToBoard(simulationBoard);

        SteppableRequest steppableRequest = new SteppableRequest("door", "D", "Hw1", 0, data, new Coordinate(0, 0), new Coordinate(5, 5));

        Path path5 = new Path();
        path5.setStartPoint(new Coordinate(0 , 0));
        path5.pushBack(new Coordinate(1, 0));
        path5.pushBack(new Coordinate(2, 0));
        path5.pushBack(new Coordinate(3, 0));
        path5.pushBack(new Coordinate(3, 1));
        path5.pushBack(new Coordinate(3, 2));
        path5.pushBack(new Coordinate(3, 3));
        path5.pushBack(new Coordinate(3, 4));
        path5.pushBack(new Coordinate(3, 5));
        path5.pushBack(new Coordinate(4, 5));
        path5.setEndPoint(new Coordinate(5, 5));

        assertEquals(path5, steppableRequest.getOrderPath());
        String expected = "(0, 0) -> (1, 0) -> (2, 0) -> (3, 0) -> (3, 1) -> (3, 2) -> (3, 3) -> (3, 4) -> (3, 5) -> (4, 5) -> (5, 5)";
        assertEquals(expected, steppableRequest.getOrderPath().toString());
    }
}