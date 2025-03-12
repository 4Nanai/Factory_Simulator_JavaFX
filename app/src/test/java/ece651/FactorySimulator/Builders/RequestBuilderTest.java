package ece651.FactorySimulator.Builders;

import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.FactorySimulationDataTest;
import ece651.FactorySimulator.JsonUtility;
import ece651.FactorySimulator.Requests.Request;
import ece651.FactorySimulator.Requests.UserRequest;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;

class RequestBuilderTest {
    @Test
    void testRequestBuilder() throws IOException {
        FactorySimulationData data = FactorySimulationDataTest.loadJsonToData(FactorySimulationDataTest.doors1);
        String fileName = "src/test/resources/doors1_save_valid_requests.json";
        DataBuilder dataBuilder = new DataBuilder(data);
        dataBuilder.build();
        Request request = new UserRequest("door", "D");
        Request request1 = new Request("hinge", "D", "Hi");
        data.getRequests().add(request);
        data.getRequests().add(request1);
        String json = JsonUtility.toJson(data);
        FactorySimulationDataTest.saveJsonToFile(fileName, json);
        FactorySimulationData newData = FactorySimulationDataTest.loadJsonToData(fileName);
        DataBuilder dataBuilder1 = new DataBuilder(newData);
        assertDoesNotThrow(dataBuilder1::build);
        // TODO: assertTrue(newData.getExactBuilding("D").getRequestQueue().contains(request));
        assertEquals(request, newData.getExactRequest(request.getUid()));
        assertEquals(request1, newData.getExactRequest(request1.getUid()));
    }
}