package ece651.FactorySimulator.Board.Path;

import ece651.FactorySimulator.Board.SimulationBoard;
import ece651.FactorySimulator.Events.EventQueue;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.TestUtility;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class PhantomPathTest {
    @Test
    void testRemainLength() throws IOException {
        FactorySimulationData data = TestUtility.getBuiltData(TestUtility.doors1, new EventQueue());
        SimulationBoard board = data.getSimulationBoard();
        Path path1 = Path.fromString("(2, 0) -> (2, 1) -> (2, 2) -> (2, 3) -> (2, 4)");
        Path path2 = Path.fromString("(0, 2) -> (1, 2) -> (2, 2) -> (3, 2) -> (4, 2)");
        path1.addToBoard(board);
        PhantomPath phantomPath = new PhantomPath(path2, data);
        assertEquals(2, phantomPath.remainLength);
    }
}