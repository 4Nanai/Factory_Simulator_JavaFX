package ece651.FactorySimulator.Buildings;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Builders.BuildingBuilder;
import ece651.FactorySimulator.Events.Core.IngredientAssignmentEvent;
import ece651.FactorySimulator.Events.Core.SourceSelectionResultEvent;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Requests.Request;
import ece651.FactorySimulator.Requests.RequestStatus;
import ece651.FactorySimulator.Requests.UserRequest;
import ece651.FactorySimulator.Resources.ResourcePipe;

import java.util.List;


public class Storage extends Building {
    @JsonProperty("stores")
    private String itemTypeStored;

    @JsonProperty("capacity")
    private int capacity;

    @JsonProperty("priority")
    private double priority;

    @JsonIgnore
    // Counter for requests made TO sources that haven't been fulfilled yet.
    // Must be decremented when an item arrives from a source.
    private int outstandingRequestsAmount;

    public Storage() {
        super();
    }

    /**
     * Constructor for creating a Storage building with all parameters.
     * @param name The name of the storage building
     * @param itemTypeStored The type of item this storage can hold
     * @param capacity The maximum capacity of the storage
     * @param priority The priority value for restocking frequency
     * @param coordinate The location of the storage
     * @param data The simulation data instance
     */
    public Storage(String name, String itemTypeStored, int capacity, double priority, Coordinate coordinate, FactorySimulationData data) {
        super();
        this.name = name;
        this.itemTypeStored = itemTypeStored;
        this.capacity = capacity;
        this.priority = priority;
        this.setCoordinate(coordinate);
        this.setData(data);
        this.eventQueue = data.getEventQueue();
        this.outstandingRequestsAmount = 0;
        BuildingBuilder.setDefaultPolicies(data, this);
    }

    @Override
    @JsonIgnore
    public List<String> getRecipesName() {
        return List.of(itemTypeStored);
    }

    public double getPriority() {
        return priority;
    }

    public int getCapacity() {
        return capacity;
    }

    public String getItemTypeStored() {
        return itemTypeStored;
    }

    public int getOutstandingRequestsAmount() { return outstandingRequestsAmount; }

    /**
     * Calculates remaining storage capacity (R value in spec).
     * R = total capacity - items in storage - outstanding requests + request queue length.
     * Used to determine request frequency.
     */
    @JsonIgnore
    public int getRemainingCapacity() {
        int itemsInStorage = resources.getOrDefault(itemTypeStored, 0);
        int requestQueueLength = waitingRequest.size();
        return capacity - itemsInStorage - outstandingRequestsAmount + requestQueueLength;
    }

    /**
     * Main work method for the Storage building during a simulation step.
     * Handles periodic restocking requests and processing outgoing items.
     */
    @Override
    public void workWork(int GLOBAL_TIME) {
        // Prevent working multiple times in the same cycle
        if (currentTime == GLOBAL_TIME) {
            return;
        }
        // Storage isn't busy processing like a factory
        isBusy = false;

        // Check if periodic restocking request should be made
        boolean timeForPeriodicalRequest = shouldMakeRequest(GLOBAL_TIME);

        // Check if it needs to restock due to existing requests and 0 item in stock
        boolean needDueToZeroStock = !waitingRequest.isEmpty()
                && resources.getOrDefault(itemTypeStored, 0) == 0;


        if (timeForPeriodicalRequest || needDueToZeroStock) {
            createRestockRequest();
        }

        // Storage then fulfills requests
        int numItemInStock = resources.getOrDefault(itemTypeStored, 0);

        while (!waitingRequest.isEmpty() && numItemInStock > 0) {
            int uid = waitingRequest.get(0);
            Request request = getRequest(uid);

            // add it to working queue
            waitingRequest.remove(0);
            request.setStatus(RequestStatus.WORKING);
            workingRequest.add(uid);

            // process it immediately
            numItemInStock--;
            resources.put(itemTypeStored, numItemInStock);
            request.setStatus(RequestStatus.COMPLETED);

            isBusy = true;
        }
        currentTime = GLOBAL_TIME;
        callUpstreamToWork(GLOBAL_TIME);
    }

    /**
     * Determines if a restocking request should be made based on the formula F = ⌈T²/(RP)⌉.
     * @param globalTime The current simulation time.
     * @return True if a request should be made, false otherwise.
     */
    private boolean shouldMakeRequest(int globalTime) {
        int remainingCapacity = getRemainingCapacity();
        // If R <= 0, never request to avoid potential overflow
        if (remainingCapacity <= 0) {
            return false;
        }
        double totalCapacity = capacity;
        int frequency = (int) Math.ceil((totalCapacity * totalCapacity) / (remainingCapacity * priority));

        return frequency > 0 && globalTime % frequency == 0;
    }

    /**
     * Creates and sends a request to a selected source for one unit of the stored item.
     * Uses the building's source selection policy.
     */
    private void createRestockRequest() {
        SourceSelectionResultEvent event = initSourceSelectionResultEvent();
        Building selectedSource;
        try {
            // Find source handles policy application and fills event details
            selectedSource = findSource(itemTypeStored, event);
        } catch (IllegalArgumentException e) {
            return;
        }

        if (selectedSource == null) {
            return;
        }

        // Post the event containing scores and the chosen source
        postSourceSelectionResultEvent(event, selectedSource);

        // Create the Request object
        int latency = getIngredientLatency(itemTypeStored);
        // Request is FROM selectedSource TO this Storage building
        Request newRequest = new Request(itemTypeStored, this.name, selectedSource.getName(), latency, data);

        data.addRequestToPendingList(newRequest);
        selectedSource.handlePendingRequest(); // call select source to handle the request manually
        // Increment the counter for requests made by this storage
        outstandingRequestsAmount++;

        // Post event indicating the assignment
        postEvent(new IngredientAssignmentEvent(itemTypeStored, selectedSource.getName(), this.name));

        // Ensure the selected source is considered an upstream dependency
        upstream.add(selectedSource.getName());
    }

