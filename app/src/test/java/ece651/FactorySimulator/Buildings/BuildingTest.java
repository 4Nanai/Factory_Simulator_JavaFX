package ece651.FactorySimulator.Buildings;

import ece651.FactorySimulator.Board.Algorithm.AStarPathfinder;
import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Board.IPlaceable;
import ece651.FactorySimulator.Board.SimulationBoard;
import ece651.FactorySimulator.Builders.BuildingBuilder;
import ece651.FactorySimulator.Builders.DataBuilder;
import ece651.FactorySimulator.Events.EventQueue;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Requests.RecipeWrappedRequest;
import ece651.FactorySimulator.Requests.Request;
import ece651.FactorySimulator.Requests.UserRequest;
import ece651.FactorySimulator.TestUtility;
import ece651.FactorySimulator.TimeStamp.SequenceStepper;
import ece651.FactorySimulator.Types.BuildingType;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;

public class BuildingTest {
    public static final String doors1_non_exist_source = "src/test/resources/ValidatorJsonFiles/doors1_non_exist_source.json";
    public static final String doors1_cannot_find_source = "src/test/resources/doors1_cannot_find_source.json";
    public static final String doors1_single_request_simulation_save = "src/test/resources/doors1_single_request_simulation_save.json";

    /**
     * Test the doors1.json simulation
     * Using qlen policy for the source selection
     * Using FIFO policy for the request selection
     */
    @Test
    void testDoors1Simulation() throws IOException {
        FactorySimulationData data = TestUtility.getBuiltData(TestUtility.doors1, new EventQueue());
        Request request = new UserRequest("door", "D", 12, data);
        data.addRequestToPendingList(request);
        Building D = data.getExactBuilding("D");
        SequenceStepper stepper = data.getSequenceStepper();
        stepper.attach(D);
        stepper.stepTo(21);
    }

    @Test
    void testDoors1SimulationWithSaveAndLoad() throws IOException {
        FactorySimulationData data = TestUtility.getBuiltData(TestUtility.doors1, new EventQueue());
        Request request = new UserRequest("door", "D", 12, data);
        Building D = data.getExactBuilding("D");
        data.addRequestToPendingList(request);
        SequenceStepper stepper = data.getSequenceStepper();
        stepper.attach(D);
        stepper.stepTo(4);
        data.saveJsonToFile(doors1_single_request_simulation_save);
        FactorySimulationData data_test = FactorySimulationData.loadJsonToData(doors1_single_request_simulation_save);
        EventQueue eventQueue_test = new EventQueue();
        TestUtility.buildData(data_test, eventQueue_test);
        assertEquals(data, data_test);
        stepper = data_test.getSequenceStepper();
        stepper.stepTo(21);
    }

    /**
     * Test the doors2.json simulation
     * Using qlen policy for the source selection
     * Using FIFO policy for the request selection
     */
    @Test
    void testDoors2Simulation() throws IOException {
        FactorySimulationData data = FactorySimulationData.loadJsonToData(TestUtility.doors2);
        EventQueue eventQueue = new EventQueue();
        TestUtility.buildData(data, eventQueue);
        UserRequest request = new UserRequest("door", "D", 12, data);
        data.addUserRequestToPendingList(request);
        Building D = data.getExactBuilding("D");
        data.routeAll();
        SequenceStepper stepper = data.getSequenceStepper();
        stepper.attach(D);
        stepper.stepTo(21);
    }

    @Test
    void testReconstructBuilding() throws IOException {
        FactorySimulationData data = FactorySimulationData.loadJsonToData("src/test/resources/doors1.json");
        DataBuilder db = new DataBuilder(data);
        db.setEventProducer(new EventQueue());
        db.build();
        List<Building> buildings = data.getBuildings();
        assertEquals(5, buildings.size());
        testBuildingsUsingDoors1(buildings);
    }

