package ece651.FactorySimulator.Buildings;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Events.Core.SourceSelectionHeaderEvent;
import ece651.FactorySimulator.Events.Core.SourceSelectionResultEvent;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Policies.SourceSelectionPolicy.QlenSourceSelectionPolicy;
import ece651.FactorySimulator.Requests.BuildingConstructionRequest;
import ece651.FactorySimulator.Requests.Request;
import ece651.FactorySimulator.Types.BuildingType;

import java.util.List;
import java.util.Map;

public class PhantomBuilding extends Building {

    /**
     * BuildingType restored for the real building
     */
    @JsonProperty("buildingType")
    private final BuildingType buildingType;

    @JsonIgnore
    private final Map<String, Integer> costMap;

    public PhantomBuilding(String name, BuildingType buildingType, Coordinate coordinate, FactorySimulationData data) {
        super();
        this.name = name;
        this.buildingType = buildingType;
        this.row = coordinate.getRow();
        this.column = coordinate.getColumn();
        this.data = data;
        this.costMap = buildingType.getCost();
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

    //**************** START OF CORE LOGIC ****************//

    // *********** START OF RESOURCE ACQUISITION ***********//

    /**
     * Handle all costs of the building.
     * This method is called when the Phantom Building is being constructed.
     */
    @Override
    public void handlePendingRequest() {
        postEvent(new SourceSelectionHeaderEvent(this.getName(), QlenSourceSelectionPolicy.NAME, "Building Costs", data.getSequenceStepper().getTimestamp()));
        int eventSequence = 0;
        for (Map.Entry<String, Integer> ingredientNumEntry : costMap.entrySet()) {
            String ingredient = ingredientNumEntry.getKey();
            int latency = getRecipe(ingredient).getLatency();
            List<Building> sources = getCorrespondingSources(ingredient);
            int num = ingredientNumEntry.getValue();
            for (int i = 0; i < num; i++) {
                SourceSelectionResultEvent event = new SourceSelectionResultEvent(this.getName(), "Building Costs", eventSequence, ingredient);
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
    }

    // *********** END OF BUILDING LOGIC ***********//

    // **************** END OF CORE LOGIC ****************//


}
