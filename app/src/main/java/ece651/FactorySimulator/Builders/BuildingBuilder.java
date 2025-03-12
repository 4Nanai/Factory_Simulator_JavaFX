package ece651.FactorySimulator.Builders;

import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Buildings.Factory;
import ece651.FactorySimulator.Buildings.Mine;
import ece651.FactorySimulator.FactorySimulationData;

import java.util.List;
import java.util.Map;

/**
 * This class is responsible for reconstructing the buildings.
 * The build method should be called after Recipe are reconstructed.
 */
public class BuildingBuilder extends DataBuilder {

    public BuildingBuilder(FactorySimulationData data) {
        super(data);
    }

    /**
     * Reconstructs the buildings with the correct types.
     */
    @Override
    public void build() {
        List<Building> buildings = data.getBuildings();
        Map<String, Building> buildingMap = data.getBuildingMap();
        // Reconstruct buildings with FactorySimulationData
        reconstructBuildings(buildings, buildingMap, data);
    }

    /**
     * Reconstructs the buildings by associating them with their corresponding types or recipes.
     *
     * @param buildings the list of all buildings
     * @param data the FactorySimulationData contains all data
     * @throws IllegalArgumentException if a type or recipe is not found for a building
     */
    private static void reconstructBuildings(List<Building> buildings,
                                             Map<String, Building> buildingMap,
                                             FactorySimulationData data) {

        for (int i = buildings.size() - 1; i >= 0; i--) {
            Building building = buildings.remove(i);
            if (building.isFactory()) {
                Factory factory = new Factory(building, data);
                buildings.add(factory);
                buildingMap.put(factory.getName(), factory);
            } else { // if (building.isMine()) {
                Mine mine = new Mine(building, data);
                buildings.add(mine);
                buildingMap.put(mine.getName(), mine);
            }
        }
    }
}