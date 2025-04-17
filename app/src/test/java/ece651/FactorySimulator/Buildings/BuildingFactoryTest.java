package ece651.FactorySimulator.Buildings;

import ece651.FactorySimulator.Board.Algorithm.AStarPathfinder;
import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Board.Path.Path;
import ece651.FactorySimulator.Events.EventQueue;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.JsonUtility;
import ece651.FactorySimulator.Requests.UserRequest;
import ece651.FactorySimulator.TestUtility;
import ece651.FactorySimulator.TimeStamp.SequenceStepper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class BuildingFactoryTest {
    private FactorySimulationData factorySimulationData;
    private BuildingFactory factoryBuildingFactory;
    private BuildingType factoryType;

    private FactorySimulationData mineSimulationData;
    private BuildingFactory mineBuildingFactory;
    private BuildingType mineType;

    private FactorySimulationData factoryMineSimulationData;
    private Map<String, BuildingType> factoryMineBuildingFactoryMap;
    
    // Added for Storage testing
    private FactorySimulationData storageSimulationData;
    private BuildingFactory storageBuildingFactory;
    private BuildingType storageType;
    
    public static final String doors1_build_storage = "src/test/resources/BuildBuildingTestFile/doors1_build_storage.json";
    public static final String doors1_build_storage_success = "src/test/resources/BuildBuildingTestFile/doors1_build_storage_success.json";

    @BeforeEach
    void setUp() throws IOException {
        // Initialize data with necessary values
        factorySimulationData = TestUtility.getBuiltData(BuildingTypeTest.doors1_build_factory, new EventQueue());
        factoryBuildingFactory = factorySimulationData.getBuildingFactory();
        Map<String, BuildingType> factoryBuildingType = factorySimulationData.getBuildingTypes();
        factoryType = factoryBuildingType.get("Door Factory");

        mineSimulationData = TestUtility.getBuiltData(BuildingTypeTest.doors1_build_mine, new EventQueue());
        mineBuildingFactory = mineSimulationData.getBuildingFactory();
        Map<String, BuildingType> mineBuildingType = mineSimulationData.getBuildingTypes();
        mineType = mineBuildingType.get("Wood Mine");

        factoryMineSimulationData = TestUtility.getBuiltData(BuildingTypeTest.doors1_build_factory_and_mine, new EventQueue());
        factoryMineBuildingFactoryMap = factoryMineSimulationData.getBuildingTypes();
        
        // Initialize Storage data
        storageSimulationData = TestUtility.getBuiltData(doors1_build_storage, new EventQueue());
        storageBuildingFactory = storageSimulationData.getBuildingFactory();
        Map<String, BuildingType> storageBuildingType = storageSimulationData.getBuildingTypes();
        storageType = storageBuildingType.get("Metal Storage");
    }

    @Test
    void testBuildFactory() {

        Building building = assertDoesNotThrow(() -> factoryBuildingFactory.createFactory("myFactory", factoryType, new Coordinate(1, 1), factorySimulationData));
        assertTrue(factorySimulationData.getBuildingMap().containsKey(building.getName()));
    }

    @Test
    void testCreateFactoryWithInvalidBuildingType() {
        BuildingType invalidType = new BuildingType("InvalidName", "InvalidType", null);
        Exception exception = assertThrows(IllegalArgumentException.class, () -> factoryBuildingFactory.createFactory("invalidFactory", invalidType, new Coordinate(1, 1), factorySimulationData));
        assertEquals("Build Factory invalidFactory failed: buildingType is not Factory or buildingInfo is not FactoryInfo", exception.getMessage());
    }

    @Test
    void testBuildFactoryAndSave() throws IOException {
        assertDoesNotThrow(() -> factoryBuildingFactory.createFactory("myFactory", factoryType, new Coordinate(1, 1), factorySimulationData));
        JsonUtility.serializeToFile(BuildingTypeTest.doors1_build_factory_success, factorySimulationData);
        FactorySimulationData saveData = TestUtility.getBuiltData(BuildingTypeTest.doors1_build_factory_success, new EventQueue());
        assertEquals(factorySimulationData, saveData);
    }

    @Test
    void testBuildFactoryAndAddSourceToFactory() {
        Factory factory = (Factory) assertDoesNotThrow(() -> factoryBuildingFactory.createFactory("myFactory", factoryType, new Coordinate(1, 1), factorySimulationData));
        assertThrows(IllegalArgumentException.class, () -> factory.addSourceToFactory("myFactory"));
        assertThrows(IllegalArgumentException.class, () -> factory.addSourceToFactory("D"));
        // test trying to add building that doesn't exist
        assertThrows(IllegalArgumentException.class, () -> factory.addSourceToFactory("MadeUpName"));

        UserRequest request = new UserRequest("door", "myFactory", 12, factorySimulationData);
        assertThrows(IllegalArgumentException.class, () -> factorySimulationData.addUserRequestToPendingList(request));
        assertDoesNotThrow(() -> factory.addSourceToFactory("Hi"));
        assertDoesNotThrow(() -> factory.addSourceToFactory("Ha"));
        assertDoesNotThrow(() -> factory.addSourceToFactory("W"));
        // test adding source already added
        assertDoesNotThrow(() -> factory.addSourceToFactory("W"));
        assertDoesNotThrow(() -> factorySimulationData.addUserRequestToPendingList(request));

        // Check if work successfully
        SequenceStepper sequenceStepper = factorySimulationData.getSequenceStepper();
        sequenceStepper.stepTo(6);
        assertFalse(factory.isBusy);
        sequenceStepper.stepTo(7);
        assertTrue(factory.isBusy);
        sequenceStepper.stepTo(17);
        assertTrue(factory.isBusy);
        sequenceStepper.stepTo(18);
        assertFalse(factory.isBusy);
    }

    @Test
    void testBuildMine() {
        Building building = assertDoesNotThrow(() -> mineBuildingFactory.createMine("myMine", mineType, new Coordinate(1, 1), mineSimulationData));
        assertTrue(mineSimulationData.getBuildingMap().containsKey(building.getName()));
    }

    @Test
    void testBuildMineWithInvalidBuildingType() {
        BuildingType invalidType = new BuildingType("InvalidName", "InvalidType", null);
        Exception exception = assertThrows(IllegalArgumentException.class, () -> mineBuildingFactory.createMine("invalidMine", invalidType, new Coordinate(1, 1), mineSimulationData));
        assertEquals("Build Mine invalidMine failed: buildingType is not Mine or buildingInfo is not MineInfo", exception.getMessage());
    }

    @Test
    void testBuildMineAndSave() throws IOException {
        assertDoesNotThrow(() -> mineBuildingFactory.createMine("myMine", mineType, new Coordinate(1, 1), mineSimulationData));
        JsonUtility.serializeToFile(BuildingTypeTest.doors1_build_mine_success, mineSimulationData);
        FactorySimulationData saveData = TestUtility.getBuiltData(BuildingTypeTest.doors1_build_mine_success, new EventQueue());
        assertEquals(mineSimulationData, saveData);
    }

    @Test
    void testInvalidBuildingInfo() {
        assertThrows(IllegalArgumentException.class, () -> factoryBuildingFactory.createFactory("InvalidFactory", factoryType, null, factorySimulationData));

        assertThrows(IllegalArgumentException.class, () -> mineBuildingFactory.createMine("InvalidMine", mineType, null, mineSimulationData));
    }

    @Test
    void testCheckSourceAvailableForIngredient() {
        Building factory = assertDoesNotThrow(() -> factoryBuildingFactory.createFactory("myFactory", factoryType, new Coordinate(1, 1), factorySimulationData));
        assertFalse(factory.checkSourceAvailableForIngredient("InvalidIngredient"));
        assertFalse(factory.checkSourceAvailableForIngredient("hinge"));
        assertFalse(factory.checkSourceAvailableForIngredient("handle"));
        assertDoesNotThrow(() -> factory.addSourceToFactory("Hi"));
        Coordinate hi = factorySimulationData.getExactBuilding("Hi").getCoordinate();
        AStarPathfinder pathfinder = new AStarPathfinder(factorySimulationData.getSimulationBoard());
        Path astar = pathfinder.astar(hi, factory.getCoordinate());
        astar.addToBoard(factorySimulationData.getSimulationBoard());
        assertTrue(factory.checkSourceAvailableForIngredient("hinge"));
    }

    @Test
    void testIsReadyToContinue() {
        Building factory = assertDoesNotThrow(() -> factoryBuildingFactory.createFactory("myFactory", factoryType, new Coordinate(1, 1), factorySimulationData));
        assertFalse(factory.isReadyToContinue());
        assertDoesNotThrow(() -> factory.addSourceToFactory("Hi"));
        assertFalse(factory.isReadyToContinue());
        assertDoesNotThrow(() -> factory.addSourceToFactory("Ha"));
        assertFalse(factory.isReadyToContinue());
        assertDoesNotThrow(() -> factory.addSourceToFactory("W"));
        assertFalse(factory.isReadyToContinue());
        AStarPathfinder pathfinder = new AStarPathfinder(factorySimulationData.getSimulationBoard());
        pathfinder.astar(factorySimulationData.getExactBuilding("Hi").getCoordinate(), factory.getCoordinate()).addToBoard(factorySimulationData.getSimulationBoard());
        assertFalse(factory.isReadyToContinue());
        pathfinder.astar(factorySimulationData.getExactBuilding("Ha").getCoordinate(), factory.getCoordinate()).addToBoard(factorySimulationData.getSimulationBoard());
        assertFalse(factory.isReadyToContinue());
        pathfinder.astar(factorySimulationData.getExactBuilding("W").getCoordinate(), factory.getCoordinate()).addToBoard(factorySimulationData.getSimulationBoard());
        assertTrue(factory.isReadyToContinue());
    }

    @Test
    void testFactoryAndMine() {
        BuildingType factoryType = factoryMineBuildingFactoryMap.get("Door Factory");
        BuildingType mineType = factoryMineBuildingFactoryMap.get("Wood Mine");
        Building factory = assertDoesNotThrow(() -> factoryBuildingFactory.createFactory("myFactory", factoryType, new Coordinate(1, 1), factoryMineSimulationData));
        Building mine = assertDoesNotThrow(() -> mineBuildingFactory.createMine("myMine", mineType, new Coordinate(2, 2), factoryMineSimulationData));
        assertTrue(factoryMineSimulationData.getBuildingMap().containsKey(factory.getName()));
        assertTrue(factoryMineSimulationData.getBuildingMap().containsKey(mine.getName()));
    }

    @Test
    void testFactoryAndMineSave() throws IOException {
        BuildingType factoryType = factoryMineBuildingFactoryMap.get("Door Factory");
        BuildingType mineType = factoryMineBuildingFactoryMap.get("Wood Mine");
        Building factory = assertDoesNotThrow(() -> factoryBuildingFactory.createFactory("myFactory", factoryType, new Coordinate(1, 1), factoryMineSimulationData));
        Building mine = assertDoesNotThrow(() -> mineBuildingFactory.createMine("myMine", mineType, new Coordinate(2, 2), factoryMineSimulationData));
        factory.addSourceToFactory("Hi");
        factory.addSourceToFactory("Ha");
        factory.addSourceToFactory("W");
        factory.addSourceToFactory("myMine");
        JsonUtility.serializeToFile(BuildingTypeTest.doors1_build_factory_and_mine_success, factoryMineSimulationData);
    }

    @Test
    void testFindUndocumentedBuildingsProvidingRecipes() {
        BuildingType factoryType = factoryMineBuildingFactoryMap.get("Door Factory");
        BuildingType mineType = factoryMineBuildingFactoryMap.get("Wood Mine");
        Building factory = assertDoesNotThrow(() -> factoryBuildingFactory.createFactory("myFactory", factoryType, new Coordinate(1, 1), factoryMineSimulationData));
        Building mine = assertDoesNotThrow(() -> mineBuildingFactory.createMine("myMine", mineType, new Coordinate(2, 2), factoryMineSimulationData));
        List<String> list1 = factory.findUndocumentedBuildingsProvidingRecipes();
        assertTrue(list1.contains(mine.getName()));
        factory.addSourceToFactory(mine.name);
        List<String> list2 = factory.findUndocumentedBuildingsProvidingRecipes();
        assertFalse(list2.contains(mine.getName()));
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
    void testStorageAndFactoryInteraction() {
        // Create a storage building
        Storage storage = (Storage) assertDoesNotThrow(() -> 
            storageBuildingFactory.createStorage("myStorage", storageType, new Coordinate(1, 1), factoryMineSimulationData));
        
        // Create a factory building 
        BuildingType factoryType = factoryMineBuildingFactoryMap.get("Door Factory");
        Factory factory = (Factory) assertDoesNotThrow(() -> 
            factoryBuildingFactory.createFactory("myFactory", factoryType, new Coordinate(2, 2), factoryMineSimulationData));
        
        // Add metal to storage
        storage.addResource("metal");
        storage.addResource("metal");
        
        // Check if factory can use storage as a source for metal
        assertFalse(factory.checkSourceAvailableForIngredient("metal"));
        
        // Add storage as a source to factory
        assertDoesNotThrow(() -> factory.addSourceToFactory(storage.getName()));
        AStarPathfinder pathfinder = new AStarPathfinder(factoryMineSimulationData.getSimulationBoard());
        pathfinder.astar(storage.getCoordinate(), factory.getCoordinate()).addToBoard(factoryMineSimulationData.getSimulationBoard());
        // After adding source, it should no longer appear in available buildings list
        assertTrue(factory.checkSourceAvailableForIngredient("metal"));
    }

    @Test
    void testCreateThrows() {
        assertDoesNotThrow(()->factoryBuildingFactory.create("Door Factory", factoryType, new Coordinate(1, 1), factoryMineSimulationData));
        assertDoesNotThrow(()->mineBuildingFactory.create("Wood Mine", mineType, new Coordinate(2, 2), factoryMineSimulationData));
        assertDoesNotThrow(() ->storageBuildingFactory.create("myStorage", storageType, new Coordinate(3, 3), storageSimulationData));
        BuildingType brokenType = new BuildingType("BrokenType", "BrokenType", null);
        assertThrows(IllegalArgumentException.class, ()-> factoryBuildingFactory.create("Broken", brokenType,new Coordinate(4, 4),factorySimulationData));
    }
}