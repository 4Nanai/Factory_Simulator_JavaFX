package ece651.FactorySimulator;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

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

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        FactorySimulationData that = (FactorySimulationData) o;
        return Objects.equals(buildings, that.buildings) &&
                Objects.equals(types, that.types) &&
                Objects.equals(recipes, that.recipes);
    }

    @Override
    public int hashCode() {
        return Objects.hash(buildings, types, recipes);
    }
}
