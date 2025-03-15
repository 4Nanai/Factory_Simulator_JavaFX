package ece651.FactorySimulator.Buildings;

import ece651.FactorySimulator.Builders.DataBuilder;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.FactorySimulationDataTest;
import ece651.FactorySimulator.Requests.Request;
import ece651.FactorySimulator.Requests.RequestStatus;
import ece651.FactorySimulator.Requests.UserRequest;
import ece651.FactorySimulator.TimeStamp.SequenceStepper;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static ece651.FactorySimulator.Buildings.MineTest.addRequestToPendingList;
import static org.junit.jupiter.api.Assertions.*;

class FactoryTest {

    @Test
    void testSimpleStep() throws IOException {
        FactorySimulationData data = FactorySimulationDataTest.loadJsonToData(FactorySimulationDataTest.doors1);
        DataBuilder db = new DataBuilder(data);
        db.build();
        // Create a new Request
        Request request = new UserRequest(data.getSequenceStepper().getTimestamp(),"door", "D", 2);
        Building D = data.getExactBuilding("D");
        addRequestToPendingList(data, request, D);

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