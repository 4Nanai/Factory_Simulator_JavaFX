package ece651.FactorySimulator;

import ece651.FactorySimulator.Requests.Request;
import org.junit.jupiter.api.Test;

import java.io.*;

import static org.junit.jupiter.api.Assertions.*;

public class FactorySimulationDataTest {
    @Test
    void testCreateFactorySimulationData() throws IOException {
        FactorySimulationData data;
        String fileName = "src/test/resources/doors1.json";
        data = getSimulationData(fileName);
        assertNotNull(data);
    }

    @Test
    void testFileNotFound() {
        String fileName = "src/test/resources/doors.json";
        assertThrows(IOException.class, () -> getSimulationData(fileName));
    }

    // This method is only used in test to read the JSON file and return the FactorySimulationData object
    public static FactorySimulationData getSimulationData(String fileName) throws IOException {
        FactorySimulationData data;
        StringBuilder json = new StringBuilder();
        try (FileReader fileReader = new FileReader(fileName)) {
            BufferedReader bufferedReader = new BufferedReader(fileReader);
            while (bufferedReader.ready()) {
                json.append(bufferedReader.readLine());
            }
            data = JsonUtility.fromJson(json.toString(), FactorySimulationData.class);
        } catch (IOException e) {
            System.err.println("Could not read file");
            throw e;
        }
        return data;
    }

    @Test
    void testToString() throws IOException {
        String fileName = "src/test/resources/doors1.json";
        FactorySimulationData data = getSimulationData(fileName);
        String expected = "FactorySimulationData{\n" +
                " buildings=[\n" +
                "  Building{\n" +
                "   name='D'\n" +
                "   typeName='door'\n" +
                "   mineName='null'\n" +
                "   sourcesName=[W, Hi, Ha]\n" +
                "  }, \n" +
                "  Building{\n" +
                "   name='Ha'\n" +
                "   typeName='handle'\n" +
                "   mineName='null'\n" +
                "   sourcesName=[M]\n" +
                "  }, \n" +
                "  Building{\n" +
                "   name='Hi'\n" +
                "   typeName='hinge'\n" +
                "   mineName='null'\n" +
                "   sourcesName=[M]\n" +
                "  }, \n" +
                "  Building{\n" +
                "   name='W'\n" +
                "   typeName='null'\n" +
                "   mineName='wood'\n" +
                "   sourcesName=[]\n" +
                "  }, \n" +
                "  Building{\n" +
                "   name='M'\n" +
                "   typeName='null'\n" +
                "   mineName='metal'\n" +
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
                "}";
        assertEquals(expected, data.toString());
    }

    @Test
    void testSaveFactorySimulationData() throws IOException {
        FactorySimulationData data;
        String inputFileName = "src/test/resources/doors1.json";
        data = getSimulationData(inputFileName);
        assertNotNull(data);
        String json = JsonUtility.toJson(data);
        assertNotNull(json);
        String outputFileName = "src/test/resources/doors1_save.json";
        saveJsonToFile(outputFileName, json);
        FactorySimulationData savedData = getSimulationData(outputFileName);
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
    private void saveJsonToFile(String fileName, String json) throws IOException {
        try (FileWriter fileWriter = new FileWriter(fileName)) {
            fileWriter.write(json);
        } catch (IOException e) {
            System.err.println("Could not write to file");
            throw e;
        }
    }

    @Test
    void testNotEquals() throws IOException {
        String fileName = "src/test/resources/doors1.json";
        FactorySimulationData data = getSimulationData(fileName);
        String fileName2 = "src/test/resources/doors2.json";
        FactorySimulationData data2 = getSimulationData(fileName2);
        assertNotEquals(data, data2);
    }

    @Test
    void testEquals() throws IOException {
        String fileName = "src/test/resources/doors1.json";
        FactorySimulationData data = getSimulationData(fileName);
        FactorySimulationData data2 = getSimulationData(fileName);
        Object obj = new Object();
        assertEquals(data, data2);
        assertEquals(data.hashCode(), data2.hashCode());
        assertFalse(data.equals(obj));
    }

    @Test
    void testRequestDeserialize() throws IOException {
        String fileName = "src/test/resources/doors1.json";
        String fileName1 = "src/test/resources/doors1_save_requests.json";
        FactorySimulationData data = FactorySimulationDataTest.getSimulationData(fileName);
        data.getRequests().add(new Request("Type", "Source", "Target"));
        String json = JsonUtility.toJson(data);
        saveJsonToFile(fileName1, json);
        FactorySimulationData data1 = FactorySimulationDataTest.getSimulationData(fileName1);
        assertEquals(data.getRequests(), data1.getRequests());
        assertEquals(data.getRequests().get(0).hashCode(), data1.getRequests().get(0).hashCode());
    }
}