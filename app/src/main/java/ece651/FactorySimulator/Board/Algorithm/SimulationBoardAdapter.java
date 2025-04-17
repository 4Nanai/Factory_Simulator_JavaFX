package ece651.FactorySimulator.Board.Algorithm;

import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Board.IPlaceable;
import ece651.FactorySimulator.Board.PathFinder;
import ece651.FactorySimulator.Board.Routes.IPassable;
import ece651.FactorySimulator.Board.Routes.Route;
import ece651.FactorySimulator.Board.SimulationBoard;

import java.util.List;
import java.util.Map;

public class SimulationBoardAdapter implements DimensionProvider, EdgeCostProvider{

    final private SimulationBoard board;

    public  SimulationBoardAdapter(SimulationBoard board) {
        this.board = board;
    }

    //For the dimension provider methods, we are representing a rectangle from (0,0) to  (height-1, width-1)
    // relies on promises from SimulationBoard being respected (positive width height), everything within bounds

    @Override
    public boolean isWithinBounds(Coordinate coordinate) {
        return coordinate.getRow() >= 0 && coordinate.getColumn() >= 0
                && coordinate.getRow()<board.getHeight() && coordinate.getColumn()<board.getWidth();

    }

    @Override
    public Coordinate getTopLeft() {
        return new Coordinate(0,0);
    }

    @Override
    public Coordinate getBottomRight() {
        return new Coordinate(board.getHeight() - 1, board.getWidth() - 1);
    }

    private int pathHoppingCostHelper(Coordinate from, IPassable passable_target, Coordinate dir){
        // Not path hopping if from isn't route
        if (board.getPlaceableAt(from)==null||!board.getPlaceableAt(from).isPassable()){
            return 0;
        }
        // actual check for path hopping
        if (passable_target instanceof Route route) {
            switch (dir.toString()) {
                case "(0, 1)":
                    if (!route.getRouteDirection().isWEST_IN()) {
                        return 1;
                    }
                    break;
                case "(1, 0)":
                    if (!route.getRouteDirection().isNORTH_IN()) {
                        return 1;
                    }
                    break;
                case "(0, -1)":
                    if (!route.getRouteDirection().isEAST_IN()) {
                        return 1;
                    }
                    break;
                default: //(-1,0) I am making this default to prevent unreachable code
                    if (!route.getRouteDirection().isSOUTH_IN()) {
                        return 1;
                    }
                    break;
            }
        }
        return 0;
    }

    @Override
    public int getCost(Coordinate from, Coordinate to) {
        Coordinate dir = to.subtract(from);
        // from to not neighbor
        if (!AStarPathfinder.DIRECTIONS.contains(dir)) {
            throw new IllegalArgumentException("Not a valid direction");
        }
        // out of bound penalty inf(doesn't matter)
        if ((!isWithinBounds(to))||(!isWithinBounds(from))) {
            return Integer.MAX_VALUE;
        }
        IPlaceable target = board.getPlaceableAt(to);
        // empty grid penalty 1
        if (target == null) {
            return 1;
        }
        // not passable (building)
        if (!target.isPassable()){
            return Integer.MAX_VALUE;
        }
        // cast to passable
        IPassable passable_target = target.getPassable();
        if (passable_target.canBeConnected(from)){
            // Penalize path-hopping with 1 otherwise reward reuse of route
            return pathHoppingCostHelper(from, passable_target, dir);
        }
        else {
            return Integer.MAX_VALUE;
        }
    }

    @Override
    public int getCostFinalStep(Coordinate from, Coordinate to) {
        int candidate = getCost(from, to);
        // if "to" has a building return 0 (!= null to prevent null pointer error)
        if (board.getPlaceableAt(to) != null && !(board.getPlaceableAt(to).isPassable())) {
            return 0; // 0 instead of 1 to prevent following along route away from building
        }
        return candidate;
    }

}
