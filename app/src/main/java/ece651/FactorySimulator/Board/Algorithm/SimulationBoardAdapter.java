package ece651.FactorySimulator.Board.Algorithm;

import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Board.SimulationBoard;

public class SimulationBoardAdapter implements DimensionProvider, EdgeCostProvider{

    private SimulationBoard board;

    public  SimulationBoardAdapter(SimulationBoard board) {
        this.board = board;
    }

    //For the dimension provider methods, we are representing a rectangle from (0,0) to  (height-1, width-1)
    // relies on promises from SimulationBoard being respected (positive width height), everything within bounds

    @Override
    public boolean isWithinBounds(Coordinate coordinate) {
//        return coordinate.getRow() >= 0 && coordinate.getColumn() >= 0
//                && coordinate.getRow()<board.
        return false;
    }

    @Override
    public Coordinate getTopLeft() {
        return null;
    }

    @Override
    public Coordinate getBottomRight() {
        return null;
    }

    @Override
    public int getCost(Coordinate from, Coordinate to) {
        return 0;
    }

    @Override
    public int getCostFinalStep(Coordinate from, Coordinate to) {
        return 0;
    }

}
