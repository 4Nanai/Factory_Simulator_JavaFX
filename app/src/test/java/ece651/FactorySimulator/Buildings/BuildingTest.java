package ece651.FactorySimulator.Buildings;

import ece651.FactorySimulator.Builders.DataBuilder;
import ece651.FactorySimulator.Builders.BuildingBuilder;
import ece651.FactorySimulator.Events.EventQueue;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.FactorySimulationDataTest;
import ece651.FactorySimulator.JsonUtility;
import ece651.FactorySimulator.Requests.Request;
import ece651.FactorySimulator.Requests.UserRequest;
import ece651.FactorySimulator.TestUtility;
import ece651.FactorySimulator.TimeStamp.SequenceStepper;
import ece651.FactorySimulator.Types.Type;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;

public class BuildingTest {

    /**
     * Test the doors1.json simulation
     * Using qlen policy for the source selection
     * Using FIFO policy for the request selection
     */
    @Test
    void testDoors1Simulation() throws IOException {
        FactorySimulationData data = FactorySimulationDataTest.loadJsonToData(FactorySimulationDataTest.doors1);
        EventQueue eventQueue = new EventQueue();
        TestUtility.buildDate(data, eventQueue);
        Request request = new UserRequest("door", "D", 12, data);
        data.addRequestToPendingList(request);
        Building D = data.getExactBuilding("D");
        SequenceStepper stepper = data.getSequenceStepper();
        stepper.attach(D);
        stepper.stepTo(21);
    }

    @Test
    void testDoors1SimulationWithSaveAndLoad() throws IOException {
        FactorySimulationData data = FactorySimulationDataTest.loadJsonToData(FactorySimulationDataTest.doors1);
        EventQueue eventQueue = new EventQueue();
        TestUtility.buildDate(data, eventQueue);
        Request request = new UserRequest("door", "D", 12, data);
        Building D = data.getExactBuilding("D");
        data.addRequestToPendingList(request);
        SequenceStepper stepper = data.getSequenceStepper();
        stepper.attach(D);
        stepper.stepTo(4);
        String json = JsonUtility.serialize(data);
        FactorySimulationDataTest.saveJsonToFile(FactorySimulationDataTest.doors1_single_request_simulation_save, json);
        FactorySimulationData data_test = FactorySimulationDataTest.loadJsonToData(FactorySimulationDataTest.doors1_single_request_simulation_save);
        EventQueue eventQueue_test = new EventQueue();
        TestUtility.buildDate(data_test, eventQueue_test);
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
        FactorySimulationData data = FactorySimulationDataTest.loadJsonToData(FactorySimulationDataTest.doors2);
        EventQueue eventQueue = new EventQueue();
        TestUtility.buildDate(data, eventQueue);
        Request request = new UserRequest("door", "D", 12, data);
        data.addRequestToPendingList(request);
        Building D = data.getExactBuilding("D");
        SequenceStepper stepper = data.getSequenceStepper();
        stepper.attach(D);
        stepper.stepTo(21);
    }

    @Test
    void testReconstructBuilding() throws IOException {
        FactorySimulationData data = FactorySimulationDataTest.loadJsonToData("src/test/resources/doors1.json");
        BuildingBuilder bb = new BuildingBuilder(data, null);
        bb.build();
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
        FactorySimulationData data = FactorySimulationDataTest.loadJsonToData("src/test/resources/doors1.json");
        DataBuilder ab = new DataBuilder(data);
        List<Building> buildings = data.getBuildings();
        for (Building building : buildings) {
            assertThrows(UnsupportedOperationException.class, building::getType);
            assertThrows(UnsupportedOperationException.class, () -> building.getMine(""));
            assertThrows(UnsupportedOperationException.class, () -> building.getRequest(0));
        }

        ab.build();
        buildings = data.getBuildings();
        assertThrows(IllegalArgumentException.class, () -> data.getExactBuilding("A"));
        assertThrows(IllegalArgumentException.class, () -> data.getExactRecipe("Key"));
        assertThrows(IllegalArgumentException.class, () -> data.getExactType("bush"));
        assertThrows(IllegalArgumentException.class, () -> data.getExactRequest(114514));


        List<Type> types = data.getTypes();
        for (Building building : buildings) {
            Type type = null;
            try {
                type = building.getType();
            } catch (UnsupportedOperationException ignored) {}
            List<String> outputs = null;
            try {
                outputs = building.getMineName();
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
        FactorySimulationData data = FactorySimulationDataTest.loadJsonToData("src/test/resources/doors1.json");
        EventQueue eventQueue = new EventQueue();
        TestUtility.buildDate(data, eventQueue);
        // Create a new Request
        Request request = new UserRequest("door", "D", 5, data);
        Building D = data.getExactBuilding("D");
        Building Hi = data.getExactBuilding("Hi");
        Building Ha = data.getExactBuilding("Ha");
        Building W = data.getExactBuilding("W");
        Building M = data.getExactBuilding("M");

        data.addRequestToPendingList(request);
        SequenceStepper stepper = data.getSequenceStepper();
        stepper.attach(D);

        assertBuildingQueueStatus(D,1, 0, 0);

        stepper.step();

        // Verify the result
        assertEquals(1, D.resources.get("wood"));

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
        FactorySimulationData data = FactorySimulationDataTest.loadJsonToData(FactorySimulationDataTest.doors1_non_exist_source);
        DataBuilder db = new DataBuilder(data);
        db.build();
        Request request = new UserRequest("door", "D", 5, data);
        data.addRequestToPendingList(request);
        Building D = data.getExactBuilding("D");
        SequenceStepper stepper = data.getSequenceStepper();
        stepper.attach(D);
        assertThrows(IllegalArgumentException.class, stepper::step);
    }

    @Test
    void testCannotFindSource() throws IOException {
        FactorySimulationData data = FactorySimulationDataTest.loadJsonToData(FactorySimulationDataTest.doors1_cannot_find_source);
        EventQueue eventQueue = new EventQueue();
        TestUtility.buildDate(data, eventQueue);
        Request request = new UserRequest("door", "D", 5, data);
        data.addRequestToPendingList(request);
        Building D = data.getExactBuilding("D");
        SequenceStepper stepper = data.getSequenceStepper();
        stepper.attach(D);
        assertThrows(IllegalArgumentException.class, stepper::step);
    }

    @Test
    void testNoUserRequestStep() throws IOException {
        FactorySimulationData data = FactorySimulationDataTest.loadJsonToData(FactorySimulationDataTest.doors1);
        DataBuilder db = new DataBuilder(data);
        db.build();
        Building D = data.getExactBuilding("D");
        SequenceStepper stepper = data.getSequenceStepper();
        stepper.attach(D);
        assertDoesNotThrow(() -> stepper.stepTo(10));
    }
}