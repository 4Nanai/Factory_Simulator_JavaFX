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
        DataBuilder dataBuilder = new DataBuilder(data);
        dataBuilder.build();
        Request request = new UserRequest(data.getSequenceStepper().getTimestamp(), "door", "D", 1);
        Request request1 = new Request(data.getSequenceStepper().getTimestamp(),"hinge", "D", "Hi", 1);
        data.getRequests().add(request);
        data.getRequests().add(request1);
        String json = JsonUtility.serialize(data);
        FactorySimulationDataTest.saveJsonToFile(FactorySimulationDataTest.doors1_save_valid_requests, json);
        FactorySimulationData newData = FactorySimulationDataTest.loadJsonToData(FactorySimulationDataTest.doors1_save_valid_requests);
        DataBuilder dataBuilder1 = new DataBuilder(newData);
        assertDoesNotThrow(dataBuilder1::build);
        assertDoesNotThrow(() -> newData.getExactBuilding("D").getRequest(request.getUid()));
        assertEquals(request, newData.getExactRequest(request.getUid()));
        assertEquals(request1, newData.getExactRequest(request1.getUid()));
    }
}