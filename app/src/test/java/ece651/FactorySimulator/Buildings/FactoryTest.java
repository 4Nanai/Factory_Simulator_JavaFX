package ece651.FactorySimulator.Buildings;

import ece651.FactorySimulator.Events.EventQueue;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Requests.RequestStatus;
import ece651.FactorySimulator.Requests.UserRequest;
import ece651.FactorySimulator.TestUtility;
import ece651.FactorySimulator.TimeStamp.SequenceStepper;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FactoryTest {

    @Test
    void testSimpleStep() throws IOException {
        FactorySimulationData data = FactorySimulationData.loadJsonToData(TestUtility.doors1);
        EventQueue eventQueue = new EventQueue();
        TestUtility.buildData(data, eventQueue);
        // Create a new Request
        UserRequest request = new UserRequest("door", "D", 2, data);
        data.addUserRequestToPendingList(request);

        Building D = data.getExactBuilding("D");
        data.routeAll();

        SequenceStepper stepper = data.getSequenceStepper();
        stepper.attach(D);
        stepper.step();

        // Verify the result
        assertEquals(0, D.workingRequest.size());
        assertEquals(0, D.pendingRequest.size());
        assertEquals(request.getUid(), D.waitingRequest.get(0));
        assertEquals(RequestStatus.WAITING, request.getStatus());
    }

    @Test
    void testInvalidGetType() {
        Factory factory = new Factory();
        assertThrows(UnsupportedOperationException.class, factory::getType);
    }

    @Test
    void testGetIngredients() throws IOException {
        FactorySimulationData data = TestUtility.getBuiltData(TestUtility.doors1, new EventQueue());
        Factory exactBuilding = (Factory) data.getExactBuilding("D");
        List<String> ingredientsProvided = exactBuilding.getIngredientsProvided();
        assertNotNull(ingredientsProvided);
    }
}