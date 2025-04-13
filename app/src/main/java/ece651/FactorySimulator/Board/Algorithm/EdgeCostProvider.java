package ece651.FactorySimulator.Board.Algorithm;

import ece651.FactorySimulator.Board.Coordinate;

/**
 * provides the weight associated with a edge between grid nodes.
 * in our particular case: 1 for edge between normal neighboring nodes.
 * 0 for edge stepping into existing route from a proper direction (updated behavior, if not already connected, and
 * stepping from an existing route, there is still a penalty of 1).
 * infinity for stepping into existing route from an improper direction/stepping into building (normally)
 * for the final step version, stepping into building gives no penalty
 * throw Illegal argument if from and to are not neighbors
 */
public interface EdgeCostProvider {
    /**
     * See above
     * @param from start coordinate of the step
     * @param to end coordinate of the step. Required to be next to from
     * @throws IllegalArgumentException when from and to are not neighbors
     * @return the cost of the step
     */
    int getCost(Coordinate from, Coordinate to);
    /**
     * Behavior similar to get cost but used for the final step into the goal
     * In our particular case doesn't penalize stepping into a building to allow A* to terminate
     */
    int getCostFinalStep(Coordinate from, Coordinate to);
}
