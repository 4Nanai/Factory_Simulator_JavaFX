package ece651.FactorySimulator.Builders;

import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.FactorySimulationDataTest;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class BuildingBuilderTest {

    @Test
    void testBuild() throws IOException {
        FactorySimulationData data = FactorySimulationDataTest.loadJsonToData(FactorySimulationDataTest.doors1);
        Building originalBuilding = data.getBuildings().get(0);
        DataBuilder db = new DataBuilder(data);
        db.build();
        Building currentBuilding = data.getBuildings().get(0);
        assertEquals(originalBuilding.getName(), currentBuilding.getName());
    }
}