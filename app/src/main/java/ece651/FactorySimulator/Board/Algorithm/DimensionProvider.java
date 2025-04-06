package ece651.FactorySimulator.Board.Algorithm;

import ece651.FactorySimulator.Board.Coordinate;

// TODO: Should be implemented by Board or something
// Minimal rectangle that circles the stuff on the board plus the empty grids around
public interface DimensionProvider {
    // See if coordinate is within our rectangle(empty grids included)
    boolean isWithinBounds(Coordinate coordinate);
    // Top left grid of the rectangle (always empty)
    Coordinate getTopLeft();
    // Bottom right grid of the rectangle (always empty)
    Coordinate getBottomRight();
}