    public static void testBuildingsUsingDoors1(List<Building> buildings) {
        for (Building building : buildings) {
            if (Objects.equals(building.getName(), "D")) {
                assertTrue(building.isFactory());
                assertEquals(Factory.class, building.getClass());
            }
            if (Objects.equals(building.getName(), "Ha")) {
                assertTrue(building.isFactory());
                assertEquals(Factory.class, building.getClass());
            }
            if (Objects.equals(building.getName(), "Hi")) {
                assertTrue(building.isFactory());
                assertEquals(Factory.class, building.getClass());
            }
            if (Objects.equals(building.getName(), "W")) {
                assertTrue(building.isMine());
                assertEquals(Mine.class, building.getClass());
            }
            if (Objects.equals(building.getName(), "M")) {
                assertTrue(building.isMine());
                assertEquals(Mine.class, building.getClass());
            }
        }
    }

    @Test
    void testHashCode() {
        Building building1 = new Building();
        Building building2 = new Building();
        Object obj = new Object();
        assertEquals(building1, building2);
        assertEquals(building1.hashCode(), building2.hashCode());
        assertNotEquals(building1, obj);
    }

    @Test
    void testGetExact() throws IOException {
        FactorySimulationData data = FactorySimulationData.loadJsonToData("src/test/resources/doors1.json");
        DataBuilder ab = new DataBuilder(data);
        List<Building> buildings = data.getBuildings();
        for (Building building : buildings) {
            assertThrows(UnsupportedOperationException.class, () -> building.getMine(""));
            assertThrows(UnsupportedOperationException.class, () -> building.getRequest(0));
            assertThrows(UnsupportedOperationException.class, () -> building.getRecipe(""));
        }

        ab.build();
        buildings = data.getBuildings();
        assertThrows(IllegalArgumentException.class, () -> data.getExactBuilding("A"));
        assertThrows(IllegalArgumentException.class, () -> data.getExactRecipe("Key"));
        assertThrows(IllegalArgumentException.class, () -> data.getExactType("bush"));
        assertThrows(IllegalArgumentException.class, () -> data.getExactRequest(114514));


        List<BuildingType> types = data.getTypes();
        for (Building building : buildings) {
            BuildingType type = null;
            try {
                if (building instanceof Factory factory) type = factory.getType();
            } catch (UnsupportedOperationException ignored) {}
            List<String> outputs = null;
            try {
                if (building instanceof Mine mine) outputs = mine.getMineName();
            } catch (UnsupportedOperationException ignored) {}
            assertFalse(type == null && outputs == null);
            if (type != null) assertTrue(types.contains(type));
            if (outputs != null && !outputs.isEmpty()) {
                for (String output : outputs) {
                    assertDoesNotThrow(() -> data.getExactRecipe(output));
                }
            }
        }
        for (Building building : buildings) {
            assertDoesNotThrow(() -> building.getMine("wood"));
            assertEquals(data.getExactBuilding(building.getName()), building);
            for (String s : building.getSourcesName()) {
                assertTrue(buildings.contains(data.getExactBuilding(s)));
            }
        }
    }

    @Test
    void testSimpleStep() throws IOException {
        FactorySimulationData data = TestUtility.getBuiltData("src/test/resources/doors1.json", new EventQueue());
        // Create a new Request
        UserRequest request = new UserRequest("door", "D", 5, data);
        Building D = data.getExactBuilding("D");
        Building Hi = data.getExactBuilding("Hi");
        Building Ha = data.getExactBuilding("Ha");
        Building W = data.getExactBuilding("W");
        Building M = data.getExactBuilding("M");

        data.addUserRequestToPendingList(request);
        SequenceStepper stepper = data.getSequenceStepper();
        data.routeAll();
        stepper.attach(D);

        assertBuildingQueueStatus(D,0, 1, 0);

        stepper.step();

        // Verify the result
        assertNull(D.resources.get("wood"));

        assertBuildingQueueStatus(Hi, 0, 3, 0);

        assertBuildingQueueStatus(Ha, 0, 1, 0);

        assertBuildingQueueStatus(W, 0, 0, 0);

        assertBuildingQueueStatus(M, 0, 3, 0);


    }

