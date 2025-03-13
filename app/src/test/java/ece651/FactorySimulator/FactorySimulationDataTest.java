package ece651.FactorySimulator;

import ece651.FactorySimulator.Builders.DataBuilder;
import ece651.FactorySimulator.Requests.Request;
import org.junit.jupiter.api.Test;

import java.io.*;

import static org.junit.jupiter.api.Assertions.*;

public class FactorySimulationDataTest {
    public static final String doors1 = "src/test/resources/doors1.json";
    public static final String doors2 = "src/test/resources/doors2.json";
    public static final String doors1_mine_test = "src/test/resources/doors1_mine_test.json";
    public static final String doors1_save_requests = "src/test/resources/doors1_save_requests.json";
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
            data = JsonUtility.serialize(json.toString(), FactorySimulationData.class);
        } catch (IOException e) {
            System.err.println("Could not read file");
            throw e;
        }
        return data;
    }

    @Test
    void testToString() throws IOException {
        FactorySimulationData data = loadJsonToData(doors1);
        String expected = "FactorySimulationData{\n" +
                " buildings=[\n" +
                "  Building{\n" +
                "   name='D'\n" +
                "   typeName='door'\n" +
                "   mineName='[]'\n" +
                "   sourcesName=[W, Hi, Ha]\n" +
                "  }, \n" +
                "  Building{\n" +
                "   name='Ha'\n" +
                "   typeName='handle'\n" +
                "   mineName='[]'\n" +
                "   sourcesName=[M]\n" +
                "  }, \n" +
                "  Building{\n" +
                "   name='Hi'\n" +
                "   typeName='hinge'\n" +
                "   mineName='[]'\n" +
                "   sourcesName=[M]\n" +
                "  }, \n" +
                "  Building{\n" +
                "   name='W'\n" +
                "   typeName='null'\n" +
                "   mineName='[wood]'\n" +
                "   sourcesName=[]\n" +
                "  }, \n" +
                "  Building{\n" +
                "   name='M'\n" +
                "   typeName='null'\n" +
                "   mineName='[metal]'\n" +
                "   sourcesName=[]\n" +
                "  }]\n" +
                " types=[\n" +
                "  type{\n" +
                "   name='door'\n" +
                "   recipesName=[door]\n" +
                "  }, \n" +
                "  type{\n" +
                "   name='handle'\n" +
                "   recipesName=[handle]\n" +
                "  }, \n" +
                "  type{\n" +
                "   name='hinge'\n" +
                "   recipesName=[hinge]\n" +
                "  }]\n" +
                " recipes=[\n" +
                "  Recipe{\n" +
                "   output='door'\n" +
                "   ingredients={wood=1, handle=1, hinge=3}\n" +
                "   latency=12\n" +
                "  }, \n" +
                "  Recipe{\n" +
                "   output='handle'\n" +
                "   ingredients={metal=1}\n" +
                "   latency=5\n" +
                "  }, \n" +
                "  Recipe{\n" +
                "   output='hinge'\n" +
                "   ingredients={metal=1}\n" +
                "   latency=1\n" +
                "  }, \n" +
                "  Recipe{\n" +
                "   output='wood'\n" +
                "   ingredients={}\n" +
                "   latency=1\n" +
                "  }, \n" +
                "  Recipe{\n" +
                "   output='metal'\n" +
                "   ingredients={}\n" +
                "   latency=1\n" +
                "  }]\n" +
                " requests=[]\n" +
                "}";
        assertEquals(expected, data.toString());
    }

    @Test
    void testSaveFactorySimulationData() throws IOException {
        FactorySimulationData data;
        data = loadJsonToData(doors1);
        assertNotNull(data);
        String json = JsonUtility.deserialize(data);
        assertNotNull(json);
        String outputFileName = "src/test/resources/doors1_save.json";
        saveJsonToFile(outputFileName, json);
        FactorySimulationData savedData = loadJsonToData(outputFileName);
        assertEquals(savedData, data);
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
        data.getRequests().add(new Request("Type", "Source", "Target", 1));
        String json = JsonUtility.deserialize(data);
        saveJsonToFile(doors1_save_requests, json);
        FactorySimulationData data1 = FactorySimulationDataTest.loadJsonToData(doors1_save_requests);
        assertEquals(data.getRequests(), data1.getRequests());
        assertThrows(IllegalArgumentException.class, () -> {
            final DataBuilder abstractBuilder = new DataBuilder(data1);
            abstractBuilder.build();
        });
        assertEquals(data.getRequests().get(0).hashCode(), data1.getRequests().get(0).hashCode());
    }

    @Test
    void testRemoveInvalidRequest() throws IOException {
        FactorySimulationData data = loadJsonToData(doors1);
        DataBuilder dataBuilder = new DataBuilder(data);
        assertThrows(IllegalArgumentException.class, () -> data.removeRequest(0));
        Request req = new Request("test", "test", "test", 1);
        data.getRequestMap().put(req.getUid(), req);
        assertThrows(RuntimeException.class, () -> data.removeRequest(req.getUid()));
    }
}