package ece651.FactorySimulator.Builders;

import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Buildings.Factory;
import ece651.FactorySimulator.Buildings.Mine;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Recipes.Recipe;
import ece651.FactorySimulator.Types.Type;

import java.util.List;

/**
 * This class is responsible for reconstructing the buildings.
 * The build method should be called after Recipe and Type are reconstructed.
 */
public class BuildingBuilder extends AbstractBuilder {

    /**
     * Reconstructs the buildings with the correct types.
     *
     * @param data the FactorySimulationData containing the list of buildings, types, and recipes
     */
    @Override
    public void build(FactorySimulationData data) {
        List<Building> allBuildings = data.getBuildings();
        List<Type> allTypes = data.getTypes();
        List<Recipe> allRecipes = data.getRecipes();
        // Reconstruct buildings with correct types
        reconstructBuildings(allBuildings, allTypes, allRecipes);
    }

    /**
     * Reconstructs the buildings by associating them with their corresponding types or recipes.
     *
     * @param allBuildings the list of all buildings
     * @param allTypes the list of all types
     * @param allRecipes the list of all recipes
     * @throws IllegalArgumentException if a type or recipe is not found for a building
     */
    private static void reconstructBuildings(List<Building> allBuildings,
                                             List<Type> allTypes,
                                             List<Recipe> allRecipes) {
        for (int i = allBuildings.size() - 1; i >= 0; i--) {
            Building building = allBuildings.remove(i);
            if (building.isFactory()) {
                Type type = allTypes.stream()
                                    .filter(t -> t.getName().equals(building.getTypeName()))
                                    .findFirst()
                                    .orElseThrow(() -> new IllegalArgumentException(
                                            "Type not found when construct Buildings: " + building.getTypeName()));
                allBuildings.add(new Factory(building, type));
            } else if (building.isMine()) {
                Recipe mine = allRecipes.stream()
                                        .filter(r -> r.getOutput().equals(building.getMineName()))
                                        .findFirst()
                                        .orElseThrow(() -> new IllegalArgumentException(
                                                "Mine not found when construct Buildings: " + building.getMineName()));
                allBuildings.add(new Mine(building, mine));
            } else {
                throw new IllegalArgumentException("Incorrect building type: " + building);
            }
        }
    }
}