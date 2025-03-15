package ece651.FactorySimulator.Buildings;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Recipes.Recipe;
import ece651.FactorySimulator.Requests.Request;
import ece651.FactorySimulator.Requests.RequestStatus;
import ece651.FactorySimulator.TimeStamp.ISteppable;
import ece651.FactorySimulator.Types.Type;

import java.util.*;

public class Building implements ISteppable {
    @JsonProperty("name")
    protected String name;
    @JsonProperty("type")
    protected String typeName;
    @JsonProperty("mine")
    @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
    protected List<String> mineName = new ArrayList<>();
    @JsonProperty("sources")
    protected List<String> sourcesName = new ArrayList<>();
    @JsonProperty("pending request")
    protected List<Integer> pendingRequest = new ArrayList<>();
    @JsonProperty("waiting request")
    protected List<Integer> waitingRequest = new ArrayList<>();
    @JsonProperty("working request")
    protected List<Integer> workingRequest = new ArrayList<>(1);
    @JsonProperty("resources")
    protected Map<String, Integer> resources = new HashMap<>();
    @JsonProperty("isBusy")
    protected boolean isBusy = false;
    @JsonIgnore
    protected FactorySimulationData data = null;
    // This is a placeholder for the step count
    public int stepCount = 0;

    // ********** Constructors ********* //
    /**
     * Default constructor.
     */
    public Building() {
    }

    /**
     * Copy constructor.
     *
     * @param building the Building object to copy
     */
    public Building(Building building, FactorySimulationData data) {
        this.name = building.name;
        this.typeName = building.typeName;
        this.mineName = building.mineName;
        this.sourcesName.addAll(building.sourcesName);
        this.pendingRequest = building.pendingRequest;
        this.waitingRequest = building.waitingRequest;
        this.workingRequest = building.workingRequest;
        this.resources = building.resources;
        this.isBusy = building.isBusy;
        this.data = data;
    }

    // ********** Getters and Setters ********* //

    /**
     * Gets the name of the building.
     *
     * @return the name of the building
     */
    public String getName() {
        return this.name;
    }

    /**
     * Gets the type name of the building.
     *
     * @return the type name of the building
     */
    @JsonGetter("type")
    public String getTypeName() {
        return this.typeName;
    }

    public Type getType() {
        if (data != null) {
            return data.getExactType(this.typeName);
        } else {
            throw new UnsupportedOperationException(
                    "Cannot call getType() on a Building that has not been rebuilt"
            );
        }
    }

    /**
     * Gets the mine name of the building.
     *
     * @return the mine name of the building
     */
    @JsonIgnore
    public List<String> getMineName() {
        return this.mineName;
    }

    public Recipe getMine(String name) {
        if (data != null) {
            return data.getExactRecipe(name);
        } else {
            throw new UnsupportedOperationException(
                    "Cannot call getMine() on a Building that has not been rebuilt"
            );
        }
    }

    public List<String> getSourcesName() {
        return this.sourcesName;
    }

    @JsonIgnore
    public void addPendingRequest(int uid) {
        this.pendingRequest.add(uid);
    }

    @JsonIgnore
    public Request getRequest(int uid) {
        if (data != null) {
            return data.getExactRequest(uid);
        } else {
            throw new UnsupportedOperationException(
                    "Cannot call getRequest() on a Building that has not been rebuilt"
            );
        }
    }

    /**
     * Adds a resource to the building's resources map.
     *
     * @param resourceName the name of the resource to add
     */
    public void addResource(String resourceName) {
        resources.put(resourceName, resources.getOrDefault(resourceName, 0) + 1);
    }

    /**
     * Checks if the building is a mine.
     *
     * @return true if the building is a mine, false otherwise
     */
    @JsonIgnore
    public boolean isMine() {
        return !this.mineName.isEmpty();
    }

    /**
     * Checks if the building is a factory.
     *
     * @return true if the building is a factory, false otherwise
     */
    @JsonIgnore
    public boolean isFactory() {
        return this.typeName != null;
    }

    // ********** Core logic ********* //

    /**
     * Not implemented for a basic Building class.
     *
     * @param currentTime the current time (deprecated)
     */
    @Override
    public void step(int currentTime) {
        stepCount++;
        throw new UnsupportedOperationException(
                "Not support to step a basic Building.\nYou may want to step Factory/Mine"
        );
    }

    /**
     * Processes the request for the building.
     * This method processed the first request in the workingRequest list.
     * It checks the latency of the request and if it is 0,
     * it removes the request from the workingRequest list and
     * delivers the resource to the source factory.
     */
    protected void processRequest() {
        Request request = getRequest(workingRequest.get(0));
        // Just used for debug: confirm Mines contains Recipe
        String recipeName = request.getRecipeName();

        // Checking latency: if 0, remove request and deliver to source factory
        if (request.processRequest() == 0) {
            // remove Request from both Building and Simulation Data
            workingRequest.remove((Integer) (request.getUid()));
            data.removeRequest(request.getUid());

            // deliver resource to source factory
            Building sourceFactory = data.getExactBuilding(request.getSourceFactoryName());
            sourceFactory.addResource(recipeName);

            // set Mine status to vacant
            this.isBusy = false;
        }
    }

    /**
     * Handles pending requests by setting their status and adding them to the waiting request list.
     *
     * @param status the status to set for the pending requests
     */
    protected void HandlePendingRequests(RequestStatus status) {
        // Handle incoming Requests
        int pendingSize = this.pendingRequest.size();
        for (int i = 0; i < pendingSize; i++) {
            // Remove the first element from pendingRequest and set its status
            Request request = getRequest(this.pendingRequest.remove(0));
            request.setStatus(status);
            // Add the request to the waitingRequest list
            waitingRequest.add(request.getUid());
        }
    }

    /**
     * Returns a string representation of the building.
     *
     * @return a string representation of the building
     */
    @Override
    public String toString() {
        return "Building \"" + name + "\" : " + (isBusy ? "Busy" : "Vacant");
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Building building = (Building) o;
        return isBusy == building.isBusy && stepCount == building.stepCount && Objects.equals(name, building.name) && Objects.equals(typeName, building.typeName) && Objects.equals(mineName, building.mineName) && Objects.equals(sourcesName, building.sourcesName) && Objects.equals(pendingRequest, building.pendingRequest) && Objects.equals(waitingRequest, building.waitingRequest) && Objects.equals(workingRequest, building.workingRequest) && Objects.equals(resources, building.resources);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, typeName, mineName, sourcesName, pendingRequest, waitingRequest, workingRequest, resources, isBusy, data, stepCount);
    }
}