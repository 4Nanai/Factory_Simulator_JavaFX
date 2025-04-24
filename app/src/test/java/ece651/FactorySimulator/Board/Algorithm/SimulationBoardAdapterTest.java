package ece651.FactorySimulator.Board.Algorithm;

import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Board.Path.Routes.Route;
import ece651.FactorySimulator.Board.SimulationBoard;
import ece651.FactorySimulator.Buildings.Building;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SimulationBoardAdapterTest {

    @Test
    void testIsWithinBounds() {
        SimulationBoard board = new SimulationBoard(3, 4);
        SimulationBoardAdapter adapter = new SimulationBoardAdapter(board);

        assertTrue(adapter.isWithinBounds(new Coordinate(0, 0)));   //top-left
        assertTrue(adapter.isWithinBounds(new Coordinate(3, 2)));   // bottom-right

        assertFalse(adapter.isWithinBounds(new Coordinate(4, 2)));  // row out of bounds
        assertFalse(adapter.isWithinBounds(new Coordinate(3, 3)));  // column out of bounds
        assertFalse(adapter.isWithinBounds(new Coordinate(-1, 0))); // negative row
        assertFalse(adapter.isWithinBounds(new Coordinate(0, -1))); // negative column
    }

    @Test
    public void testGetTopLeftAndBottomRight() {
        SimulationBoard board = new SimulationBoard(3, 4);
        SimulationBoardAdapter adapter = new SimulationBoardAdapter(board);

        assertEquals(new Coordinate(0, 0), adapter.getTopLeft());
        assertEquals(new Coordinate(3, 2), adapter.getBottomRight());
    }

    @Test
    public void testCostEmptyGrid() {
        SimulationBoard board = new SimulationBoard(3, 3);
        SimulationBoardAdapter adapter = new SimulationBoardAdapter(board);

        Coordinate from = new Coordinate(1, 1);
        Coordinate to = new Coordinate(1, 2);

        assertEquals(1, adapter.getCost(from, to));
        assertEquals(1, adapter.getCostFinalStep(from, to));
    }

    @Test
    public void testCostWithBuilding() {
        SimulationBoard board = new SimulationBoard(3, 3);
        Coordinate to = new Coordinate(1, 2);
        board.addPlaceable(to, new Building());

        SimulationBoardAdapter adapter = new SimulationBoardAdapter(board);

        Coordinate from = new Coordinate(1, 1);

        assertEquals(Integer.MAX_VALUE, adapter.getCost(from, to));
        assertEquals(0, adapter.getCostFinalStep(from, to));
    }

    @Test
    public void testCostWithRouteConnectable() {
        SimulationBoard board = new SimulationBoard(3, 3);
        Coordinate to = new Coordinate(1, 2);

        // dummy because real Routes have complicated canBeConnected behavior we don't want to test here
        Route route = new Route() {
            @Override
            public boolean canBeConnected(Coordinate from) {
                return true;
            }
        };

        board.addPlaceable(to, route);

        SimulationBoardAdapter adapter = new SimulationBoardAdapter(board);
        Coordinate from = new Coordinate(1, 1);

        assertEquals(0, adapter.getCost(from, to));
        assertEquals(0, adapter.getCostFinalStep(from, to));
    }

    @Test
    public void testCostWithRouteUnconnectable() {
        SimulationBoard board = new SimulationBoard(3, 3);
        Coordinate to = new Coordinate(1, 2);

        // Again dummy because real Routes have complicated canBeConnected behavior we don't want to test here
        Route route = new Route() {
            @Override
            public boolean canBeConnected(Coordinate from) {
                return false;
            }
        };

        board.addPlaceable(to, route);

        SimulationBoardAdapter adapter = new SimulationBoardAdapter(board);
        Coordinate from = new Coordinate(1, 1);

        assertEquals(Integer.MAX_VALUE, adapter.getCost(from, to));
        assertEquals(Integer.MAX_VALUE, adapter.getCostFinalStep(from, to));
    }

    @Test
    public void testIllegalDirectionThrows() {
        SimulationBoard board = new SimulationBoard(3, 3);
        SimulationBoardAdapter adapter = new SimulationBoardAdapter(board);

        Coordinate from = new Coordinate(0, 0);
        Coordinate to = new Coordinate(2, 2); // Not an adjacent neighbor

        assertThrows(IllegalArgumentException.class, () -> adapter.getCost(from, to));
    }

    @Test
    public void testGetCost_outOfBounds() {
        SimulationBoard board = new SimulationBoard(3, 4);
        SimulationBoardAdapter adapter = new SimulationBoardAdapter(board);

        Coordinate from = new Coordinate(-1, 0);
        Coordinate to1 = new Coordinate(0, 0);
        Coordinate to2 = new Coordinate(-1, 1);
        Coordinate to3 = new Coordinate(4, 0);


        assertEquals(Integer.MAX_VALUE, adapter.getCost(from, to1));
        assertEquals(Integer.MAX_VALUE, adapter.getCost(to1, from));
        assertEquals(Integer.MAX_VALUE, adapter.getCost(from, to2));
        assertThrows(IllegalArgumentException.class, () -> adapter.getCost(from, to3));
    }

}