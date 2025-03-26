package ece651.FactorySimulator.Builders;

import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.FactorySimulationDataTest;
import ece651.FactorySimulator.JsonUtility;
import ece651.FactorySimulator.Requests.Request;
import ece651.FactorySimulator.Requests.UserRequest;
import ece651.FactorySimulator.TestUtility;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;

class RequestBuilderTest {
    public static final String doors1_save_valid_requests = "src/test/resources/doors1_save_valid_requests.json";

    @Test
    void testRequestBuilder() throws IOException {
        FactorySimulationData data = FactorySimulationData.loadJsonToData(TestUtility.doors1);
        DataBuilder dataBuilder = new DataBuilder(data);
        dataBuilder.build();
        Request request = new UserRequest("door", "D", 1, data);
        Request request1 = new Request("hinge", "D", "Hi", 1, data);
        data.getRequests().add(request);
        data.getRequests().add(request1);
        data.saveJsonToFile(doors1_save_valid_requests);
        FactorySimulationData newData = FactorySimulationData.loadJsonToData(doors1_save_valid_requests);
        DataBuilder dataBuilder1 = new DataBuilder(newData);
        assertDoesNotThrow(dataBuilder1::build);
        assertDoesNotThrow(() -> newData.getExactBuilding("D").getRequest(request.getUid()));
        assertEquals(request, newData.getExactRequest(request.getUid()));
        assertEquals(request1, newData.getExactRequest(request1.getUid()));
    }
}