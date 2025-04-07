package ece651.FactorySimulator.Routes;

import com.fasterxml.jackson.annotation.JsonIgnore;
import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Board.IPlaceable;
import ece651.FactorySimulator.Board.SimulationBoard;

public interface IConnectable extends IPlaceable {
    /**
     * Check if the placeable can flow through the given coordinate.
     * @param sourceCoordinate the coordinate to check
     * @return true if the placeable can flow through the coordinate, false otherwise
     */
    boolean canBeConnected(Coordinate sourceCoordinate);

    /**
     * All classes that implement IConnectable should be connectable.
     * @return true
     */
    @JsonIgnore
    default boolean isConnectable() {
        return true;
    }

    /**
     * Connect provided connectable to the current connectable.
     * @param connectable the connectable to connect
     */
    void connectPrevious(IConnectable connectable);

    /**
     * Update the route flow of the connectable.
     * if new building is added, check and set the route flow
     * @param board the simulation board to check for adjacent buildings
     */
    void updateRouteFlow(SimulationBoard board);

    /**
     * Get the coordinate of the connectable.
     * @return the coordinate of the connectable
     */
    RouteFlow getRouteDirection();

    /**
     * Get the in-degree of the connectable.
     * @return the in-degree of the connectable
     */
    int getInDegree();

    /**
     * Get the out-degree of the connectable.
     * @return the out-degree of the connectable
     */
    int getOutDegree();

    /**
     * Increment the in-degree of the connectable.
     */
    void addInDegree();

    /**
     * Increment the out-degree of the connectable.
     */
    void addOutDegree();

    /**
     * Copy the connectable.
     * @return a copy of the connectable
     */
    IConnectable copyOf();
}