package ece651.FactorySimulator.Builders;

import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Buildings.Factory;
import ece651.FactorySimulator.Buildings.Mine;
import ece651.FactorySimulator.Events.IEventProducer;
import ece651.FactorySimulator.FactorySimulationData;

import java.util.List;
import java.util.Map;

/**
 * This class is responsible for reconstructing the buildings.
 * The build method should be called after Recipe are reconstructed.
 */
public class BuildingBuilder extends DataBuilder {
    private final IEventProducer eventProducer;
    public BuildingBuilder(FactorySimulationData data, IEventProducer eventProducer) {
        super(data);
        this.eventProducer = eventProducer;
    }

    /**
     * Reconstructs the buildings with the correct types.
     */
    @Override
    public void build() {
        List<Building> buildings = data.getBuildings();
        Map<String, Building> buildingMap = data.getBuildingMap();
        // Reconstruct buildings with FactorySimulationData
        reconstructBuildings(buildings, buildingMap, data, eventProducer);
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
                                             FactorySimulationData data,
                                             IEventProducer eventProducer) {
        int size = buildings.size();
        for (int i = 0; i < size; i++) {
            Building building = buildings.remove(0);

            // Check Recipe Selection Policies
            if (building.getRecipeSelectionPolicy() == null) {
                assert data.getDefaultRecipeSelectionPolicy() != null;
                building.setRecipeSelectionPolicy(data.getDefaultRecipeSelectionPolicy());
            }

            // Check Source Selection Policies
            if (building.getSourceSelectionPolicy() == null) {
                assert data.getDefaultSourceSelectionPolicy() != null;
                building.setSourceSelectionPolicy(data.getDefaultSourceSelectionPolicy());
            }

            if (building.isFactory()) {
                Factory factory = new Factory(building, data, eventProducer);
                buildings.add(factory);
                buildingMap.put(factory.getName(), factory);
            } else { // if (building.isMine()) {
                Mine mine = new Mine(building, data, eventProducer);
                buildings.add(mine);
                buildingMap.put(mine.getName(), mine);
            }
        }
    }
}