package ece651.FactorySimulator.Buildings;

import ece651.FactorySimulator.Board.Coordinate;

public interface TileUIRefreshListener {
    void syncModelBoardToUIBoard(Coordinate coord);
    boolean syncStepsReevaluateAvailability();
    void setStepButtons(boolean enabled);
}
