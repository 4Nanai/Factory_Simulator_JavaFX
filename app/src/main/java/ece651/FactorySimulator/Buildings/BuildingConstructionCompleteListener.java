package ece651.FactorySimulator.Buildings;

import ece651.FactorySimulator.Board.Coordinate;

public interface BuildingConstructionCompleteListener {
    void syncModelBoardToUIBoard(Coordinate coord);
    boolean syncStepsReevaluateAvailability();
}
