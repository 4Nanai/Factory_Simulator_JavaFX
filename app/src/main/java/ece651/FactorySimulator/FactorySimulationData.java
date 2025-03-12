package ece651.FactorySimulator;

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Recipes.Recipe;
import ece651.FactorySimulator.Requests.Request;
import ece651.FactorySimulator.Types.Type;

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

    @JsonProperty("requests")
    private final List<Request> requests;

    public FactorySimulationData() {
        this.buildings = new ArrayList<>();
        this.types = new ArrayList<>();
        this.recipes = new ArrayList<>();
        this.requests = new ArrayList<>();
    }

    // Getters
    public List<Building> getBuildings() {
        return buildings;
    }
    public List<Type> getTypes() {
        return types;
    }
    public List<Recipe> getRecipes() {
        return recipes;
    }

    public Building getExactBuilding(String name) {
        return buildings.stream()
                .filter(building -> building.getName().equals(name))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Try to get a non-existent Building"));
    }

    public Type getExactType(String name) {
        return types.stream()
                .filter(type -> type.getName().equals(name))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Try to get a non-existent Type"));
    }

    public Recipe getExactRecipe(String output) {
        return recipes.stream()
                .filter(recipe -> recipe.getOutput().equals(output))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Try to get a non-existent Recipe"));
    }

    @JsonGetter("requests")
    public List<Request> getRequests() {
        return requests;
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
