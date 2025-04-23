package ece651.FactorySimulator.Buildings;

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Board.Visitors.IPlaceableVisitor;
import ece651.FactorySimulator.Builders.BuildingBuilder;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Types.BuildingType;

import java.util.List;
import java.util.Objects;

public class Factory extends Building{

    @JsonProperty("type")
    // The type of the building
    protected String typeName;

    public Factory() {
        super();
    }

    public Factory(String factoryName, String typeName, Coordinate coordinate, FactorySimulationData data) {
        super();
        this.name = factoryName;
        this.typeName = typeName;
        this.row = coordinate.getRow();
        this.column = coordinate.getColumn();
        this.data = data;
        this.eventQueue = data.getEventQueue();
        BuildingBuilder.setDefaultPolicies(data, this);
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

    public BuildingType getType() {
        if (data != null) {
            return data.getExactType(this.typeName);
        } else {
            throw new UnsupportedOperationException(
                    "Cannot call getType() on a Building that has not been rebuilt"
            );
        }
    }

    @Override
    @JsonIgnore
    public List<String> getRecipesName() {
        return this.getType().getRecipesName();
    }

    /**
     * Check if the current building can provide the recipe.
     * @param recipeName the name of the recipe
     * @return true if the building can provide the recipe, false otherwise
     */
    @Override
    public boolean canProvideIngredient(String recipeName) {
        BuildingType currentType = this.getType();
        // Check if the current Type can provide the recipe
        return currentType.getRecipesName().contains(recipeName);
    }

    /**
     * Find all buildings that can provide recipes for the current building.
     * @return a list of building names that can provide recipes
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

    /**
     * Add a source building to the factory.
     * @param sourceName the name of the source building
     */
    @Override
    public void addSourceToFactory(String sourceName) {
        // Check if this building exists
        if (data.getBuildingMap().containsKey(sourceName)) {
            Building building = data.getExactBuilding(sourceName);
            
            // Scenario 1: It's a building that provides recipes for this factory that hasn't been added
            if (findUndocumentedBuildingsProvidingRecipes().contains(sourceName)) {
                this.sourcesName.add(sourceName);
                return;
            }
            
            // Scenario 2: It's a Storage building - they can always be added as sources
            if (building instanceof Storage) {
                this.sourcesName.add(sourceName);
                return;
            }

            // Scenario 3: do nothing if source already added
            if (this.sourcesName.contains(sourceName)) {
                return;
            }

            throw new IllegalArgumentException("Source building " + sourceName + " cannot provide needed ingredients");
        }
        
        throw new IllegalArgumentException("Source building " + sourceName + " does not exist");
    }

    /**
     * Check that every ingredient needed in the current building has
     * at least one source that can provide the ingredient.
     *
     * @return true if the building is ready to continue, false otherwise
     */
    @Override
    public boolean isReadyToContinue() {
        return getRecipesName().stream()
                .flatMap(recipeName -> getRecipe(recipeName).getIngredients().stream())
                .noneMatch(ingredient -> getSourceConnectedForIngredient(ingredient).isEmpty());
    }

    @JsonIgnore
    public List<String> getIngredientsProvided() {
        return data.getExactType(this.typeName).getRecipesName();
    }

    /**
     * Accept a visitor to visit the placeable.
     * @param visitor the visitor to visit the placeable
     */
    @Override
    public void accept(IPlaceableVisitor visitor) {
        visitor.visit(this);
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        Factory factory = (Factory) o;
        return Objects.equals(typeName, factory.typeName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), typeName);
    }
}
