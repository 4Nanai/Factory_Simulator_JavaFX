package ece651.FactorySimulator.Board;

import ece651.FactorySimulator.Routes.IConnectable;
import ece651.FactorySimulator.Routes.Route;
import org.checkerframework.checker.nullness.qual.NonNull;

import java.util.List;

public class Path {
    private Coordinate startPoint;
    private Coordinate endPoint;
    List<Coordinate> path;
    int pathLength;

    public Path() {
        this.path = new java.util.ArrayList<>();
        this.pathLength = 0;
    }

    public List<Coordinate> getPath() {
        return path;
    }

    public void pushBack(@NonNull Coordinate coordinate) {
        pathLength++;
        path.add(coordinate);
    }

    public int getPathLength() {
        return pathLength;
    }

    public Coordinate getStartPoint() {
        return startPoint;
    }

    public Coordinate getEndPoint() {
        return endPoint;
    }

    public void setStartPoint(Coordinate startPoint) {
        this.startPoint = startPoint;
    }

    public void setEndPoint(Coordinate endPoint) {
        this.endPoint = endPoint;
    }

    public void recordInBoard(@NonNull SimulationBoard simulationBoard) {
        simulationBoard.addPath(this);
    }

    /**
     * Build the path in the simulation board.
     *
     * @param simulationBoard the simulation board to build the path in
     */
    public void buildInBoard(@NonNull SimulationBoard simulationBoard) {
        if (path.isEmpty()) {
            return;
        }

        IConnectable previousRoute = null;

        // Check and connect startPoint
        if (startPoint != null) {
            IPlaceable placeableAt = simulationBoard.getPlaceableAt(startPoint);
            if (placeableAt instanceof IConnectable startConnectable) {
                previousRoute = startConnectable;
            }
            else if (placeableAt == null) {
                previousRoute = new Route(startPoint, simulationBoard);
            }
        }

        for (Coordinate coordinate : path) {
            IConnectable currentRoute = new Route(coordinate, simulationBoard);

            if (previousRoute != null) {
                currentRoute.connectPrevious(previousRoute);
                previousRoute.addToBoard(simulationBoard);
            }

            previousRoute = currentRoute;
        }

        // Check and connect endPoint
        if (endPoint != null) {
            IPlaceable placeableAt = simulationBoard.getPlaceableAt(endPoint);
            if (placeableAt instanceof IConnectable endConnectable) {
                endConnectable.connectPrevious(previousRoute);
            } else if (placeableAt == null) {
                IConnectable endRoute = new Route(endPoint, simulationBoard);
                endRoute.connectPrevious(previousRoute);
                endRoute.addToBoard(simulationBoard);
            }
        }

        previousRoute.addToBoard(simulationBoard);
    }
}
