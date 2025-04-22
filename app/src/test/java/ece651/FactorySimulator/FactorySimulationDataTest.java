package ece651.FactorySimulator;

import ece651.FactorySimulator.Builders.DataBuilder;
import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Events.EventQueue;
import ece651.FactorySimulator.Requests.Request;
import ece651.FactorySimulator.Requests.UserRequest;
import ece651.FactorySimulator.TimeStamp.SequenceStepper;
import org.junit.jupiter.api.Test;

import java.io.*;
import static org.junit.jupiter.api.Assertions.*;

public class FactorySimulationDataTest {
    public static final String doors1_save = "src/test/resources/doors1_save.json";
    public static final String doors1_save_requests = "src/test/resources/doors1_save_requests.json";

    @Test
    void testCreateFactorySimulationData() throws IOException {
        FactorySimulationData data;
        data = FactorySimulationData.loadJsonToData(TestUtility.doors1);
        assertNotNull(data);
    }

    @Test
    void testFileNotFound() {
        String fileName = "src/test/resources/doors.json";
        assertThrows(IOException.class, () -> FactorySimulationData.loadJsonToData(fileName));
    }

    @Test
    void testToString() throws IOException {
        FactorySimulationData data = FactorySimulationData.loadJsonToData(TestUtility.doors1);
        String expected = """
                          Buildings:
                          [  Building "D" at: not placed yet,
                            Building "Ha" at: not placed yet,
                            Building "Hi" at: not placed yet,
                            Building "W" at: not placed yet,
                            Building "M" at: not placed yet
                          ]
                          Types:
                          [  type "door" : [door],
                            type "handle" : [handle],
                            type "hinge" : [hinge]
                          ]
                          Recipes:
                          [  Recipe"door" : [wood=1, handle=1, hinge=3],
                            Recipe"handle" : [metal=1],
                            Recipe"hinge" : [metal=1],
                            Recipe"wood" : Raw material,
                            Recipe"metal" : Raw material
                          ]
                          Requests:
                          [
                          ]""";
        assertEquals(expected, data.toString());

        FactorySimulationData data2 = FactorySimulationData.loadJsonToData(TestUtility.doors1_mine_test_2);
        String expected2 = """
                           Buildings:
                           [  Building "D" at: (0, 0),
                             Building "Ha" at: (5, 5),
                             Building "Hi" at: (10, 10),
                             Building "W" at: (15, 15),
                             Building "M" at: (20, 20)
                           ]
                           Types:
                           [  type "door" : [door],
                             type "handle" : [handle],
                             type "hinge" : [hinge]
                           ]
                           Recipes:
                           [  Recipe"door" : [wood=1, handle=1, hinge=3],
                             Recipe"handle" : [metal=1],
                             Recipe"hinge" : [metal=1],
                             Recipe"wood" : Raw material,
                             Recipe"metal" : Raw material
                           ]
                           Requests:
                           [  Request 0 : WORKING (Created at 0),
                             Request 1 : READY (Created at 0),
                             Request 2 : WORKING (Created at 0),
                             Request 3 : READY (Created at 0)
                           ]""";
        assertEquals(expected2, data2.toString());
    }

    @Test
    void testSaveFactorySimulationData() throws IOException {
        FactorySimulationData data;
        data = FactorySimulationData.loadJsonToData(TestUtility.doors1);
        DataBuilder db = new DataBuilder(data);
        db.build();
        Request request = new UserRequest("door", "D", 12, data);
        data.addRequestToPendingList(request);
        assertNotNull(data);
        String json = JsonUtility.serialize(data);
        assertNotNull(json);
        saveJsonToFile(doors1_save, json);
        FactorySimulationData savedData = FactorySimulationData.loadJsonToData(doors1_save);
        DataBuilder db2 = new DataBuilder(savedData);
        db2.build();
        assertEquals(data, savedData);
    }

