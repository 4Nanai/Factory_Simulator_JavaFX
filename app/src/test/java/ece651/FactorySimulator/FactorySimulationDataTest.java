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
    public static final String doors1 = "src/test/resources/doors1.json";
    public static final String doors2 = "src/test/resources/doors2.json";
    public static final String doors1_save = "src/test/resources/doors1_save.json";
    public static final String doors1_mine_test_1 = "src/test/resources/doors1_mine_test_1.json";
    public static final String doors1_save_requests = "src/test/resources/doors1_save_requests.json";
    public static final String doors1_save_valid_requests = "src/test/resources/doors1_save_valid_requests.json";
    public static final String doors1_mine_test_2 = "src/test/resources/doors1_mine_test_2.json";
    public static final String doors1_non_exist_source = "src/test/resources/doors1_non_exist_source.json";
    public static final String doors1_cannot_find_source = "src/test/resources/doors1_cannot_find_source.json";
    public static final String doors1_single_request_simulation_save = "src/test/resources/doors1_single_request_simulation_save.json";
    @Test
    void testCreateFactorySimulationData() throws IOException {
        FactorySimulationData data;
        data = loadJsonToData(doors1);
        assertNotNull(data);
    }

    @Test
    void testFileNotFound() {
        String fileName = "src/test/resources/doors.json";
        assertThrows(IOException.class, () -> loadJsonToData(fileName));
    }

    // This method is only used in test to read the JSON file and return the FactorySimulationData object
    public static FactorySimulationData loadJsonToData(String fileName) throws IOException {
        FactorySimulationData data;
        StringBuilder json = new StringBuilder();
        try (FileReader fileReader = new FileReader(fileName)) {
            BufferedReader bufferedReader = new BufferedReader(fileReader);
            while (bufferedReader.ready()) {
                json.append(bufferedReader.readLine());
            }
            data = JsonUtility.deserialize(json.toString(), FactorySimulationData.class);
        } catch (IOException e) {
            System.err.println("Could not read file");
            throw e;
        }
        return data;
    }

    @Test
    void testToString() throws IOException {
        FactorySimulationData data = loadJsonToData(doors1);
        String expected = "Buildings:\n" +
                "[  Building \"D\" : Vacant,\n" +
                "  Building \"Ha\" : Vacant,\n" +
                "  Building \"Hi\" : Vacant,\n" +
                "  Building \"W\" : Vacant,\n" +
                "  Building \"M\" : Vacant\n" +
                "]\n" +
                "Types:\n" +
                "[  type \"door\" : [door],\n" +
                "  type \"handle\" : [handle],\n" +
                "  type \"hinge\" : [hinge]\n" +
                "]\n" +
                "Recipes:\n" +
                "[  Recipe\"door\" : [wood=1, handle=1, hinge=3],\n" +
                "  Recipe\"handle\" : [metal=1],\n" +
                "  Recipe\"hinge\" : [metal=1],\n" +
                "  Recipe\"wood\" : Raw material,\n" +
                "  Recipe\"metal\" : Raw material\n" +
                "]\n" +
                "Requests:\n" +
                "[\n" +
                "]";
        assertEquals(expected, data.toString());

        FactorySimulationData data2 = loadJsonToData(doors1_mine_test_2);
        String expected2 = "Buildings:\n" +
                "[  Building \"D\" : Vacant,\n" +
                "  Building \"Ha\" : Vacant,\n" +
                "  Building \"Hi\" : Vacant,\n" +
                "  Building \"W\" : Busy,\n" +
                "  Building \"M\" : Busy\n" +
                "]\n" +
                "Types:\n" +
                "[  type \"door\" : [door],\n" +
                "  type \"handle\" : [handle],\n" +
                "  type \"hinge\" : [hinge]\n" +
                "]\n" +
                "Recipes:\n" +
                "[  Recipe\"door\" : [wood=1, handle=1, hinge=3],\n" +
                "  Recipe\"handle\" : [metal=1],\n" +
                "  Recipe\"hinge\" : [metal=1],\n" +
                "  Recipe\"wood\" : Raw material,\n" +
                "  Recipe\"metal\" : Raw material\n" +
                "]\n" +
                "Requests:\n" +
                "[  Request 0 : WORKING (Created at 0),\n" +
                "  Request 1 : READY (Created at 0),\n" +
                "  Request 2 : WORKING (Created at 0),\n" +
                "  Request 3 : READY (Created at 0)\n" +
                "]";
        assertEquals(expected2, data2.toString());
    }

    @Test
    void testSaveFactorySimulationData() throws IOException {
        FactorySimulationData data;
        data = loadJsonToData(doors1);
        DataBuilder db = new DataBuilder(data);
        db.build();
        Request request = new UserRequest("door", "D", 12, data);
        data.addRequestToPendingList(request);
        assertNotNull(data);
        String json = JsonUtility.serialize(data);
        assertNotNull(json);
        saveJsonToFile(doors1_save, json);
        FactorySimulationData savedData = loadJsonToData(doors1_save);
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
        FactorySimulationData data = loadJsonToData(doors1);
        FactorySimulationData data2 = loadJsonToData(doors2);
        assertNotEquals(data, data2);
    }

    @Test
    void testEquals() throws IOException {
        FactorySimulationData data = loadJsonToData(doors1);
        FactorySimulationData data2 = loadJsonToData(doors1);
        Object obj = new Object();
        assertEquals(data, data2);
        assertEquals(data.hashCode(), data2.hashCode());
        assertNotEquals(data, obj);
    }

    @Test
    void testRequestDeserialize() throws IOException {
        FactorySimulationData data = FactorySimulationDataTest.loadJsonToData(doors1);
        DataBuilder builder = new DataBuilder(data);
        builder.build();
        data.getRequests().add(new Request("door", "Source", "Target", 1, data));
        String json = JsonUtility.serialize(data);
        saveJsonToFile(doors1_save_requests, json);
        FactorySimulationData data1 = FactorySimulationDataTest.loadJsonToData(doors1_save_requests);
        assertEquals(data.getRequests(), data1.getRequests());
        assertEquals(data.getRequests().get(0).hashCode(), data1.getRequests().get(0).hashCode());
    }

    @Test
    void testRemoveInvalidRequest() throws IOException {
        FactorySimulationData data = loadJsonToData(doors1);
        DataBuilder builder = new DataBuilder(data);
        builder.build();
        assertThrows(IllegalArgumentException.class, () -> data.removeRequest(0));
        Request req = new Request("door", "test", "test", 1, data);
        data.getRequestMap().put(req.getUid(), req);
        assertThrows(RuntimeException.class, () -> data.removeRequest(req.getUid()));
    }

    @Test
    void testSimulationHasFinished() throws IOException {
        FactorySimulationData data = loadJsonToData(doors1);
        DataBuilder builder = new DataBuilder(data);
        builder.build();
        assertFalse(data.hasAnyRequests());
        data.getRequests().add(new Request("door", "Source", "Target", 1, data));
        assertTrue(data.hasAnyRequests());
    }

    @Test
    void testSimulationHasFinishedWithStep() throws IOException {
        FactorySimulationData data = loadJsonToData(doors1);
        EventQueue eventQueue = new EventQueue();
        TestUtility.buildData(data, eventQueue);
        assertFalse(data.hasAnyRequests());
        data.addUserRequestToPendingList(new UserRequest("door", "D", 12, data));
        Building D = data.getExactBuilding("D");
        assertTrue(data.hasAnyRequests());
        SequenceStepper stepper = data.getSequenceStepper();
        stepper.attach(D);
        stepper.stepTo(18);
        assertFalse(data.hasAnyRequests());
    }
}