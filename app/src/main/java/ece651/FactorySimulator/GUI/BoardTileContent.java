package ece651.FactorySimulator.GUI;

import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.GUI.Controllers.BaseTileController;

public class BoardTileContent<T extends BaseTileController> {
    private final Coordinate coord;
    private final ControlPairs<T> controlPairs;

    public BoardTileContent(Coordinate coord, ControlPairs<T> controlPairs) {
        this.coord = coord;
        this.controlPairs = controlPairs;
    }

    public Coordinate getCoord() {
        return coord;
    }

    public ControlPairs<T> getControlPairs() {
        return controlPairs;
    }
}
