package ece651.FactorySimulator.Board;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.Board.Path.Path;
import ece651.FactorySimulator.Board.Path.Routes.IPassable;
import ece651.FactorySimulator.Board.PathFinder;

import java.util.*;

public class SimulationBoard {
    @JsonIgnore
    private final Map<Coordinate, IPlaceable> placeableMap = new HashMap<>();
    @JsonProperty("width")
    private int width;
    @JsonProperty("height")
    private int height;
    @JsonProperty("paths")
    private List<Path> paths = new ArrayList<>();
    @JsonProperty("constructing_paths")
    private List<Path> constructingPaths = new ArrayList<>();

    public SimulationBoard() {}

    public SimulationBoard(int width, int height) {
        this.width = width;
        this.height = height;
    }

    /**
     * Add a placeable to the board.
     * @param coordinate the coordinate to add the placeable to
     * @param placeable the placeable to add
     */
    public void addPlaceable(Coordinate coordinate, IPlaceable placeable) {
        placeableMap.put(coordinate, placeable);
    }

    /**
     * Get the placeable map.
     * @return the placeable map
     */
    public Map<Coordinate, IPlaceable> getPlaceableMap() {
        return placeableMap;
    }
    /**
     * Get the placeable at the given coordinate.
     * @param coordinate the coordinate to get the placeable at
     * @return the placeable at the given coordinate if it exists, null otherwise
     */
    public IPlaceable getPlaceableAt(Coordinate coordinate) {
        return placeableMap.get(coordinate);
    }

    public IPassable getPassableAt(Coordinate coordinate) {
        if (placeableMap.get(coordinate) instanceof IPassable passable) {
            return passable;
        }
        return null;
    }

    public List<Path> getPaths() {
        return paths;
    }

    public void addPath(Path path) {
        paths.add(path);
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    /**
     * Remove a placeable from the board.
     * @param coordinate the coordinate to remove the placeable from
     */
    public void removePassable(Coordinate coordinate) {
        if (this.placeableMap.get(coordinate) instanceof IPassable) {
            this.placeableMap.remove(coordinate);
        }
    }

    /**
     * Remove a placeable from the board.
     * @param coordinate the coordinate to remove the placeable from
     */
    public void removePlaceable(Coordinate coordinate) {
        this.placeableMap.remove(coordinate);
    }

    /**
     * Add a path to the under construction list.
     * @param path the path to add
     */
    public void addConstructingPath(Path path) {
        this.constructingPaths.add(path);
    }

    /**
     * Update the connection of the paths in the board.
     */
    public void updateConnection() {
        for (Path path : paths) {
            path.build(this);
        }
    }
    
    /**
     * Finds the shortest path between two coordinates on the board using existing road routes.
     * 
     * @param start The starting coordinate
     * @param end The ending coordinate
     * @return The Path object representing the shortest route, or null if no path exists
     */
    public Path findPath(Coordinate start, Coordinate end) {
        // Use the PathFinder utility to find the shortest path
        return PathFinder.findShortestPath(this, start, end);
    }

    @Override
    public boolean equals(Object object) {
        if (object == null || getClass() != object.getClass()) return false;
        SimulationBoard board = (SimulationBoard) object;
        return width == board.width && height == board.height && Objects.equals(placeableMap, board.placeableMap) && Objects.equals(paths, board.paths);
    }

    @Override
    public int hashCode() {
        return Objects.hash(placeableMap, width, height, paths);
    }
}