    /**
     * Initializes the event object used for source selection logging.
     * @return A partially filled SourceSelectionResultEvent.
     */
    private SourceSelectionResultEvent initSourceSelectionResultEvent() {
        SourceSelectionResultEvent sourceSelectionResultEvent = new SourceSelectionResultEvent();
        sourceSelectionResultEvent.setBuildingName(this.name); // Storage is requesting
        sourceSelectionResultEvent.setRecipeName(itemTypeStored); // For the item it stores
        sourceSelectionResultEvent.setIngredientIndex(0);     // Only one type of "ingredient"
        sourceSelectionResultEvent.setIngredientName(itemTypeStored);
        return sourceSelectionResultEvent;
    }

    @Override
    public void deliverResource(int GLOBAL_TIME) {
        callUpstreamToDeliverResources(GLOBAL_TIME);

        if (!isDeliverable) {
            return;
        }
        isDeliverable = false;
        // Check if the workingRequest list is empty
        // If it is empty, return
        if (workingRequest.isEmpty()) {
            return;
        }

        for (int i = workingRequest.size() - 1; i >= 0; i--) {
            int uid = workingRequest.get(i);
            Request request = getRequest(uid);

            if (request.getStatus() == RequestStatus.COMPLETED) {
                // remove this request
                workingRequest.remove(i);
                data.removeRequest(uid);

                // check if it is  a UserRequest
                if (request instanceof UserRequest) {
                    postUserOrderCompleteEvent(uid, itemTypeStored, GLOBAL_TIME);
                    continue;
                }

                Building source = data.getExactBuilding(request.getSourceFactoryName());
                // source.addResource(itemTypeStored);
                // Use resource pipe to deliver the resource
                this.data.addResourcePipe(new ResourcePipe(request, this.getCoordinate(), source.getCoordinate(), data));
                postIngredientDeliveredEvent(itemTypeStored, GLOBAL_TIME, source);
            }
        }


    }

    @Override
    public void stopObserving() {
        // Storage need to observe all the time
    }

    /**
     * Adds a resource to the storage's resources map
     * And decrement outstanding requests by one if conditions met
     * @param resourceName the name of the resource to add
     */
    @Override
    public void addResource(String resourceName) {
        super.addResource(resourceName);
        if (resourceName.equals(itemTypeStored) && outstandingRequestsAmount > 0) {
            outstandingRequestsAmount--;
        }
    }

    @Override
    public void handlePendingRequest() {
        int pendingSize = pendingRequest.size();
        for (int i = 0; i < pendingSize; i++) {
            int uid = pendingRequest.remove(0);
            Request request = getRequest(uid);
            request.setStatus(RequestStatus.WAITING);
            waitingRequest.add(uid);
        }
    }

    @Override
    public int getWaitingQueueSize() {
        int numItemsInStock = resources.getOrDefault(itemTypeStored, 0);
        if (numItemsInStock == 0) {
            return waitingRequest.size();
        } else {
            return -numItemsInStock;
        }
    }

    @Override
    public int calculateTotalLatency() {
        int numItemsInStock = resources.getOrDefault(itemTypeStored, 0);
        if (numItemsInStock == 0) {
            return super.calculateTotalLatency();
        } else {
            int latency = getIngredientLatency(itemTypeStored);
            return -(latency * numItemsInStock);
        }
    }

    @Override
    public boolean canProvideIngredient(String recipeName) {
        // Storage can provide only the item type it stores
        return recipeName.equals(itemTypeStored);
    }

    @Override
    public void addSourceToFactory(String sourceName) {
        // Add the source to the sources list if not already present
        if (!sourcesName.contains(sourceName)) {
            sourcesName.add(sourceName);
            // Update upstream set to ensure proper event propagation
            upstream.add(sourceName);
        }
    }

    /**
     * Find all buildings that can provide ingredients for this building but not yet in the sourcesName list.
     *
     * @return a list of building names that can provide ingredients
     */
    @Override
    public List<String> findUndocumentedBuildingsProvidingRecipes() {
        // Filter out the buildings that are already in the sourcesName list
        return getSourceProvidingIngredient(this.itemTypeStored).stream().map(Building::getName).filter(buildingName -> !sourcesName.contains(buildingName) && !buildingName.equals(this.name)).toList();
    }

    /**
     * Check that every ingredient needed in the current building has
     * at least one source that can provide the ingredient.
     *
     * @return true if the building is ready to continue, false otherwise
     */
    @Override
    public boolean isReadyToContinue() {
        return !getSourceConnectedForIngredient(this.itemTypeStored).isEmpty();
    }

    /**
     * Get the list of buildings that can provide the recipe.
     *
     * @param ingredient the name of the recipe (ingredient)
     * @return a list of buildings that can provide the recipe
     */
    @Override
    public List<Building> getSourceProvidingIngredient(String ingredient) {
        return super.getSourceProvidingIngredient(ingredient).stream().filter(building -> !building.getName().equals(this.name)).toList();
    }
}