    private static void assertBuildingQueueStatus(Building D, int pending, int waiting, int working) {
        assertEquals(working, D.workingRequest.size());
        assertEquals(pending, D.pendingRequest.size());
        assertEquals(waiting, D.waitingRequest.size());
        if (!D.workingRequest.isEmpty()) {
            assertTrue(D.isBusy);
        } else {
            assertFalse(D.isBusy);
        }
    }

    @Test
    void testInvalidSource() throws IOException {
        FactorySimulationData data = FactorySimulationData.loadJsonToData(doors1_non_exist_source);
        DataBuilder db = new DataBuilder(data);
        EventQueue queue = new EventQueue();
        db.setEventProducer(queue);
        db.build();
        UserRequest request = new UserRequest("door", "D", 5, data);
        assertThrows(IllegalArgumentException.class, () -> data.addUserRequestToPendingList(request));
    }

    @Test
    void testCannotFindSource() throws IOException {
        FactorySimulationData data = TestUtility.getBuiltData(doors1_cannot_find_source, new EventQueue());
        UserRequest request = new UserRequest("door", "D", 5, data);
        assertThrows(IllegalArgumentException.class, () -> data.addUserRequestToPendingList(request));
    }

    @Test
    void testNoUserRequestStep() throws IOException {
        FactorySimulationData data = FactorySimulationData.loadJsonToData(TestUtility.doors1);
        DataBuilder db = new DataBuilder(data);
        db.build();
        Building D = data.getExactBuilding("D");
        SequenceStepper stepper = data.getSequenceStepper();
        stepper.attach(D);
        assertDoesNotThrow(() -> stepper.stepTo(10));
    }

    @Test
    void testNoCurrentWorkingRequest() throws IOException {
        FactorySimulationData data = FactorySimulationData.loadJsonToData(TestUtility.doors1);
        DataBuilder db = new DataBuilder(data);
        db.build();
        assertThrows(IllegalStateException.class, () -> data.getExactBuilding("D").getCurrentWorkingRequest());
    }

    @Test
    void testCoordinateData() throws IOException {
        FactorySimulationData oldVersion = FactorySimulationData.loadJsonToData(TestUtility.doors2);
        for(Building b : oldVersion.getBuildings()) {
            assertEquals(-1, b.getRow());
            assertEquals(-1, b.getColumn());
            assertNull(b.getCoordinate());
        }

        FactorySimulationData fullCoords = TestUtility.getBuiltData("src/test/resources/ValidatorJsonFiles/doors2_full_coord.json", new EventQueue());
        for(Building b : fullCoords.getBuildings()) {
            assertTrue(b.getRow() > 0);
            assertTrue(b.getColumn() > 0);
        }

        FactorySimulationData incompleteCoords = FactorySimulationData.loadJsonToData("src/test/resources/ValidatorJsonFiles/doors2_incomplete_coord.json");
        BuildingBuilder bb = new BuildingBuilder(incompleteCoords, new EventQueue());
        bb.build();
        Building b = incompleteCoords.getExactBuilding("Hw1");
        assertEquals(3, b.getRow());
        assertEquals(-1, b.getColumn());
    }

    @Test
    void testGetBuildingType() {
        Building building = new Factory();
        assertEquals("Factory", building.getBuildingType());
        building = new Mine();
        assertEquals("Mine", building.getBuildingType());
    }

    @Test
    void testBuildingAlreadyExists() throws IOException {
        FactorySimulationData data = TestUtility.getBuiltData(TestUtility.doors1, new EventQueue());
        Building D = data.getExactBuilding("D");
        assertThrows(IllegalArgumentException.class, D::addToData);
    }

    @Test
    void testCanProvideIngredient() {
        Building building = new Building();
        assertFalse(building.canProvideIngredient("ingredient"));
    }

