package ece651.FactorySimulator.Board.Algorithm;

import ece651.FactorySimulator.Board.Coordinate;


/**
 * Minimal rectangle that circles the stuff on the board plus the empty grids around
 */
public interface DimensionProvider {
    /**
     * See if coordinate is within our rectangle(empty grids included)
     * @param coordinate the coordinate to check
     * @return true if within bound
     */
    boolean isWithinBounds(Coordinate coordinate);

    /**
     * @return Top left(smallest row and column) grid of the rectangle (always empty)
     */
    Coordinate getTopLeft();

    /**
     * @return Bottom Right(largest row and column) grid of the rectangle (always empty)
     */
    Coordinate getBottomRight();
}
