package ece651.FactorySimulator.Board.Algorithm;

import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Board.SimulationBoard;

public class SimulationBoardAdapter implements DimensionProvider, EdgeCostProvider{

    private SimulationBoard board;

    public  SimulationBoardAdapter(SimulationBoard board) {
        this.board = board;
    }

    //For the dimension provider methods, due to limitations with the SimulationBoard, we are representing the
    //rectangle base on the board's width and

    @Override
    public boolean isWithinBounds(Coordinate coordinate) {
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
