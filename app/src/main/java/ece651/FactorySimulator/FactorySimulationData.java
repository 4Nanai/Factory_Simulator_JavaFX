package ece651.FactorySimulator;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.List;

public class FactorySimulationData {
    @JsonProperty("buildings")
    private final List<Building> buildings;
    @JsonProperty("types")
    private final List<Type> types;
    @JsonProperty("recipes")
    private final List<Recipe> recipes;

    public FactorySimulationData() {
        this.buildings = new ArrayList<>();
        this.types = new ArrayList<>();
        this.recipes = new ArrayList<>();
    }

    @Override
    public String toString() {
        return "FactorySimulationData{" +
                "\n buildings=" + buildings +
                "\n types=" + types +
                "\n recipes=" + recipes +
                "\n}";
    }
}
