package ece651.FactorySimulator;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import ece651.FactorySimulator.Board.Algorithm.AStarPathfinder;
import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Board.Path.Path;
import ece651.FactorySimulator.Board.SimulationBoard;
import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Buildings.BuildingFactory;
import ece651.FactorySimulator.Buildings.PhantomBuilding;
import ece651.FactorySimulator.Types.BuildingType;
import ece651.FactorySimulator.Events.IEventProducer;
import ece651.FactorySimulator.Policies.RecipeSelectionPolicy.DefaultRecipeSelectionPolicyAdaptor;
import ece651.FactorySimulator.Policies.RecipeSelectionPolicy.IRecipeSelectionPolicy;
import ece651.FactorySimulator.Policies.SourceSelectionPolicy.DefaultSourceSelectionPolicyAdaptor;
import ece651.FactorySimulator.Recipes.Recipe;
import ece651.FactorySimulator.Requests.Request;
import ece651.FactorySimulator.Requests.UidGenerator;
import ece651.FactorySimulator.Requests.UserRequest;
import ece651.FactorySimulator.Policies.SourceSelectionPolicy.ISourceSelectionPolicy;
import ece651.FactorySimulator.Resources.ResourcePipe;
import ece651.FactorySimulator.TimeStamp.SequenceStepper;
import ece651.FactorySimulator.Types.Deserializer.CostDeserializer;
import ece651.FactorySimulator.Types.Serializer.CostSerializer;

import java.io.IOException;
import java.util.*;

/**
 * FactorySimulationData is a class that holds all the data for the factory simulation.
 * It contains lists of buildings, types, recipes, and requests, as well as maps for quick access to these objects.
 * It also contains a sequence stepper and a UID generator for managing the simulation.
 * It can be serialized and deserialized to and from JSON format which supports saving and loading simulation.
 */
public class FactorySimulationData {
    @JsonProperty("buildings")
    @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
    private final List<Building> buildings;
    @JsonProperty("types")
    private final List<BuildingType> types;
    @JsonProperty("recipes")
    @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
    private final List<Recipe> recipes;
    @JsonProperty("requests")
    @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
    private final List<Request> requests;
    @JsonProperty("user_resource")
    private final Map<String, Integer> userResource;
    @JsonProperty("road_cost")
    @JsonDeserialize(using = CostDeserializer.class)
    @JsonSerialize(using = CostSerializer.class)
    private Map<String, Integer> roadCost;

    @JsonIgnore
    private BuildingFactory buildingFactory;

    @JsonProperty("sequence_stepper")
    private SequenceStepper sequenceStepper;

    @JsonProperty("uid_generator")
    private UidGenerator uidGenerator;

    @JsonProperty("resource_pipeline")
    protected List<ResourcePipe> resourcePipes = new ArrayList<>();

    @JsonIgnore
    private IEventProducer eventQueue;

    @JsonProperty("default_recipe_selection_policy")
    private DefaultRecipeSelectionPolicyAdaptor defaultRecipeSelectionPolicy;

    @JsonIgnore
    private final Map<String, IRecipeSelectionPolicy> recipeSelectionPolicyMap;

    @JsonProperty("default_source_selection_policy")
    private DefaultSourceSelectionPolicyAdaptor defaultSourceSelectionPolicy;

    @JsonIgnore
    private final Map<String, ISourceSelectionPolicy> sourceSelectionPolicyMap;

    @JsonIgnore
    private final Map<String, Building> buildingMap;
    @JsonIgnore
    private final Map<String, BuildingType> typeMap;
    @JsonIgnore
    private final Map<String, Recipe> recipeMap;
    @JsonIgnore
    private final Map<Integer, Request> requestMap;

    @JsonProperty("board_width")
    private int boardWidth = 0;
    @JsonProperty("board_height")
    private int boardHeight = 0;
    @JsonProperty("simulation_board")
    private SimulationBoard simulationBoard = null;

    @JsonProperty
    private int verbosity = 0;

