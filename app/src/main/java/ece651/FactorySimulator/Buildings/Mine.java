package ece651.FactorySimulator.Buildings;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Board.Visitors.IPlaceableVisitor;
import ece651.FactorySimulator.Builders.BuildingBuilder;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Requests.Request;
import ece651.FactorySimulator.Requests.RequestStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Mine extends Building{

    @JsonProperty("mine")
    @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
    // The name of the mine
    protected List<String> mineName = new ArrayList<>();

    public Mine() {
        super();
    }

    public Mine(String BuildingName, List<String> mineName, Coordinate coordinate, FactorySimulationData data) {
        super();
        this.name = BuildingName;
        this.mineName = mineName;
        this.row = coordinate.getRow();
        this.column = coordinate.getColumn();
        this.data = data;
        this.eventQueue = data.getEventQueue();
        BuildingBuilder.setDefaultPolicies(data, this);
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

    @JsonIgnore
    @Override
    public List<String> getRecipesName() {
        return this.mineName;
    }

    /**
     * Check if the current building can provide the recipe.
     * @param recipeName the name of the recipe
     * @return true if the building can provide the recipe, false otherwise
     */
    @Override
    public boolean canProvideIngredient(String recipeName) {
        // Check if the current Type can provide the recipe
        return mineName.contains(recipeName);
    }

    /**
     * Mine step for FIFO (default) policy
     */
    @Override
    public void workWork(int GLOBAL_TIME) {
        if (isBusy) {
            // work on the current request
            processRequest(getRequest(workingRequest.get(0)), GLOBAL_TIME); // process the request
            return;
        }
        // Mine is not busy
        if (!waitingRequest.isEmpty()) { // if waiting list is not empty
            this.isBusy = true; // set Mine status to busy
            Request request = this.recipeSelectionPolicy.applyRecipeSelectionPolicy(this);
            checkReadyRequestExist(request);
            processRequest(request, GLOBAL_TIME); // process the request
        }
    }

    @Override
    public void handlePendingRequest() {
        // Handle incoming Requests
        int pendingSize = this.pendingRequest.size();
        for (int i = 0; i < pendingSize; i++) {
            // Remove the first element from pendingRequest and set its status
            Request request = getRequest(this.pendingRequest.remove(0));
            request.setStatus(RequestStatus.READY);
            // Add the request to the waitingRequest list
            waitingRequest.add(request.getUid());
        }
    }

    @Override
    protected void callUpstreamToWork(int GLOBAL_TIME) {
        // No upstream work for Mine
    }

    @Override
    protected void callUpstreamToDeliverResources(int GLOBAL_TIME) {
        // No upstream delivery for Mine
    }

    @Override
    protected void ingredientAssignment(Request request) {
        // No distribution for Mine
    }

    @Override
    public boolean hasSomethingToRequest() {
        return false;
    }

    @Override
    public void accept(IPlaceableVisitor visitor) {
        visitor.visit(this);
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        Mine mine = (Mine) o;
        return Objects.equals(mineName, mine.mineName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), mineName);
    }
}
