package ece651.FactorySimulator.Board;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.Buildings.Building;

import java.util.Map;

public class Board {
    @JsonProperty("building_placements")
    private Map<Coordinate, String> JsonBuildingPlacements;
    @JsonIgnore
    private Map<Coordinate, Building> BuildingPlacements;
    @JsonProperty("width")
    private int width;
    @JsonProperty("height")
    private int height;

    public Board(int width, int height) {
        this.width = width;
        this.height = height;
    }

}