    public FactorySimulationData() {
        this.buildings = new ArrayList<>();
        this.types = new ArrayList<>();
        this.recipes = new ArrayList<>();
        this.requests = new ArrayList<>();
        this.userResource = new HashMap<>();
        this.roadCost = new HashMap<>();
        this.buildingFactory = new BuildingFactory();
        this.sequenceStepper = new SequenceStepper();
        this.uidGenerator = new UidGenerator();
        this.recipeSelectionPolicyMap = new HashMap<>();
        this.sourceSelectionPolicyMap = new HashMap<>();
        this.buildingMap = new HashMap<>();
        this.typeMap = new HashMap<>();
        this.recipeMap = new HashMap<>();
        this.requestMap = new HashMap<>();
    }

    /**
     * Clear all data for updating new simulation
     */
    public void clearData() {
        this.buildings.clear();
        this.types.clear();
        this.recipes.clear();
        this.requests.clear();
        this.buildingFactory = new BuildingFactory();
        this.sequenceStepper = new SequenceStepper();
        this.uidGenerator = new UidGenerator();
        this.recipeSelectionPolicyMap.clear();
        this.sourceSelectionPolicyMap.clear();
        this.buildingMap.clear();
        this.typeMap.clear();
        this.recipeMap.clear();
        this.requestMap.clear();
        this.boardHeight = 0;
        this.boardWidth = 0;
        this.simulationBoard = null;
    }

    // Getters
    // Get list of buildings
    public List<Building> getBuildings() {
        return buildings;
    }
    @JsonIgnore
    public List<Building> getBuildingExcept(Building self) {
        return buildings.stream().filter(building -> !building.equals(self)).toList();
    }

    @JsonIgnore
    public List<Building> getBuildingProducing(String resource) {
        return buildings.stream().filter(building -> building.canProvideIngredient(resource)).toList();
    }

    @JsonIgnore
    public boolean hasPhantomBuilding() {
        return buildings.stream().anyMatch(building -> building instanceof PhantomBuilding);
    }

    // Get list of types
    public List<BuildingType> getTypes() {
        return types;
    }

    // Get list of recipes
    public List<Recipe> getRecipes() {
        return recipes;
    }

    // Get list of requests
    public List<Request> getRequests() {
        return requests;
    }

    // Get user resource
    public Map<String, Integer> getUserResource() {
        return userResource;
    }

    // Add user resource
    public void addUserResource(String resource) {
        addUserResource(resource, 1);
    }
    public void addUserResource(String resource, int amount) {
        this.userResource.put(resource, this.userResource.getOrDefault(resource, 0) + amount);
    }

    // Get road cost
    public Map<String, Integer> getRoadCost() {
        return roadCost;
    }

    // Get sequence stepper
    public SequenceStepper getSequenceStepper() {
        return sequenceStepper;
    }

    // Get uid generator
    public UidGenerator getUidGenerator() {
        return uidGenerator;
    }

    // Get event queue
    public IEventProducer getEventQueue() {
        return eventQueue;
    }

    // Add resource pipe
    public void addResourcePipe(ResourcePipe resourcePipe) {
        this.resourcePipes.add(resourcePipe);
        this.sequenceStepper.attach(resourcePipe);
    }

    // Remove resource pipe
    public void removeResourcePipe(ResourcePipe resourcePipe) {
        this.resourcePipes.remove(resourcePipe);
    }

    // Get resource pipes
    public List<ResourcePipe> getResourcePipes() {
        return resourcePipes;
    }

    // Set event queue
    public void setEventQueue(IEventProducer eventQueue) {
        this.eventQueue = eventQueue;
    }

    // Get building by name
    public Building getExactBuilding(String name) {
        if (buildingMap.containsKey(name)) return buildingMap.get(name);
        throw new IllegalArgumentException("Try to get a non-existent Building");
    }
    // Get type by name
    public BuildingType getExactType(String name) {
        if (typeMap.containsKey(name)) return typeMap.get(name);
        throw new IllegalArgumentException("Try to get a non-existent Type");
    }
    // Get recipe by output
    public Recipe getExactRecipe(String output) {
        if (recipeMap.containsKey(output)) return recipeMap.get(output);
        throw new IllegalArgumentException("Try to get a non-existent Recipe");
    }
    // Get request by uid
    public Request getExactRequest(int uid) {
        if (requestMap.containsKey(uid)) return requestMap.get(uid);
        throw new IllegalArgumentException("Try to get a non-existent Request");
    }