    @Test
    void testAddSourceToFactory() {
        Building building = new Building();
        assertDoesNotThrow(() -> building.addSourceToFactory("SourceA"));
    }

    @Test
    void testFindUndocumentedBuildingsProvidingRecipes() {
        Building building = new Building();
        List<String> recipes = building.findUndocumentedBuildingsProvidingRecipes();
        assertTrue(recipes.isEmpty());
    }


    @Test
    void testGetSourceProvidingIngredient() throws IOException {
        FactorySimulationData data = TestUtility.getBuiltData(TestUtility.doors1, new EventQueue());
        Building building = data.getExactBuilding("D");
        List<Building> sources = building.getSourceProvidingIngredient("IngredientA");
        assertTrue(sources.isEmpty());
    }

    @Test
    void testIsReadyToContinue() {
        Building building = new Building();
        assertTrue(building.isReadyToContinue());
    }

    @Test
    void testFindUnconnectedSourceEmpty() {
        Building building = new Building();
        List<String> res = building.findUnconnectedSource();
        assertTrue(res.isEmpty());
    }

    @Test
    void testFindUnconnectedSourceNotEmpty() throws IOException{
        EventQueue eventQueue = new EventQueue();
        FactorySimulationData data = TestUtility.getBuiltData(TestUtility.doors1, eventQueue);
        Building W = data.getExactBuilding("W");
        Building D = data.getExactBuilding("D");
        Building Hi = data.getExactBuilding("Hi");
        Building Ha = data.getExactBuilding("Ha");
        SimulationBoard board = data.getSimulationBoard();
        AStarPathfinder pathfinder = new AStarPathfinder(board);
        pathfinder.astar(W.getCoordinate(), D.getCoordinate()).addToBoard(board);
        List<String> unconnected = D.findUnconnectedSource();
        assertTrue(D.isSourceConnected("W"));
        assertTrue(unconnected.contains(Hi.getName()));
        assertTrue(unconnected.contains(Ha.getName()));
    }

    @Test
    void testAllBuildingReadyToContinue() throws IOException {
        // (7, 8)
        FactorySimulationData data = TestUtility.getBuiltData(TestUtility.doors1_with_route, new EventQueue());
        SimulationBoard simulationBoard = data.getSimulationBoard();
        IPlaceable placeableAt = simulationBoard.getPlaceableAt(new Coordinate(7, 8));
        assertNotNull(placeableAt);
    }

    @Test
    void testSetName(){
        Building dummy = new Building();
        dummy.setName("Dummy");
        assertEquals("Dummy", dummy.getName());
    }

    @Test
    void testGetSourceConnected() {
        Building building = new Building();
        building.addSourceToFactory("SourceA");
        assertFalse(building.isSourceConnected("SourceA"));
        assertTrue(building.getSourceConnected().isEmpty());
    }

    @Test
    void testUpdateBuildingName() {
        Building building = new Building();
        FactorySimulationData data = new FactorySimulationData();
        data.getBuildings().add(building);
        data.getBuildingMap().put("OldName", building);
        building.setData(data);
        building.setName("OldName");
        building.updateBuildingName("NewName");
        assertEquals("NewName", building.getName());
        assertEquals("NewName", data.getBuildingMap().get("NewName").getName());
    }

    @Test
    void testRequestList() {
        Building building = new Building();
        assertTrue(building.getPendingRequest().isEmpty());
        assertTrue(building.getWorkingRequest().isEmpty());
        FactorySimulationData data = new FactorySimulationData();
        Request request = new Request("door", "H", "D", 1, data);
        int uid = request.getUid();
        data.getRequests().add(request);
        data.getRequestMap().put(uid, request);
        building.setData(data);
        building.workingRequest.add(uid);
        building.isBusy = true;
        RecipeWrappedRequest recipeWrappedRequest = new RecipeWrappedRequest(request);
        assertTrue(building.isWorkingOnIngredient(recipeWrappedRequest));
        assertTrue(building.hasSomethingToRequest());
    }
}