package ece651.FactorySimulator.Buildings;

import ece651.FactorySimulator.Builders.DataBuilder;
import ece651.FactorySimulator.Events.EventQueue;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.FactorySimulationDataTest;
import ece651.FactorySimulator.Requests.Request;
import ece651.FactorySimulator.Requests.RequestStatus;
import ece651.FactorySimulator.Requests.UserRequest;
import ece651.FactorySimulator.TestUtility;
import ece651.FactorySimulator.TimeStamp.SequenceStepper;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class FactoryTest {

    @Test
    void testSimpleStep() throws IOException {
        FactorySimulationData data = FactorySimulationDataTest.loadJsonToData(FactorySimulationDataTest.doors1);
        EventQueue eventQueue = new EventQueue();
        TestUtility.buildDate(data, eventQueue);
        // Create a new Request
        Request request = new UserRequest("door", "D", 2, data);
        data.addRequestToPendingList(request);

        Building D = data.getExactBuilding("D");

        SequenceStepper stepper = data.getSequenceStepper();
        stepper.attach(D);
        stepper.step();

        // Verify the result
        assertEquals(0, D.workingRequest.size());
        assertEquals(0, D.pendingRequest.size());
        assertEquals(request.getUid(), D.waitingRequest.get(0));
        assertEquals(RequestStatus.WAITING, request.getStatus());
    }
}