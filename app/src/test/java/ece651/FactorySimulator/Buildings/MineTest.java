package ece651.FactorySimulator.Buildings;

import ece651.FactorySimulator.Builders.DataBuilder;
import ece651.FactorySimulator.Events.EventQueue;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.JsonUtility;
import ece651.FactorySimulator.Requests.Request;
import ece651.FactorySimulator.Requests.RequestStatus;
import ece651.FactorySimulator.Requests.UserRequest;
import ece651.FactorySimulator.TestUtility;
import ece651.FactorySimulator.TimeStamp.SequenceStepper;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class MineTest {
    public static final String doors1_mine_test_1 = "src/test/resources/doors1_mine_test_1.json";

    @Test
//    @Disabled
    void testStep() throws IOException {
        FactorySimulationData data = TestUtility.getBuiltData(TestUtility.doors1, new EventQueue());

        UserRequest request = new UserRequest("wood", "W", 1, data);
        data.addUserRequestToPendingList(request);
        // No need to add new Request Mine, build() will add it to target factory automatically

        Building W = data.getExactBuilding("W");

        // test simulation step
        SequenceStepper stepper = data.getSequenceStepper();
        stepper.attach(W);
        stepper.step();

        // verify the result
        Building D = data.getExactBuilding("D");

        assertEquals(RequestStatus.COMPLETED, request.getStatus());
        assertRequestAccomplished(data, request);
        assertMineFinishAllOrder(W);

        data.saveJsonToFile(doors1_mine_test_1);
        FactorySimulationData mineTest = TestUtility.getBuiltData(doors1_mine_test_1, new EventQueue());
        assertEquals(data, mineTest);
    }


    private static void assertFactoryGetResources(Building D, String resource, int num) {
        assertTrue(D.resources.containsKey(resource));
        assertEquals(num, (int) D.resources.get(resource));
    }

    private static void assertRequestAccomplished(FactorySimulationData data, Request request) {
        assertFalse(data.getRequestMap().containsKey(request.getUid()));
        assertFalse(data.getRequests().contains(request));
    }

    private static void assertMineFinishAllOrder(Building building) {
        assertTrue(building.workingRequest.isEmpty());
        assertTrue(building.pendingRequest.isEmpty());
        assertTrue(building.waitingRequest.isEmpty());
    }

    @Test
//    @Disabled
    void testMoreSteps() throws IOException {
        EventQueue eventQueue = new EventQueue();
        FactorySimulationData data = TestUtility.getBuiltData(TestUtility.doors1, eventQueue);
        UserRequest request1 = new UserRequest("wood", "W", 3, data);
        UserRequest request2 = new UserRequest("wood", "W", 3, data);
        UserRequest request3 = new UserRequest("metal", "M", 3, data);
        UserRequest request4 = new UserRequest("metal", "M", 2, data);
        Building W = data.getExactBuilding("W");
        Building M = data.getExactBuilding("M");
        Building D;
        Building Hi;
        Building Ha;

        // load request to target Mine
        data.addUserRequestToPendingList(request1);
        data.addUserRequestToPendingList(request2);
        data.addUserRequestToPendingList(request3);
        data.addUserRequestToPendingList(request4);

        SequenceStepper stepper = data.getSequenceStepper();
        stepper.attach(List.of(W, M));
        stepper.step();

        // verify pending list empty
        assertTrue(W.pendingRequest.isEmpty());
        assertTrue(M.pendingRequest.isEmpty());

        stepper.step();
        // verify save and load

        data.saveJsonToFile(TestUtility.doors1_mine_test_2);
        FactorySimulationData loadedData = new FactorySimulationData();
        JsonUtility.deserializeFileInPlace(TestUtility.doors1_mine_test_2, loadedData);
        DataBuilder builder = new DataBuilder(loadedData);
        builder.setEventProducer(eventQueue);
        builder.build();
        request1 = (UserRequest) loadedData.getExactRequest(request1.getUid());
        request2 = (UserRequest) loadedData.getExactRequest(request2.getUid());
        request3 = (UserRequest) loadedData.getExactRequest(request3.getUid());
        request4 = (UserRequest) loadedData.getExactRequest(request4.getUid());


        W = loadedData.getExactBuilding("W");
        M = loadedData.getExactBuilding("M");
        D = loadedData.getExactBuilding("D");
        Hi = loadedData.getExactBuilding("Hi");
        Ha = loadedData.getExactBuilding("Ha");
        assertEquals(data, loadedData);
        stepper = loadedData.getSequenceStepper();
        stepper.step();

        // verify order status
        W.waitingRequest.forEach(uid -> assertEquals(RequestStatus.READY, data.getRequestMap().get(uid).getStatus()));
        M.waitingRequest.forEach(uid -> assertEquals(RequestStatus.READY, data.getRequestMap().get(uid).getStatus()));

        // verify result
        assertEquals(RequestStatus.COMPLETED, request3.getStatus()); // request 3 completes
        assertEquals(RequestStatus.COMPLETED, request1.getStatus()); // request 1 completes
        assertRequestAccomplished(loadedData, request1);
        assertRequestAccomplished(loadedData, request3);
        stepper.step();
        stepper.step();
        assertEquals(RequestStatus.COMPLETED, request4.getStatus());  // request 4 completes
        assertRequestAccomplished(loadedData, request4);
        assertMineFinishAllOrder(M);
        stepper.step();
        assertEquals(RequestStatus.COMPLETED, request2.getStatus()); // request 2 completes
        assertRequestAccomplished(loadedData, request2);
        assertMineFinishAllOrder(W);
    }

    @Test
    void testMineRecursionBehavior() throws IOException {
        FactorySimulationData data = TestUtility.getBuiltData(TestUtility.doors1, new EventQueue());

        Building W = data.getExactBuilding("W");
        UserRequest request = new UserRequest("wood", "W", 1, data);
        data.addUserRequestToPendingList(request);

        assertDoesNotThrow(() -> W.callUpstreamToWork(1));
        assertDoesNotThrow(() -> W.callUpstreamToDeliverResources(1));
        assertDoesNotThrow(() -> W.ingredientAssignment(request));

        // test simulation step
        SequenceStepper stepper = data.getSequenceStepper();
        stepper.attach(W);
        stepper.step();

        // verify the result
        Building D = data.getExactBuilding("D");

        assertEquals(RequestStatus.COMPLETED, request.getStatus());
        assertRequestAccomplished(data, request);
        assertMineFinishAllOrder(W);
    }

    @Test
    void testSourceRelatedMethod() throws IOException {
        FactorySimulationData data = TestUtility.getBuiltData(TestUtility.doors1_with_route, new EventQueue());
        Building w = data.getExactBuilding("W");
        List<String> unconnectedSource = w.findUnconnectedSource();
        assertTrue(unconnectedSource.isEmpty());
        assertFalse(w.hasSomethingToRequest());
    }
}
