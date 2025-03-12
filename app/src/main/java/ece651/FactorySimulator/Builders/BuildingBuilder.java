package ece651.FactorySimulator.Builders;

import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Buildings.Factory;
import ece651.FactorySimulator.Buildings.Mine;
import ece651.FactorySimulator.FactorySimulationData;

import java.util.List;

/**
 * This class is responsible for reconstructing the buildings.
 * The build method should be called after Recipe and Type are reconstructed.
 */
public class BuildingBuilder extends AbstractBuilder {

    public BuildingBuilder(FactorySimulationData data) {
        super(data);
    }

    /**
     * Reconstructs the buildings with the correct types.
     */
    @Override
    public void build() {
        List<Building> allBuildings = data.getBuildings();
        // Reconstruct buildings with FactorySimulationData
        reconstructBuildings(allBuildings, data);
    }

    /**
     * Reconstructs the buildings by associating them with their corresponding types or recipes.
     *
     * @param allBuildings the list of all buildings
     * @param data the FactorySimulationData contains all data
     * @throws IllegalArgumentException if a type or recipe is not found for a building
     */
    private static void reconstructBuildings(List<Building> allBuildings,
                                             FactorySimulationData data) {
        for (int i = allBuildings.size() - 1; i >= 0; i--) {
            Building building = allBuildings.remove(i);
            if (building.isFactory()) {
                allBuildings.add(new Factory(building, data));
            } else if (building.isMine()) {
                allBuildings.add(new Mine(building, data));
            } else {
                throw new IllegalArgumentException("Incorrect building type: " + building);
            }
        }
    }
}