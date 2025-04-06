package ece651.FactorySimulator.Board;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.checkerframework.checker.nullness.qual.NonNull;

import java.util.List;

public class Path {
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
        path.add(coordinate);
    }

    public int getPathLength() {
        return pathLength;
    }

    public void recordInBoard(@NonNull SimulationBoard board) {
        board.addPath(this);
    }
}
