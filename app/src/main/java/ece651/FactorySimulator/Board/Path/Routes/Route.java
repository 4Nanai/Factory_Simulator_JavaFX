package ece651.FactorySimulator.Board.Path.Routes;

import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Board.SimulationBoard;
import ece651.FactorySimulator.Board.Visitors.IPlaceableVisitor;
import ece651.FactorySimulator.Buildings.Building;
import org.checkerframework.checker.nullness.qual.NonNull;

import java.util.Objects;

public class Route implements IPassable {
    private Coordinate coordinate;
    RouteFlow routeFlow;
    private int inDegree;
    private int outDegree;

    public Route() {}

    public Route(Coordinate coordinate, SimulationBoard board) {
        this.coordinate = coordinate;
        this.routeFlow = new RouteFlow();
        this.inDegree = 0;
        this.outDegree = 0;
        if (board != null) checkAndSetBuildingFlow(board);
    }

    /**
     * Check whether the provided coordinates can be merged into the current Route
     * @param sourceCoordinate the coordinates to check, should be adjacent to the current Route
     * @return true if the coordinates can be merged, false otherwise
     */
    @Override
    public boolean canBeConnected(Coordinate sourceCoordinate) {
        if (sourceCoordinate.equals(coordinate)) {
            return false;
        }
        Coordinate subtract = sourceCoordinate.subtract(coordinate);
        int RowDirection = subtract.getRow();
        int ColumnDirection = subtract.getColumn();

        boolean isNORTH_IN = RowDirection == -1 && ColumnDirection == 0;
        boolean isSOUTH_IN = RowDirection == 1 && ColumnDirection == 0;
        boolean isEAST_IN = RowDirection == 0 && ColumnDirection == 1;
        boolean isWEST_IN = RowDirection == 0 && ColumnDirection == -1;

        // Check if the source coordinate is adjacent to the current coordinate
        if (!isNORTH_IN && !isSOUTH_IN && !isEAST_IN && !isWEST_IN) {
            return false;
        }

        // Check if the source coordinate conflicts with the current route flow
        if (isWEST_IN && routeFlow.isWEST_OUT() && !routeFlow.isWEST_IN()) {
            return false;
        } else if (isEAST_IN && routeFlow.isEAST_OUT() && !routeFlow.isEAST_IN()) {
            return false;
        } else if (isNORTH_IN && routeFlow.isNORTH_OUT() && !routeFlow.isNORTH_IN()) {
            return false;
        } else if (isSOUTH_IN && routeFlow.isSOUTH_OUT() && !routeFlow.isSOUTH_IN()) {
            return false;
        }
        return true;
    }

    /**
     * Check if the route is adjacent to a building and set the route flow accordingly
     * @param board the simulation board to check for adjacent buildings
     */
    private void checkAndSetBuildingFlow(SimulationBoard board) {
        Coordinate[] adjacentCoordinates = {
            new Coordinate(coordinate.getRow() - 1, coordinate.getColumn()), // North
            new Coordinate(coordinate.getRow() + 1, coordinate.getColumn()), // South
            new Coordinate(coordinate.getRow(), coordinate.getColumn() - 1), // West
            new Coordinate(coordinate.getRow(), coordinate.getColumn() + 1)  // East
        };

        for (int i = 0; i < adjacentCoordinates.length; i++) {
            if (board.getPlaceableAt(adjacentCoordinates[i]) instanceof Building) {
                switch (i) {
                    case 0 -> {
                        routeFlow.setNORTH_IN(true);
                        routeFlow.setNORTH_OUT(true);
                        inDegree++;
                        outDegree++;
                    }
                    case 1 -> {
                        routeFlow.setSOUTH_IN(true);
                        routeFlow.setSOUTH_OUT(true);
                        inDegree++;
                        outDegree++;
                    }
                    case 2 -> {
                        routeFlow.setWEST_IN(true);
                        routeFlow.setWEST_OUT(true);
                        inDegree++;
                        outDegree++;
                    }
                    case 3 -> {
                        routeFlow.setEAST_IN(true);
                        routeFlow.setEAST_OUT(true);
                        inDegree++;
                        outDegree++;
                    }
                }
            }
        }
    }

    @Override
    public void addToBoard(SimulationBoard board) {
        board.addPlaceable(this.getCoordinate(), this);
    }

    @Override
    public void accept(IPlaceableVisitor visitor) {
        visitor.visit(this);
    }

    public Coordinate getCoordinate() {
        return coordinate;
    }

    public RouteFlow getRouteDirection() {
        return routeFlow;
    }

    public void setRouteDirection(RouteFlow routeFlow) {
        this.routeFlow = routeFlow;
    }

    public int getInDegree() {
        return inDegree;
    }

    public void addInDegree() {
        inDegree++;
    }

    public int getOutDegree() {
        return outDegree;
    }

    public void addOutDegree() {
        outDegree++;
    }

