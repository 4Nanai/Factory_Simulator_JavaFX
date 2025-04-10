package ece651.FactorySimulator.Board.Algorithm;
import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Board.Path;
import ece651.FactorySimulator.Board.SimulationBoard;

import java.util.*;
public class AStarPathfinder {
    final private DimensionProvider dimProvider;
    final private EdgeCostProvider edgeCostProvider;

    // 4 directions
    public static final List<Coordinate> DIRECTIONS = Collections.unmodifiableList(List.of(
            new Coordinate(0, 1),
            new Coordinate(1, 0),
            new Coordinate(0, -1),
            new Coordinate(-1, 0))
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

    public AStarPathfinder(SimulationBoard board){
        this(new SimulationBoardAdapter(board),new SimulationBoardAdapter(board));
    }

    //TODO: complete this helper
    /**
     * Private method for making a path out of an AStarNode
     * @param node has coordinate of goal in astar(). Coordinate will be set as endPoint, not null
     * @return A path constructed based on parents of node
     */
    private static Path reconstructPath(AStarNode node) {
        Path res = new Path();
        res.setEndPoint(node.coordinate());
        AStarNode curr = node;
        while (curr.parent() != null) {
            // don't do stuff first iteration, endPoint shouldn't be in a Path.path
            if (curr == node){
                curr = curr.parent();
                continue;
            }
            res.pushBack(curr.coordinate());
            curr = curr.parent();
        }
        // curr.parent == null, curr is the start point
        res.setStartPoint(curr.coordinate());
        // reverse
        res.reversePath();
        return res;
    }

    /**
     * Requires start and goal within bounds and preferably not on edge for dimension provider
     * calculates an optimal path
     * @param start Starting coordinate
     * @param goal ending coordinate
     * @return an optimal path if found. null if path can't be found
     */
    public Path astar(Coordinate start, Coordinate goal) {

        // base on https://brilliant.org/wiki/a-star-search/#:~:text=A*%20(pronounced%20as%20%22A,to%20B%20can%20be%20difficult.
        PriorityQueue<AStarNode> openList = new PriorityQueue<>();
        Set<Coordinate> closedSet = new HashSet<>();

        AStarNode startNode = new AStarNode(start, 0, manhattanHeuristic(start, goal), null);
        openList.add(startNode);

        while (!openList.isEmpty()) {
            AStarNode current = openList.poll();
            // since inf cost nodes are not added to the openList, current.coord().equals(goal) is a valid answer
            if (current.coordinate().equals(goal)) {
                return reconstructPath(current);
            }

            closedSet.add(current.coordinate());
            for (Coordinate direction: DIRECTIONS) {
                Coordinate neighbor = current.coordinate().add(direction);

                if (!dimProvider.isWithinBounds(neighbor) || closedSet.contains(neighbor)) {
                    continue;
                }
                // as we have written in edgeCostProvider, the final step need to be penalized differently
                // to allow entering buildings but not inappropriately connecting to routes
                int cost = neighbor.equals(goal)
                        ? edgeCostProvider.getCostFinalStep(current.coordinate(), neighbor)
                        : edgeCostProvider.getCost(current.coordinate(), neighbor);

                // There is no int version of Math.inf, pain
                // Prevent inserting hopeless routes into openList
                if (cost == Integer.MAX_VALUE) {
                    continue;
                }

                // update openlist
                int newG = current.g() + cost;
                int h = manhattanHeuristic(neighbor, goal);
                AStarNode neighborNode = new AStarNode(neighbor, newG, h, current);
                openList.add(neighborNode);
            }
        }

        // Path not found
        return null;
    }
}
