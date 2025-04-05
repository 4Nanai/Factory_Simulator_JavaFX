package ece651.FactorySimulator.Board;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.Buildings.Building;

import java.util.HashMap;
import java.util.Map;

public class SimulationBoard {
    @JsonIgnore
    private final Map<Coordinate, Building> BuildingPlacements = new HashMap<>();
    @JsonProperty("width")
    private int width;
    @JsonProperty("height")
    private int height;

    public SimulationBoard() {}

    public SimulationBoard(int width, int height) {
        this.width = width;
        this.height = height;
    }

    public void addBuildingPlacement(Coordinate coordinate, Building building) {
        BuildingPlacements.put(coordinate, building);
    }

    public Map<Coordinate, Building> getBuildingPlacements() {
        return BuildingPlacements;
    }
}
