package ece651.FactorySimulator;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Recipes.Recipe;
import ece651.FactorySimulator.Requests.Request;
import ece651.FactorySimulator.Requests.UidGenerator;
import ece651.FactorySimulator.TimeStamp.SequenceStepper;
import ece651.FactorySimulator.Types.Type;

import java.util.*;

public class FactorySimulationData {
    @JsonProperty("buildings")
    @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
    private final List<Building> buildings;
    @JsonProperty("types")
    @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
    private final List<Type> types;
    @JsonProperty("recipes")
    @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
    private final List<Recipe> recipes;
    @JsonProperty("requests")
    @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
    private final List<Request> requests;

    @JsonProperty("sequence_stepper")
    private final SequenceStepper sequenceStepper;

    @JsonProperty("uid_generator")
    private final UidGenerator uidGenerator;

    @JsonIgnore
    private final Map<String, Building> buildingMap;
    @JsonIgnore
    private final Map<String, Type> typeMap;
    @JsonIgnore
    private final Map<String, Recipe> recipeMap;
    @JsonIgnore
    private final Map<Integer, Request> requestMap;

    public FactorySimulationData() {
        this.buildings = new ArrayList<>();
        this.types = new ArrayList<>();
        this.recipes = new ArrayList<>();
        this.requests = new ArrayList<>();
        this.sequenceStepper = new SequenceStepper();
        this.uidGenerator = new UidGenerator();
        this.buildingMap = new HashMap<>();
        this.typeMap = new HashMap<>();
        this.recipeMap = new HashMap<>();
        this.requestMap = new HashMap<>();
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
    @JsonGetter("requests")
    public List<Request> getRequests() {
        return requests;
    }

    public SequenceStepper getSequenceStepper() {
        return sequenceStepper;
    }

    public Building getExactBuilding(String name) {
        if (buildingMap.containsKey(name)) return buildingMap.get(name);
        throw new IllegalArgumentException("Try to get a non-existent Building");
    }

    public Type getExactType(String name) {
        if (typeMap.containsKey(name)) return typeMap.get(name);
        throw new IllegalArgumentException("Try to get a non-existent Type");
    }

    public Recipe getExactRecipe(String output) {
        if (recipeMap.containsKey(output)) return recipeMap.get(output);
        throw new IllegalArgumentException("Try to get a non-existent Recipe");
    }

    public Request getExactRequest(int uid) {
        if (requestMap.containsKey(uid)) return requestMap.get(uid);
        throw new IllegalArgumentException("Try to get a non-existent Request");
    }

    @JsonIgnore
    public Map<String, Building> getBuildingMap() {
        return buildingMap;
    }

    @JsonIgnore
    public Map<String, Type> getTypeMap() {
        return typeMap;
    }

    @JsonIgnore
    public Map<String, Recipe> getRecipeMap() {
        return recipeMap;
    }

    @JsonIgnore
    public Map<Integer, Request> getRequestMap() {
        return requestMap;
    }

    @JsonIgnore
    public UidGenerator getUidGenerator() {
        return uidGenerator;
    }

    @JsonIgnore
    public void addRequestToPendingList(Request request) {
        Building targetFactory = this.getExactBuilding(request.getTargetFactoryName());
        this.requests.add(request);
        this.requestMap.put(request.getUid(), request);
        targetFactory.addPendingRequest(request.getUid());
    }

    @JsonIgnore
    public void removeRequest(int uid) {
        if (!requestMap.containsKey(uid)) throw new IllegalArgumentException("Try to delete a non-existent Request");
        Request request = this.requestMap.remove(uid); // remove request from map
        boolean status = this.requests.remove(request); // remove request from list
        if (!status) throw new RuntimeException("Logic error: request in Map but not in List");
    }

    @JsonIgnore
    public boolean hasAnyRequests() {
        return !requests.isEmpty();
    }

    @Override
    public String toString() {
        StringBuilder buildings = new StringBuilder();
        buildings.append("\n[");
        for (int i = 0; i < this.buildings.size(); i++) {
            buildings.append("  ").append(this.buildings.get(i));
            if (i < this.buildings.size() - 1) {
                buildings.append(",\n");
            }
        }
        buildings.append("\n]");

        StringBuilder types = new StringBuilder();
        types.append("\n[");
        for (int i = 0; i < this.types.size(); i++) {
            types.append("  ").append(this.types.get(i));
            if (i < this.types.size() - 1) {
                types.append(",\n");
            }
        }
        types.append("\n]");
        StringBuilder recipes = new StringBuilder();
        recipes.append("\n[");
        for (int i = 0; i < this.recipes.size(); i++) {
            recipes.append("  ").append(this.recipes.get(i));
            if (i < this.recipes.size() - 1) {
                recipes.append(",\n");
            }
        }
        recipes.append("\n]");
        StringBuilder requests = new StringBuilder();
        requests.append("\n[");
        for (int i = 0; i < this.requests.size(); i++) {
            requests.append("  ").append(this.requests.get(i));
            if (i < this.requests.size() - 1) {
                requests.append(",\n");
            }
        }
        requests.append("\n]");
        return "Buildings:" + buildings +
                "\nTypes:" + types +
                "\nRecipes:" + recipes +
                "\nRequests:" + requests;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        FactorySimulationData data = (FactorySimulationData) o;
        return Objects.equals(buildings, data.buildings) && Objects.equals(types, data.types) && Objects.equals(recipes, data.recipes) && Objects.equals(requests, data.requests) && Objects.equals(buildingMap, data.buildingMap) && Objects.equals(typeMap, data.typeMap) && Objects.equals(recipeMap, data.recipeMap) && Objects.equals(requestMap, data.requestMap);
    }

    @Override
    public int hashCode() {
        return Objects.hash(buildings, types, recipes, requests, buildingMap, typeMap, recipeMap, requestMap);
    }
}
