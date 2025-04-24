package ece651.FactorySimulator.Buildings;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Events.Core.SourceSelectionHeaderEvent;
import ece651.FactorySimulator.Events.Core.SourceSelectionResultEvent;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Interfaces.IPhantom;
import ece651.FactorySimulator.Policies.SourceSelectionPolicy.QlenSourceSelectionPolicy;
import ece651.FactorySimulator.Requests.BuildingConstructionRequest;
import ece651.FactorySimulator.Requests.Request;
import ece651.FactorySimulator.Types.BuildingType;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class PhantomBuilding extends Building implements IPhantom {

    /**
     * BuildingType restored for the real building
     */
    @JsonProperty("buildingType")
    protected BuildingType buildingType;

    @JsonIgnore
    private List<TileUIRefreshListener> listeners = new ArrayList<>();

    public PhantomBuilding() {
        super();
    }

    public PhantomBuilding(String name, BuildingType buildingType, Coordinate coordinate, FactorySimulationData data) {
        super();
        this.name = name;
        this.buildingType = buildingType;
        this.row = coordinate.getRow();
        this.column = coordinate.getColumn();
        this.data = data;
        this.eventQueue = data.getEventQueue();
    }

    /**
     * Find all buildings that can provide ingredients for this building but not yet in the sourcesName list.
     *
     * @return a list of building names that can provide ingredients
     */
    @Override
    public List<String> findUndocumentedBuildingsProvidingRecipes() {
        List<String> result = getRecipesName().stream()
                .flatMap(recipeName -> getRecipe(recipeName).getIngredients().stream())
                .flatMap(ingredient -> getSourceProvidingIngredient(ingredient).stream().map(Building::getName))
                .distinct()
                .toList();
        // Filter out the buildings that are already in the sourcesName list
        return result.stream().filter(buildingName -> !sourcesName.contains(buildingName)).toList();
    }

    @Override
    @JsonIgnore
    public List<String> getRecipesName() {
        return buildingType.getRecipesName();
    }

    /**
     * Checks if the request is ready to be processed.
     * If it is, it removes the request from the waiting list and adds it to the working list.
     * It also sets the request status to WORKING and consumes the resources.
     *
     * @param request the request to check
     * @return true if the request is ready, false otherwise
     */
    @Override
    protected boolean checkReadyRequestExist(Request request) {
        return false;
    }

    /**
     * Handles pending requests by setting their status and adding them to the waiting request list.
     */
    @Override
    public void handlePendingRequest() {
        // Phantom building does not handle pending requests
    }

    //**************** START OF CORE LOGIC ****************//

    // *********** START OF RESOURCE ACQUISITION ***********//

    /**
     * Handle all costs of the building.
     * This method is called when the Phantom Building is being constructed.
     */
    @Override
    public void sendConstructionRequest() {
        postEvent(new SourceSelectionHeaderEvent(this.getName(), QlenSourceSelectionPolicy.NAME, "Building Costs", data.getSequenceStepper().getTimestamp()));
        int eventSequence = 0;
        for (Map.Entry<String, Integer> ingredientNumEntry : buildingType.getCost().entrySet()) {
            String ingredient = ingredientNumEntry.getKey();
            int latency = getRecipe(ingredient).getLatency();
            List<Building> sources = getCorrespondingSources(ingredient);
            int num = ingredientNumEntry.getValue();
            for (int i = 0; i < num; i++) {
                SourceSelectionResultEvent event = new SourceSelectionResultEvent(this.getName(), "Building Costs", eventSequence++, ingredient);
                Building target = new QlenSourceSelectionPolicy().applySourcePolicy(this, sources, event);
                upstream.add(target.getName());
                event.setSelectedFactoryName(target.name);

                Request request = new BuildingConstructionRequest(ingredient, this.name, target.name, latency, data);
                data.addRequestToPendingList(request);
                postIngredientAssignmentEvent(ingredient, target.name);
                target.handlePendingRequest();
            }
        }
    }

    /**
     * Gets the corresponding sources for the given ingredient.
     * It checks if the ingredient is a processed recipe or a raw recipe and returns the corresponding sources.
     *
     * @param ingredient the name of the ingredient
     * @return a list of source buildings for the ingredient
     */
    @Override
    public List<Building> getCorrespondingSources(String ingredient) {
        return data.getBuildingExcept(this)
                .stream()
                .filter(building -> building.canProvideIngredient(ingredient))
                .toList();
    }

    // *********** END OF RESOURCE ACQUISITION***********//


    // *********** START OF WORKING LOGIC ***********//

    /**
     * Harsh overwatch
     * @param GLOBAL_TIME Global Stepper time
     */
    @Override
    public void workWork(int GLOBAL_TIME) {
        if (currentTime == GLOBAL_TIME) {
            return;
        }
        callUpstreamToWork(GLOBAL_TIME);
        currentTime = GLOBAL_TIME;
    }

    // *********** END OF WORKING LOGIC ***********//

    // *********** START OF BUILDING LOGIC ***********//

    @Override
    public void stopObserving() {
        // 幻影建筑需要在构建成功后移除自己
        if (checkAndClearResourcesIfSufficient()) {
            // Remove the phantom building from the list of buildings
            data.removeBuildingFromData(this);
            // Remove the phantom building from the list of observer
            data.getSequenceStepper().detach(this);
            // Add the real building to the list of buildings
            Building realBuilding = data.getBuildingFactory().createRealBuilding(this);
            realBuilding.addToBoard(data.getSimulationBoard());
            notifyListeners();
        }
    }

    /**
     * Check if the resources are sufficient for the building.
     *
     * @return true if the resources are sufficient, false otherwise
     */
    public boolean checkAndClearResourcesIfSufficient() {
        for (Map.Entry<String, Integer> entry : buildingType.getCost().entrySet()) {
            String resource = entry.getKey();
            int requiredAmount = entry.getValue();
            int availableAmount = resources.getOrDefault(resource, 0);
            if (availableAmount < requiredAmount) {
                return false;
            }
        }
        // if sufficient, consume the resources
        resources.clear();
        return true;
    }

    // *********** END OF BUILDING LOGIC ***********//

    // **************** END OF CORE LOGIC ****************//

    @JsonIgnore
    public Map<String, Integer> getCost() {
        return buildingType.getCost();
    }

    @JsonIgnore
    public void addListener(TileUIRefreshListener listener) {
        listeners.add(listener);
    }

    @JsonIgnore
    public void notifyListeners() {
        for (TileUIRefreshListener listener : listeners) {
            listener.syncModelBoardToUIBoard(new Coordinate(row, column));
            listener.syncStepsReevaluateAvailability();
        }
    }
}
