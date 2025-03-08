package ece651.FactorySimulator;

import org.junit.jupiter.api.Test;

import java.io.*;

import static org.junit.jupiter.api.Assertions.*;

class FactorySimulationDataTest {
    @Test
    void testCreateFactorySimulationData() {
        FactorySimulationData data;
        String fileName = "src/test/resources/doors1.json";
        data = getSimulationData(fileName);
        assertNotNull(data);
    }

    @Test
    void testFileNotFound() {
        FactorySimulationData data;
        String fileName = "src/test/resources/doors.json";
        data = getSimulationData(fileName);
        assertNull(data);
    }

    // This method is used to read the JSON file and return the FactorySimulationData object
    private static FactorySimulationData getSimulationData(String fileName) {
        FactorySimulationData data = null;
        StringBuilder json = new StringBuilder();
        try (FileReader fileReader = new FileReader(fileName)) {
            BufferedReader bufferedReader = new BufferedReader(fileReader);
            while (bufferedReader.ready()) {
                json.append(bufferedReader.readLine());
            }
            data = JsonUtility.fromJson(json.toString(), FactorySimulationData.class);
        } catch (IOException e) {
            System.err.println("Could not read file");
        }
        return data;
    }

    @Test
    void testToString() {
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
}