package ece651.FactorySimulator.Board.Algorithm;

import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Board.Path;
import ece651.FactorySimulator.Board.SimulationBoard;
import ece651.FactorySimulator.Buildings.Building;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AStarPathfinderTest {
    @Test
    public void testReusePath() {
        SimulationBoard board = new SimulationBoard(6, 6);

        Path path = Path.fromString("(0,0) -> (0,1) -> (0,2) -> (0,3) -> (0,4) -> (0,5) -> (1,5) -> (1,4)");
        path.addToBoard(board);
        board.addPlaceable(new Coordinate(1,4), new Building());

        Coordinate start = new Coordinate(0, 0);
        Coordinate goal = new Coordinate(1, 4);

        AStarPathfinder pathfinder = new AStarPathfinder(board);

        Path expected = Path.fromString("(0,0) -> (0,1) -> (0,2) -> (0,3) -> (0,4) -> (1,4)");
        Path actual = pathfinder.astar(start, goal);

        assertEquals(expected, actual);
    }

    @Test
    public void testReusePath2() {
        SimulationBoard board = new SimulationBoard(6, 6);

        Path path = Path.fromString("(1,1) -> (1,2) -> (1,3)");
        path.addToBoard(board);
        board.addPlaceable(new Coordinate(1,4), new Building());

        Coordinate start = new Coordinate(0, 0);
        Coordinate goal = new Coordinate(1, 4);

        AStarPathfinder pathfinder = new AStarPathfinder(board);

        Path expected = Path.fromString("(0,0) -> (0,1) -> (1,1) -> (1,2) -> (1,3) -> (1,4)");
        Path actual = pathfinder.astar(start, goal);

        assertEquals(expected, actual);
    }

    @Test
    public void testUnreachableGoal() {
        SimulationBoard board = new SimulationBoard(6, 6);

        // Place buildings around it and route of wrong direction on it to make it unreachable
        Coordinate goal = new Coordinate(3, 3);
        Coordinate[] neighbors = {
                new Coordinate(2, 3),
                new Coordinate(4, 3),
                new Coordinate(3, 2),
        };
        for (Coordinate c : neighbors) {
            board.addPlaceable(c, new Building());
        }
        Path path = Path.fromString("(3,2) -> (3,3) -> (3,4)");
        path.addToBoard(board);
        Coordinate start = new Coordinate(0, 0);
        AStarPathfinder pathfinder = new AStarPathfinder(board);
        Path actual = pathfinder.astar(start, goal);

        assertNull(actual);

    }


}