package ece651.FactorySimulator.Board;

import com.fasterxml.jackson.annotation.JsonIgnore;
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

    public void recordInBoard(@NonNull SimulationBoard board) {
        board.addPath(this);
    }
}