    /**
     * Get default recipe selection policy
     * @return the default recipe selection policy
     */
    public DefaultRecipeSelectionPolicyAdaptor getDefaultRecipeSelectionPolicy() {
        return defaultRecipeSelectionPolicy;
    }

    /**
     * Get default source selection policy
     * @return the default source selection policy
     */
    public DefaultSourceSelectionPolicyAdaptor getDefaultSourceSelectionPolicy() {
        return defaultSourceSelectionPolicy;
    }

    // Get recipe selection policy by name
    public IRecipeSelectionPolicy getExactRecipeSelectionPolicy(String name) {
        if (recipeSelectionPolicyMap.containsKey(name)) return recipeSelectionPolicyMap.get(name);
        throw new IllegalArgumentException("Try to get a non-existent Recipe Selection Policy");
    }

    // Get source selection policy by name
    public ISourceSelectionPolicy getExactSourceSelectionPolicy(String name) {
        if (sourceSelectionPolicyMap.containsKey(name)) return sourceSelectionPolicyMap.get(name);
        throw new IllegalArgumentException("Try to get a non-existent Source Selection Policy");
    }

    // Get building Map
    @JsonIgnore
    public Map<String, Building> getBuildingMap() {
        return buildingMap;
    }
    // Get type Map
    @JsonIgnore
    public Map<String, BuildingType> getTypeMap() {
        return typeMap;
    }
    // Get recipe Map
    @JsonIgnore
    public Map<String, Recipe> getRecipeMap() {
        return recipeMap;
    }
    // Get request Map
    @JsonIgnore
    public Map<Integer, Request> getRequestMap() {
        return requestMap;
    }
    // Get recipe selection policy map
    @JsonIgnore
    public Map<String, IRecipeSelectionPolicy> getRecipeSelectionPolicyMap() {
        return recipeSelectionPolicyMap;
    }
    // Get source selection policy map
    @JsonIgnore
    public Map<String, ISourceSelectionPolicy> getSourceSelectionPolicyMap() {
        return sourceSelectionPolicyMap;
    }

    @JsonIgnore
    public void setDefaultRecipeSelectionPolicy(DefaultRecipeSelectionPolicyAdaptor defaultRecipeSelectionPolicy) {
        this.defaultRecipeSelectionPolicy = defaultRecipeSelectionPolicy;
    }

    @JsonIgnore
    public void setDefaultRecipeSelectionActualPolicy(IRecipeSelectionPolicy actualPolicy) {
        if(actualPolicy instanceof DefaultRecipeSelectionPolicyAdaptor)
            actualPolicy = ((DefaultRecipeSelectionPolicyAdaptor) actualPolicy).getActualPolicy();
        this.defaultRecipeSelectionPolicy.setActualPolicy(actualPolicy);
    }

    @JsonIgnore
    public void setDefaultSourceSelectionPolicy(DefaultSourceSelectionPolicyAdaptor defaultSourceSelectionPolicy) {
        this.defaultSourceSelectionPolicy = defaultSourceSelectionPolicy;
    }

    @JsonIgnore
    public void setDefaultSourceSelectionActualPolicy(ISourceSelectionPolicy actualPolicy) {
        if(actualPolicy instanceof DefaultSourceSelectionPolicyAdaptor)
            actualPolicy = ((DefaultSourceSelectionPolicyAdaptor) actualPolicy).getActualPolicy();
        this.defaultSourceSelectionPolicy.setActualPolicy(actualPolicy);
    }

    @JsonIgnore
    public int getVerbosity() {
        return verbosity;
    }

    @JsonIgnore
    public void setVerbosity(int verbosity) {
        this.verbosity = verbosity;
    }

    @JsonIgnore
    public void addRequestToPendingList(Request request) {
        Building targetFactory = this.getExactBuilding(request.getTargetFactoryName());
        this.requests.add(request);
        this.requestMap.put(request.getUid(), request);
        targetFactory.addPendingRequest(request.getUid());
    }

