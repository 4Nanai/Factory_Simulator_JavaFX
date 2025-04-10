package ece651.FactorySimulator.Buildings;

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Board.Visitors.IPlaceableVisitor;
import ece651.FactorySimulator.Builders.BuildingBuilder;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Types.Type;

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
     * Check if the current building can provide the recipe.
     * @param recipeName the name of the recipe
     * @return true if the building can provide the recipe, false otherwise
     */
    @Override
    public boolean canProvideIngredient(String recipeName) {
        Type currentType = this.getType();
        // Check if the current Type can provide the recipe
        return currentType.getRecipesName().contains(recipeName);
    }

    /**
     * Find all buildings that can provide recipes for the current building.
     * @return a list of building names that can provide recipes
     */
    // TODO: Storage类中可能能够重用此方法
    public List<String> findBuildingsProvidingRecipes() {
        Type currentType = this.getType();
        List<String> result;

        // find buildings providing required ingredients
        result = currentType.getRecipesName().stream()
            .flatMap(recipeName -> getRecipe(recipeName).getIngredients().stream())
            .flatMap(ingredient -> data.getBuildings().stream()
                .filter(building -> building.canProvideIngredient(ingredient) && !sourcesName.contains(building.name))
                .map(Building::getName)
            )
            .toList();

        return result;
    }

    /**
     * Add a source building to the factory.
     * @param sourceName the name of the source building
     */
    @Override
    public void addSourceToFactory(String sourceName) {
        if (findBuildingsProvidingRecipes().contains(sourceName)) {
            this.sourcesName.add(sourceName);
            return;
        }
        throw new IllegalArgumentException("Source building " + sourceName + " does not exist");
    }

    /**
     * Check if the building still need to connect to at least one source
     * that can provide the recipe.
     *
     * @param ingredient the name of the recipe (ingredient)
     * @return empty list if there is at least one source that can provide the recipe,
     * otherwise return the list of sources that can provide the recipe
     */
    @Override
    public List<Building> checkSourceAvailableForIngredient(String ingredient) {
        List<Building> result;

        // find buildings providing required ingredients
        result = data.getBuildings().stream()
            .filter(building -> building.canProvideIngredient(ingredient))
            .toList();

        if (result.stream().anyMatch(building -> sourcesName.contains(building.getName()))) {
            result = List.of(); // return empty list
        }

        return result;
    }

    /**
     * Check that every ingredient needed in the current building has
     * at least one source that can provide the ingredient.
     *
     * @return true if the building is ready to continue, false otherwise
     */
    @Override
    public boolean isReadyToContinue() {
        List<Building> result;

        result = this.getType().getRecipesName().stream()
                .flatMap(recipeName -> getRecipe(recipeName).getIngredients().stream())
                .flatMap(ingredient -> checkSourceAvailableForIngredient(ingredient).stream())
                .toList();
        return result.isEmpty();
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
