package ece651.FactorySimulator.Board;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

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