    /**
     * Connect the provided connectable to the current connectable.
     * @param previousRoute the connectable to connect
     */
    @Override
    public void connectPrevious(IPassable previousRoute) {
        if (previousRoute.getCoordinate().equals(coordinate)) {
            throw new IllegalArgumentException("Cannot connect one route on itself\n");
        }
        Coordinate diff = previousRoute.getCoordinate().subtract(coordinate);
        int rowDiff = diff.getRow();
        int colDiff = diff.getColumn();

        if (rowDiff == -1 && colDiff == 0) { // North
            // Check if the flow is conflicting
            if (routeFlow.isNORTH_OUT()) {
                throw new IllegalArgumentException("Cannot connect to route with conflicting direction\n");
            }
            if (!routeFlow.isNORTH_IN()) {
                routeFlow.setNORTH_IN(true);
                inDegree++;
            }
            if (!previousRoute.getRouteDirection().isSOUTH_OUT()) {
                previousRoute.getRouteDirection().setSOUTH_OUT(true);
                previousRoute.addOutDegree();
            }
        } else if (rowDiff == 1 && colDiff == 0) { // South
            // Check if the flow is conflicting
            if (routeFlow.isSOUTH_OUT()) {
                throw new IllegalArgumentException("Cannot connect to route with conflicting direction\n");
            }
            if (!routeFlow.isSOUTH_IN()) {
                routeFlow.setSOUTH_IN(true);
                inDegree++;
            }
            if (!previousRoute.getRouteDirection().isNORTH_OUT()) {
                previousRoute.getRouteDirection().setNORTH_OUT(true);
                previousRoute.addOutDegree();
            }
        } else if (rowDiff == 0 && colDiff == -1) { // West
            // Check if the flow is conflicting
            if (routeFlow.isWEST_OUT()) {
                throw new IllegalArgumentException("Cannot connect to route with conflicting direction\n");
            }
            if (!routeFlow.isWEST_IN()) {
                routeFlow.setWEST_IN(true);
                inDegree++;
            }
            if (!previousRoute.getRouteDirection().isEAST_OUT()) {
                previousRoute.getRouteDirection().setEAST_OUT(true);
                previousRoute.addOutDegree();
            }
        } else if (rowDiff == 0 && colDiff == 1) { // East
            // Check if the flow is conflicting
            if (routeFlow.isEAST_OUT()) {
                throw new IllegalArgumentException("Cannot connect to route with conflicting direction\n");
            }
            if (!routeFlow.isEAST_IN()) {
                routeFlow.setEAST_IN(true);
                inDegree++;
            }
            if (!previousRoute.getRouteDirection().isWEST_OUT()) {
                previousRoute.getRouteDirection().setWEST_OUT(true);
                previousRoute.addOutDegree();
            }
        } else {
            throw new IllegalArgumentException("Routes must be adjacent in one of the four cardinal directions");
        }

        if (inDegree == 3 && outDegree == 0) {
            setOutFlow();
        }
    }

    private void setOutFlow() {
        if (!routeFlow.isNORTH_IN()) {
            routeFlow.setNORTH_OUT(true);
            outDegree++;
        } else if (!routeFlow.isSOUTH_IN()) {
            routeFlow.setSOUTH_OUT(true);
            outDegree++;
        } else if (!routeFlow.isEAST_IN()) {
            routeFlow.setEAST_OUT(true);
            outDegree++;
        } else if (!routeFlow.isWEST_IN()) {
            routeFlow.setWEST_OUT(true);
            outDegree++;
        }
    }

    public void updateRouteFlow(@NonNull SimulationBoard board) {
        checkAndSetBuildingFlow(board);
    }

    @Override
    public IPassable copyOf() {
        Route copy = new Route();
        copy.coordinate = this.coordinate;
        copy.routeFlow = new RouteFlow();
        copy.routeFlow.setNORTH_IN(this.routeFlow.isNORTH_IN());
        copy.routeFlow.setNORTH_OUT(this.routeFlow.isNORTH_OUT());
        copy.routeFlow.setSOUTH_IN(this.routeFlow.isSOUTH_IN());
        copy.routeFlow.setSOUTH_OUT(this.routeFlow.isSOUTH_OUT());
        copy.routeFlow.setEAST_IN(this.routeFlow.isEAST_IN());
        copy.routeFlow.setEAST_OUT(this.routeFlow.isEAST_OUT());
        copy.routeFlow.setWEST_IN(this.routeFlow.isWEST_IN());
        copy.routeFlow.setWEST_OUT(this.routeFlow.isWEST_OUT());
        copy.inDegree = this.inDegree;
        copy.outDegree = this.outDegree;
        return copy;
    }

    @Override
    public IPassable getPassable() {
        return this;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Route route = (Route) o;
        return inDegree == route.inDegree && outDegree == route.outDegree && Objects.equals(coordinate, route.coordinate) && Objects.equals(routeFlow, route.routeFlow);
    }

    @Override
    public int hashCode() {
        return Objects.hash(coordinate, routeFlow, inDegree, outDegree);
    }
}
