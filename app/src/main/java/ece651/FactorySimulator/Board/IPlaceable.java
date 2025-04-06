package ece651.FactorySimulator.Board;

import com.fasterxml.jackson.annotation.JsonIgnore;
import ece651.FactorySimulator.Board.Visitors.IPlaceableVisitor;

public interface IPlaceable {
    /**
     * Check if the placeable can flow through the given coordinate.
     * @param sourceCoordinate the coordinate to check
     * @return true if the placeable can flow through the coordinate, false otherwise
     */
    @JsonIgnore
    default boolean canFlowThrough(Coordinate sourceCoordinate) {
        return false;
    }

    Coordinate getCoordinate();

    default void connectToPlaceable(IPlaceable placeable) {
        // Default implementation does nothing
    }

    /**
     * Add the placeable to the board.
     *
     * @param board the board to add the placeable to
     */
    void addToBoard(SimulationBoard board);

    /**
     * Accept a visitor to visit the placeable.
     * @param visitor the visitor to visit the placeable
     */
    void accept(IPlaceableVisitor visitor);

    /**
     * Get the copy of the placeable.
     * @return the copy of the placeable
     */
    default IPlaceable copyOf() {
        return null;
    }
}
