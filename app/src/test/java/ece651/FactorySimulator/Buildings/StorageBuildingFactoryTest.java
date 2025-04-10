package ece651.FactorySimulator.Buildings;

import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Buildings.Info.StorageInfo;
import ece651.FactorySimulator.Events.EventQueue;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.JsonUtility;
import ece651.FactorySimulator.TestUtility;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class StorageBuildingFactoryTest {
    private FactorySimulationData storageSimulationData;
    private BuildingFactory storageBuildingFactory;
    private BuildingType storageType;

    public static final String doors1_build_storage = "src/test/resources/BuildBuildingTestFile/doors1_build_storage.json";
    public static final String doors1_build_storage_save = "src/test/resources/BuildBuildingTestFile/doors1_build_storage_save.json";
    public static final String doors1_build_storage_success = "src/test/resources/BuildBuildingTestFile/doors1_build_storage_success.json";

    @BeforeEach
    void setUp() throws IOException {
        // Initialize data with necessary values
        storageSimulationData = TestUtility.getBuiltData(doors1_build_storage, new EventQueue());
        storageBuildingFactory = storageSimulationData.getBuildingFactory();
        Map<String, BuildingType> storageBuildingType = storageSimulationData.getBuildingTypes();
        storageType = storageBuildingType.get("Metal Storage");
    }

    @Test
    void testBuildStorage() {
        Building building = assertDoesNotThrow(() -> storageBuildingFactory.createStorage("myStorage", storageType, new Coordinate(1, 1), storageSimulationData));
        assertTrue(storageSimulationData.getBuildingMap().containsKey(building.getName()));
        assertTrue(building instanceof Storage);
        
        // Test specific Storage properties
        Storage storage = (Storage) building;
        assertEquals("metal", storage.getItemTypeStored());
        assertEquals(50, storage.getCapacity());
        assertEquals(1.5, storage.getPriority());
    }

    @Test
    void testCreateStorageWithInvalidBuildingType() {
        BuildingType invalidType = new BuildingType("InvalidName", "InvalidType", null);
        Exception exception = assertThrows(IllegalArgumentException.class, 
            () -> storageBuildingFactory.createStorage("invalidStorage", invalidType, new Coordinate(1, 1), storageSimulationData));
        assertEquals("Build Storage invalidStorage failed: buildingType is not Storage or buildingInfo is not StorageInfo", 
            exception.getMessage());
    }

    @Test
    void testBuildStorageAndSave() throws IOException {
        assertDoesNotThrow(() -> storageBuildingFactory.createStorage("myStorage", storageType, new Coordinate(1, 1), storageSimulationData));
        JsonUtility.serializeToFile(doors1_build_storage_success, storageSimulationData);
        FactorySimulationData saveData = TestUtility.getBuiltData(doors1_build_storage_success, new EventQueue());
        assertEquals(storageSimulationData, saveData);
    }

    @Test
    void testStorageInvalidBuildingInfo() {
        assertThrows(IllegalArgumentException.class, 
            () -> storageBuildingFactory.createStorage("InvalidStorage", storageType, null, storageSimulationData));
    }

    @Test
    void testStorageEqualsAndHashCode() {
        StorageInfo storageInfo1 = new StorageInfo();
        StorageInfo storageInfo2 = new StorageInfo();
        
        // Test equals
        assertEquals(storageInfo1, storageInfo2);
        assertNotEquals(null, storageInfo1);
        assertNotEquals(new Object(), storageInfo1);
        
        // Test hashCode
        assertEquals(storageInfo1.hashCode(), storageInfo2.hashCode());
    }

    @Test
    void testStorageCanProvideIngredient() {
        Storage storage = (Storage) assertDoesNotThrow(() -> 
            storageBuildingFactory.createStorage("myStorage", storageType, new Coordinate(1, 1), storageSimulationData));
        
        // Storage can provide the itemTypeStored
        assertTrue(storage.canProvideIngredient("metal"));
        
        // Storage cannot provide other ingredients
        assertFalse(storage.canProvideIngredient("wood"));
    }

    @Test
    void testStoragePolicyInteraction() {
        Storage storage = (Storage) assertDoesNotThrow(() -> 
            storageBuildingFactory.createStorage("myStorage", storageType, new Coordinate(1, 1), storageSimulationData));
        
        // Add resources to storage
        storage.addResource("metal");
        storage.addResource("metal");
        storage.addResource("metal");
        
        // Test queue length calculation for qlen policy
        assertEquals(-3, storage.getWaitingQueueSize());
        
        // Test latency calculation for simplelat and recursivelat policies
        assertEquals(-3, storage.calculateTotalLatency());
        
        storage.getResources().put("metal", 0);
        assertEquals(0, storage.getWaitingQueueSize());
        assertEquals(0, storage.calculateTotalLatency());
    }
    
    @Test
    void testAddSourceToStorage() {
        Storage storage = (Storage) assertDoesNotThrow(() -> 
            storageBuildingFactory.createStorage("myStorage", storageType, new Coordinate(1, 1), storageSimulationData));
        
        assertDoesNotThrow(() -> storage.addSourceToFactory("M"));
        assertTrue(storage.getSourcesName().contains("M"));
    }
    
    @Test
    void testStorageRemainingCapacity() {
        Storage storage = (Storage) assertDoesNotThrow(() -> 
            storageBuildingFactory.createStorage("myStorage", storageType, new Coordinate(1, 1), storageSimulationData));
        
        // Initially should be equal to capacity
        assertEquals(50, storage.getRemainingCapacity());
        
        // Add items to storage
        storage.addResource("metal");
        storage.addResource("metal");
        assertEquals(48, storage.getRemainingCapacity());
        
        // Add outstanding requests
        for (int i = 0; i < 5; i++) {
            storage.addResource("metal");
        }
        assertEquals(43, storage.getRemainingCapacity());
    }
} 