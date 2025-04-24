package ece651.FactorySimulator.Board;

import com.fasterxml.jackson.annotation.JsonIgnore;
import ece651.FactorySimulator.Board.Visitors.IPlaceableVisitor;
import ece651.FactorySimulator.Board.Path.Routes.IPassable;

public interface IPlaceable {
    @JsonIgnore
    default boolean isPassable() {
        return false;
    }
    @JsonIgnore
    default IPassable getPassable() {
        return null;
    }

    Coordinate getCoordinate();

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
}