    @Test
    void testSaveJsonToFileIOException() {
        // Create a file object pointing to a directory (not a file)
        File directory = new File("src/test/resources");
        // Use the directory path as the file name to trigger IOException
        String directoryPath = directory.getAbsolutePath();
        String json = "{\"key\":\"value\"}";
        // Assert that IOException is thrown
        assertThrows(IOException.class, () -> saveJsonToFile(directoryPath, json));
    }

    // This method is used to save the JSON string to a file
    public static void saveJsonToFile(String fileName, String json) throws IOException {
        try (FileWriter fileWriter = new FileWriter(fileName)) {
            fileWriter.write(json);
        } catch (IOException e) {
            System.err.println("Could not write to file");
            throw e;
        }
    }

    @Test
    void testNotEquals() throws IOException {
        FactorySimulationData data = FactorySimulationData.loadJsonToData(TestUtility.doors1);
        FactorySimulationData data2 = FactorySimulationData.loadJsonToData(TestUtility.doors2);
        assertNotEquals(data, data2);
    }

    @Test
    void testEquals() throws IOException {
        FactorySimulationData data = FactorySimulationData.loadJsonToData(TestUtility.doors1);
        FactorySimulationData data2 = FactorySimulationData.loadJsonToData(TestUtility.doors1);
        Object obj = new Object();
        assertEquals(data, data2);
        assertEquals(data.hashCode(), data2.hashCode());
        assertNotEquals(data, obj);
    }

    @Test
    void testRequestDeserialize() throws IOException {
        FactorySimulationData data = FactorySimulationData.loadJsonToData(TestUtility.doors1);
        DataBuilder builder = new DataBuilder(data);
        builder.build();
        data.getRequests().add(new Request("door", "Source", "Target", 1, data));
        String json = JsonUtility.serialize(data);
        saveJsonToFile(doors1_save_requests, json);
        FactorySimulationData data1 = FactorySimulationData.loadJsonToData(doors1_save_requests);
        assertEquals(data.getRequests(), data1.getRequests());
        assertEquals(data.getRequests().get(0).hashCode(), data1.getRequests().get(0).hashCode());
    }

    @Test
    void testRemoveInvalidRequest() throws IOException {
        FactorySimulationData data = FactorySimulationData.loadJsonToData(TestUtility.doors1);
        DataBuilder builder = new DataBuilder(data);
        builder.build();
        assertThrows(IllegalArgumentException.class, () -> data.removeRequest(0));
        Request req = new Request("door", "test", "test", 1, data);
        data.getRequestMap().put(req.getUid(), req);
        assertThrows(RuntimeException.class, () -> data.removeRequest(req.getUid()));
    }

    @Test
    void testSimulationHasFinished() throws IOException {
        FactorySimulationData data = FactorySimulationData.loadJsonToData(TestUtility.doors1);
        DataBuilder builder = new DataBuilder(data);
        builder.build();
        assertFalse(data.hasAnyRequests());
        data.getRequests().add(new Request("door", "Source", "Target", 1, data));
        assertTrue(data.hasAnyRequests());
    }

    @Test
    void testSimulationHasFinishedWithStep() throws IOException {
        FactorySimulationData data = FactorySimulationData.loadJsonToData(TestUtility.doors1);
        EventQueue eventQueue = new EventQueue();
        TestUtility.buildData(data, eventQueue);
        data.routeAll();
        assertFalse(data.hasAnyRequests());
        data.addUserRequestToPendingList(new UserRequest("door", "D", 12, data));
        Building D = data.getExactBuilding("D");
        assertTrue(data.hasAnyRequests());
        SequenceStepper stepper = data.getSequenceStepper();
        stepper.attach(D);
        stepper.stepTo(100);
        assertFalse(data.hasAnyRequests());
    }

    @Test
    void testRemoveBuildingFromData() throws IOException {
        FactorySimulationData data = TestUtility.getBuiltData(TestUtility.doors1, new EventQueue());
        DataBuilder builder = new DataBuilder(data);
        builder.build();
        assertEquals(5, data.getBuildings().size());
        data.removeBuildingFromData(data.getExactBuilding("D"));
        assertEquals(4, data.getBuildings().size());
    }
}