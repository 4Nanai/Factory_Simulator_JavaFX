package ece651.FactorySimulator.Board.Algorithm;
import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Board.Path;

import java.util.*;
public class AStarPathfinder {
    private DimensionProvider dimProvider;
    private EdgeCostProvider edgeCostProvider;

    // 4 directions
    private static final List<Coordinate> DIRECTIONS = List.of(
            new Coordinate(0, 1),
            new Coordinate(1, 0),
            new Coordinate(0, -1),
            new Coordinate(-1, 0)
    );

    /**
     * Calculates Manhattan distance between two coordinates for heuristics(h) in A* algorithm
     * @param a a coordinate, non-null
     * @param b a coordinate, non-null
     * @return Manhattan distance between the coordinates
     */
    private static int manhattanHeuristic(Coordinate a, Coordinate b) {
        return Math.abs(a.getRow() - b.getRow()) + Math.abs(a.getColumn() - b.getColumn());
    }

    public AStarPathfinder(DimensionProvider dimProvider, EdgeCostProvider edgeCostProvider){
        this.dimProvider = dimProvider;
        this.edgeCostProvider = edgeCostProvider;
    }

    /**
     * Requires start and goal within bounds and not on edge for dimension provider
     * calculates an optimal path
     * @param start Starting coordinate
     * @param goal ending coordinate
     * @return an optimal path if found. null if path can't be found
     */
    public static Path astar(
            DimensionProvider dimProvider,
            Coordinate start,
            Coordinate goal,
            EdgeCostProvider edgeCostProvider) {
        return null;
    }
}
