package ece651.FactorySimulator.Board.Algorithm;

import ece651.FactorySimulator.Board.Coordinate;

// Should be implemented by Board or something
// Minimal rectangle that circles the stuff on the bora
public interface DimensionProvider {
    boolean isWithinBounds(Coordinate from);
    Coordinate getTopLeft();
    Coordinate getBottomRight();
}
