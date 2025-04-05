package ece651.FactorySimulator.Builders;

import ece651.FactorySimulator.Buildings.Building;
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
     * Set policies for the buildings.
     * Set the event queue for the buildings.
     * Put the buildings into the building map.
     * @param buildings list of buildings
     * @param buildingMap map of buildings
     * @param data FactorySimulationData
     * @param eventProducer event producer
     */
    private static void reconstructBuildings(List<Building> buildings,
                                             Map<String, Building> buildingMap,
                                             FactorySimulationData data,
                                             IEventProducer eventProducer) {
        for (Building building : buildings) {
            setDefaultPolicies(data, building);
            building.setEventQueue(eventProducer);
            building.setData(data);
            buildingMap.put(building.getName(), building);
        }
    }

    private static void setDefaultPolicies(FactorySimulationData data, Building building) {
        // Check Recipe Selection Policies
        if (building.getRecipeSelectionPolicy() == null) {
            building.setRecipeSelectionPolicy(data.getDefaultRecipeSelectionPolicy());
        }

        // Check Source Selection Policies
        if (building.getSourceSelectionPolicy() == null) {
            building.setSourceSelectionPolicy(data.getDefaultSourceSelectionPolicy());
        }
    }
}