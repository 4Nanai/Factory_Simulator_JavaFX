package ece651.FactorySimulator.Board.Algorithm;

import ece651.FactorySimulator.Board.Coordinate;

/** A node in the search
 * stores location and necessary info, can be used for reconstructing path
 */
public record AStarNode(
    Coordinate coordinate,
    // See Wikipedia on A*
    // g is the cost of path from the start grid to the current grid
    int g,
    // h is the heuristic for the cheapest path from n to goal
    // in our case, something based on Manhattan Distance would suffice
    int h,
    //parent Node in A*
    AStarNode parent) implements Comparable<AStarNode> {


    // To use the priority queue
    @Override
    public int compareTo(AStarNode other) {
        return Integer.compare(this.g+this.h, other.g+other.h);
    }
}
