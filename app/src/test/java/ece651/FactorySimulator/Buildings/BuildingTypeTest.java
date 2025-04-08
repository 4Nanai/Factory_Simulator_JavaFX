package ece651.FactorySimulator.Buildings;

import ece651.FactorySimulator.Buildings.Info.BuildingInfo;
import ece651.FactorySimulator.Buildings.Info.FactoryInfo;
import ece651.FactorySimulator.Events.EventQueue;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.JsonUtility;
import ece651.FactorySimulator.TestUtility;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class BuildingTypeTest {
    private FactorySimulationData data;
    private static final String doors1_build_factory = "src/test/resources/BuildBuildingTestFile/doors1_build_factory.json";
    private static final String doors1_build_factory_save = "src/test/resources/BuildBuildingTestFile/doors1_build_factory_save.json";
    @BeforeEach
    void setUp() throws IOException {
        data = TestUtility.getBuiltData(doors1_build_factory, new EventQueue());
    }

    @Test
    void testSave() throws IOException {
        JsonUtility.serializeToFile(doors1_build_factory_save, data);
        FactorySimulationData saveData = TestUtility.getBuiltData(doors1_build_factory_save, new EventQueue());
        assertNotNull(saveData.getBuildingTypes());
        BuildingType buildingType = saveData.getBuildingTypes().get(0);
        assertNotNull(buildingType.getBuildingInfoList());
        assertTrue("factory".equalsIgnoreCase(buildingType.getType()));
        BuildingInfo buildingInfo = buildingType.getBuildingInfoList().get(0);
        assertEquals(FactoryInfo.class, buildingInfo.getClass());
    }
}