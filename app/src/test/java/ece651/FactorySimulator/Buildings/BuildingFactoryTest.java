package ece651.FactorySimulator.Buildings;

import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Events.EventQueue;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.TestUtility;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BuildingFactoryTest {
    private FactorySimulationData data;
    private BuildingFactory buildingFactory;
    private List<BuildingType> buildingType;

    @BeforeEach
    void setUp() throws IOException {
        // Initialize data with necessary values
        data = TestUtility.getBuiltData(BuildingTypeTest.doors1_build_factory, new EventQueue());
        buildingFactory = data.getBuildingFactory();
        buildingType = data.getBuildingTypes();
    }

    @Test
    void testBuildFactory() {
        BuildingType factoryType = buildingType.get(0);
        Building building = assertDoesNotThrow(() -> buildingFactory.createFactory("myFactory", factoryType, new Coordinate(1, 1), data));
        assertTrue(data.getBuildingMap().containsKey(building.getName()));
    }
}