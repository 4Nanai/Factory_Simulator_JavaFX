package ece651.FactorySimulator.Board.Path;

import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Board.IPlaceable;
import ece651.FactorySimulator.Board.Routes.IPassable;
import ece651.FactorySimulator.Board.Routes.Route;
import ece651.FactorySimulator.Board.SimulationBoard;
import org.checkerframework.checker.nullness.qual.NonNull;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class Path {
    @JsonProperty("start_point")
    private Coordinate startPoint;
    @JsonProperty("end_point")
    private Coordinate endPoint;
    @JsonProperty("path")
    List<Coordinate> path;
    @JsonProperty("path_length")
    int pathLength;

    public Path() {
        this.path = new java.util.ArrayList<>();
        this.pathLength = 0;
    }

    public List<Coordinate> getPath() {
        return path;
    }

    public void reversePath() {
        Collections.reverse(path);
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

    public void addToBoard(@NonNull SimulationBoard simulationBoard) {
        simulationBoard.addPath(this);
        buildInBoard(simulationBoard);
    }

    /**
     * Build the path in the simulation board.
     *
     * @param simulationBoard the simulation board to build the path in
     */
    public void buildInBoard(@NonNull SimulationBoard simulationBoard) {
        IPassable previousRoute = null;

        // Check and connect startPoint
        if (startPoint != null) {
            IPlaceable placeableAt = simulationBoard.getPlaceableAt(startPoint);
            if (placeableAt instanceof IPassable startPassable) {
                previousRoute = startPassable;
            }
            else if (placeableAt == null) {
                previousRoute = new Route(startPoint, simulationBoard);
            }
        }

        for (Coordinate coordinate : path) {
            IPassable currentRoute =  simulationBoard.getPlaceableAt(coordinate) instanceof IPassable originalPassable ? originalPassable : new Route(coordinate, simulationBoard);

            if (previousRoute != null) {
                currentRoute.connectPrevious(previousRoute);
                previousRoute.addToBoard(simulationBoard);
            }

            previousRoute = currentRoute;
        }

        // Check and connect endPoint
        if (endPoint != null) {
            IPlaceable placeableAt = simulationBoard.getPlaceableAt(endPoint);
            if (placeableAt instanceof IPassable endPassable) {
                endPassable.connectPrevious(previousRoute);
            } else if (placeableAt == null) {
                IPassable endRoute = new Route(endPoint, simulationBoard);
                endRoute.connectPrevious(previousRoute);
                endRoute.addToBoard(simulationBoard);
            }
        }

        previousRoute.addToBoard(simulationBoard);
    }

    public static Path fromString(String pathString) {
        String[] coordinates = pathString.split(" -> ");
        Path path = new Path();
        if (coordinates.length == 1) {
            String[] parts = coordinates[0].replace("(", "").replace(")", "").split(",");
            int x = Integer.parseInt(parts[0].trim());
            int y = Integer.parseInt(parts[1].trim());
            Coordinate coordinate = new Coordinate(x, y);
            path.setStartPoint(coordinate);
            path.setEndPoint(coordinate);
        } else {
            for (int i = 0; i < coordinates.length; i++) {
                String[] parts = coordinates[i].replace("(", "").replace(")", "").split(",");
                int x = Integer.parseInt(parts[0].trim());
                int y = Integer.parseInt(parts[1].trim());
                Coordinate coordinate = new Coordinate(x, y);
                if (i == 0) {
                    path.setStartPoint(coordinate);
                } else if (i == coordinates.length - 1) {
                    path.setEndPoint(coordinate);
                } else {
                    path.pushBack(coordinate);
                }
            }
        }
        return path;
    }

    @Override
    public String toString() {
        return (startPoint != null ? startPoint + " -> " : "") +
       path.stream().map(Coordinate::toString).collect(Collectors.joining(" -> ")) +
       (endPoint != null ? " -> " + endPoint : "");
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Path path1 = (Path) o;
        return pathLength == path1.pathLength && Objects.equals(startPoint, path1.startPoint) && Objects.equals(endPoint, path1.endPoint) && Objects.equals(path, path1.path);
    }

    @Override
    public int hashCode() {
        return Objects.hash(toString());
    }
}
