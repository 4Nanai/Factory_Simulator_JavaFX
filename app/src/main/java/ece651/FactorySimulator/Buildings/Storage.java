package ece651.FactorySimulator.Buildings;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.Events.Core.IngredientAssignmentEvent;
import ece651.FactorySimulator.Events.Core.SourceSelectionResultEvent;
import ece651.FactorySimulator.Requests.Request;
import ece651.FactorySimulator.Requests.RequestStatus;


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
    public void workWork() {
        int globalTime = data.getSequenceStepper().getTimestamp();

        // Prevent working multiple times in the same cycle
        if (currentTime == globalTime) {
            return;
        }
        // Storage isn't busy processing like a factory
        isBusy = false;

        // Check if periodic restocking request should be made
        if (shouldMakeRequest(globalTime)) {
            createRestockRequest();
        }

        // Storage then fulfills requests
        int numItemInStock = resources.getOrDefault(itemTypeStored, 0);

        while (!waitingRequest.isEmpty() && numItemInStock > 0) {
            int uid = waitingRequest.get(0);
            Request request = getRequest(uid);

            // consume one item from stock
            numItemInStock--;
            resources.put(itemTypeStored, numItemInStock);

            // add it to working queue
            waitingRequest.remove(0);
            request.setStatus(RequestStatus.WORKING);
            workingRequest.add(uid);

            // process it immediately
            request.processRequest();
            isBusy = true;
        }
        currentTime = globalTime;
        callUpstreamToWork();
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
        postEvent(event);

        // Create the Request object
        int latency = getIngredientLatency(itemTypeStored);
        // Request is FROM selectedSource TO this Storage building
        Request newRequest = new Request(itemTypeStored, this.name, selectedSource.getName(), latency, data);

        data.getRequests().add(newRequest);
        data.getRequestMap().put(newRequest.getUid(), newRequest);

        // Add the request UID directly to the SOURCE's pending queue
        selectedSource.addPendingRequest(newRequest.getUid());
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
    public void deliverResource() {
        callUpstreamToDeliverResources();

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

    // TODO: Override handlePendingRequest() - Handle requests *to* this storage.
    // TODO: Override deliverResource() - Handle items arriving *from* sources (decrement outstandingRequestsAmount)
    //       and items being delivered *to* requesters.
    // TODO: Override getWaitingQueueSize() - Implement qlen policy behavior.
    // TODO: Override calculateTotalLatency() - Implement simplelat policy behavior.
}
