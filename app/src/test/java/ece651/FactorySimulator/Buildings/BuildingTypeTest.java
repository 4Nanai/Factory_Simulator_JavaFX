package ece651.FactorySimulator.Buildings;

import ece651.FactorySimulator.Types.Info.BuildingInfo;
import ece651.FactorySimulator.Types.Info.FactoryInfo;
import ece651.FactorySimulator.Events.EventQueue;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.JsonUtility;
import ece651.FactorySimulator.TestUtility;
import ece651.FactorySimulator.Types.BuildingType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

public class BuildingTypeTest {
    private FactorySimulationData factorySimulationData;
    private FactorySimulationData mineSimulationData;
    public static final String doors1_build_factory = "src/test/resources/BuildBuildingTestFile/doors1_build_factory.json";
    public static final String doors1_build_factory_save = "src/test/resources/BuildBuildingTestFile/doors1_build_factory_save.json";
    public static final String doors1_build_factory_success = "src/test/resources/BuildBuildingTestFile/doors1_build_factory_success.json";

    public static final String doors1_build_mine = "src/test/resources/BuildBuildingTestFile/doors1_build_mine.json";
    public static final String doors1_build_mine_save = "src/test/resources/BuildBuildingTestFile/doors1_build_mine_save.json";
    public static final String doors1_build_mine_success = "src/test/resources/BuildBuildingTestFile/doors1_build_mine_success.json";

    public static final String doors1_build_factory_and_mine = "src/test/resources/BuildBuildingTestFile/doors1_build_factory_and_mine.json";
    public static final String doors1_build_factory_and_mine_success = "src/test/resources/BuildBuildingTestFile/doors1_build_factory_and_mine_success.json";

    @BeforeEach
    void setUp() throws IOException {
        factorySimulationData = TestUtility.getBuiltData(doors1_build_factory, new EventQueue());
        mineSimulationData = TestUtility.getBuiltData(doors1_build_mine, new EventQueue());
    }

    @Test
    void testSaveFactoryBuilding() throws IOException {
        JsonUtility.serializeToFile(doors1_build_factory_save, factorySimulationData);
        FactorySimulationData saveData = TestUtility.getBuiltData(doors1_build_factory_save, new EventQueue());
        assertNotNull(saveData.getTypes());
        BuildingType buildingType = saveData.getTypeMap().get("Door Factory");
        assertNotNull(buildingType.getBuildingInfo());
        assertTrue("factory".equalsIgnoreCase(buildingType.getType()));
        BuildingInfo buildingInfo = buildingType.getBuildingInfo();
        assertEquals(FactoryInfo.class, buildingInfo.getClass());
    }

    @Test
    void testSaveMineBuilding() throws IOException {
        JsonUtility.serializeToFile(doors1_build_mine_save, mineSimulationData);
        FactorySimulationData saveData = TestUtility.getBuiltData(doors1_build_mine_save, new EventQueue());
        assertEquals(mineSimulationData, saveData);
    }

    @Test
    void testEqualsAndHashCode() {
        BuildingType buildingType1 = new BuildingType();
        buildingType1.setName("Building1");
        buildingType1.setType("Factory");
        buildingType1.setBuildingInfo(new FactoryInfo());

        BuildingType buildingType2 = new BuildingType();
        buildingType2.setName("Building1");
        buildingType2.setType("Factory");
        buildingType2.setBuildingInfo(new FactoryInfo());

        BuildingType buildingType3 = new BuildingType();
        buildingType3.setName("Building2");
        buildingType3.setType("Warehouse");
        buildingType3.setBuildingInfo(new FactoryInfo());

        // Test equals
        assertEquals(buildingType1, buildingType2); // Should be equal
        assertNotEquals(buildingType1, buildingType3); // Should not be equal
        assertNotEquals(buildingType1, null); // Should not be equal to null
        assertNotEquals(buildingType1, new Object()); // Should not be equal to a different class

        // Test hashCode
        assertEquals(buildingType1.hashCode(), buildingType2.hashCode()); // Hash codes should match for equal objects
        assertNotEquals(buildingType1.hashCode(), buildingType3.hashCode()); // Hash codes should not match for different objects
    }
}