    @JsonIgnore
    public void addUserRequestToPendingList(UserRequest request) {
        addRequestToPendingList(request);
        Building targetFactory = this.getExactBuilding(request.getTargetFactoryName());
        sequenceStepper.attach(targetFactory);
        targetFactory.handlePendingRequest();
    }

    @JsonIgnore
    public void addPhantomBuildingToData(PhantomBuilding building) {
        addBuildingToData(building);
        sequenceStepper.attach(building);
    }

    // Remove request by uid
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

    /**
     * Get building factory used to build a new customized building
     * @return the building factory
     */
    public BuildingFactory getBuildingFactory() {
        return buildingFactory;
    }

    /**
     * Add a new building to the simulation data
     * @param building the building to add
     */
    @JsonIgnore
    public void addBuildingToData(Building building) {
        this.buildings.add(building);
        this.buildingMap.put(building.getName(), building);
    }

    /**
     * Remove a building from the simulation data
     * @param building the building to remove
     */
    @JsonIgnore
    public void removeBuildingFromData(Building building) {
        this.buildingMap.remove(building.getName(), building);
        this.buildings.remove(building);
    }

    /**
     * Get the board width
     * @return the board width
     */
    public int getBoardWidth() {
        return boardWidth;
    }

    /**
     * Set the board width
     * @param boardWidth the board width
     */
    public void setBoardWidth(int boardWidth) {
        this.boardWidth = boardWidth;
    }

    /**
     * Get the board height
     * @return the board height
     */
    public int getBoardHeight() {
        return boardHeight;
    }

    /**
     * Set the board height
     * @param boardHeight the board height
     */
    public void setBoardHeight(int boardHeight) {
        this.boardHeight = boardHeight;
    }

    /**
     * Get the simulation board
     * @return the simulation board
     */
    public SimulationBoard getSimulationBoard() {
        return simulationBoard;
    }

    /**
     * Set the simulation board
     * @param simulationBoard the simulation board
     */
    public void setSimulationBoard(SimulationBoard simulationBoard) {
        this.simulationBoard = simulationBoard;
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
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        FactorySimulationData data = (FactorySimulationData) o;

        if (!this.buildings.equals(data.buildings)) return false;
        if (!this.types.equals(data.types)) return false;
        if (!this.recipes.equals(data.recipes)) return false;
        if (!this.requests.equals(data.requests)) return false;
        if (!this.sequenceStepper.equals(data.sequenceStepper)) return false;
        if (!this.uidGenerator.equals(data.uidGenerator)) return false;
        if (!this.buildingMap.equals(data.buildingMap)) return false;
        if (!this.typeMap.equals(data.typeMap)) return false;
        if (!this.recipeMap.equals(data.recipeMap)) return false;
        return this.requestMap.equals(data.requestMap);
    }

    @Override
    public int hashCode() {
        return Objects.hash(buildings, types, recipes, requests, sequenceStepper, uidGenerator, buildingMap, typeMap, recipeMap, requestMap);
    }

    public void saveJsonToFile(String fileName) throws IOException {
        JsonUtility.serializeToFile(fileName, this);
    }

    public static FactorySimulationData loadJsonToData(String fileName) throws IOException {
        return JsonUtility.deserializeFile(fileName, FactorySimulationData.class);
    }

    @JsonIgnore
    public Map<Coordinate, Building> getBuildingPlacements() {
        Map<Coordinate, Building> buildingPlacements = new HashMap<>();
        for (Building building : buildings) {
            if (building.getCoordinate() != null) {
                buildingPlacements.put(building.getCoordinate(), building);
            }
        }
        return buildingPlacements;
    }

    public void routeAll() {
        AStarPathfinder pathfinder = new AStarPathfinder(this.simulationBoard);
        for (Building building : buildings) {
            List<String> unconnectedSource = building.findUnconnectedSource();
            if (!unconnectedSource.isEmpty()) {
                for (String source : unconnectedSource) {
                    Coordinate dest = building.getCoordinate();
                    Coordinate src = this.getExactBuilding(source).getCoordinate();
                    Path path = pathfinder.astar(src, dest);
                    path.addToBoard(this.simulationBoard);
                }
            }
        }
    }
}
