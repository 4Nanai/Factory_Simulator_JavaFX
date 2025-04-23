package ece651.FactorySimulator.Buildings;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Requests.Request;
import ece651.FactorySimulator.Types.BuildingType;

import java.util.List;

public class PhantomBuilding extends Building {

    /**
     * BuildingType restored for the real building
     */
    @JsonProperty("buildingType")
    private final BuildingType buildingType;

    public PhantomBuilding(String name, BuildingType buildingType, Coordinate coordinate, FactorySimulationData data) {
        super();
        this.name = name;
        this.buildingType = buildingType;
        this.row = coordinate.getRow();
        this.column = coordinate.getColumn();
        this.data = data;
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


}
