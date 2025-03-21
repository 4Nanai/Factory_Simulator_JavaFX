package ece651.FactorySimulator.Buildings;

import ece651.FactorySimulator.Builders.DataBuilder;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.FactorySimulationDataTest;
import ece651.FactorySimulator.JsonUtility;
import ece651.FactorySimulator.Requests.Request;
import ece651.FactorySimulator.Requests.RequestStatus;
import ece651.FactorySimulator.TimeStamp.SequenceStepper;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class MineTest {

    @Test
//    @Disabled
    void testStep() throws IOException {
        FactorySimulationData data = FactorySimulationDataTest.loadJsonToData(FactorySimulationDataTest.doors1_non_exist_source);
        DataBuilder db = new DataBuilder(data);
        db.build();

        Building W = data.getExactBuilding("W");
        Request request = new Request("wood", "D", "W", 1, data);
        addRequestToPendingList(data, request, W);
        // No need to add new Request Mine, build() will add it to target factory automatically

        // test simulation step
        SequenceStepper stepper = data.getSequenceStepper();
        stepper.attach(W);
        stepper.step();

        // verify the result
        Building D = data.getExactBuilding("D");

        assertFactoryGetResources(D, "wood", 1);
        assertRequestAccomplished(data, request);
        assertMineFinishAllOrder(W);

        String json = JsonUtility.serialize(data);
        FactorySimulationDataTest.saveJsonToFile(FactorySimulationDataTest.doors1_mine_test_1, json);
        FactorySimulationData mineTest = FactorySimulationDataTest.loadJsonToData(FactorySimulationDataTest.doors1_mine_test_1);
        DataBuilder db_test = new DataBuilder(mineTest);
        db_test.build();
        assertEquals(data, mineTest);
    }

    public static void addRequestToPendingList(FactorySimulationData data, Request request, Building target) {
        data.getRequests().add(request);
        data.getRequestMap().put(request.getUid(), request);
        target.addPendingRequest(request.getUid());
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
        FactorySimulationData data = FactorySimulationDataTest.loadJsonToData(FactorySimulationDataTest.doors1);
        DataBuilder db = new DataBuilder(data);
        Request request1 = new Request("wood", "D", "W", 3, data);
        Request request2 = new Request("wood", "D", "W", 3, data);
        Request request3 = new Request("metal", "Hi", "M", 3, data);
        Request request4 = new Request("metal", "Ha", "M", 2, data);
        db.build();
        Building W = data.getExactBuilding("W");
        Building M = data.getExactBuilding("M");
        Building D;
        Building Hi;
        Building Ha;

        // load request to target Mine
        addRequestToPendingList(data, request1, W);
        addRequestToPendingList(data, request2, W);
        addRequestToPendingList(data, request3, M);
        addRequestToPendingList(data, request4, M);

        SequenceStepper stepper = data.getSequenceStepper();
        stepper.attach(List.of(W, M));
        stepper.step();

        // verify pending list empty

        assertTrue(W.pendingRequest.isEmpty());
        assertTrue(M.pendingRequest.isEmpty());

        stepper.step();
        stepper.detach(List.of(W, M));
        // verify save and load

        String saveJson = JsonUtility.serialize(data);
        FactorySimulationDataTest.saveJsonToFile(FactorySimulationDataTest.doors1_mine_test_2, saveJson);
        FactorySimulationData loadedData = FactorySimulationDataTest.loadJsonToData(FactorySimulationDataTest.doors1_mine_test_2);
        DataBuilder loadedDb = new DataBuilder(loadedData);
        loadedDb.build();

        W = loadedData.getExactBuilding("W");
        M = loadedData.getExactBuilding("M");
        D = loadedData.getExactBuilding("D");
        Hi = loadedData.getExactBuilding("Hi");
        Ha = loadedData.getExactBuilding("Ha");
        assertEquals(data, loadedData);
        stepper = loadedData.getSequenceStepper();
        stepper.attach(List.of(W, M));
        stepper.step();

        // verify order status
        W.waitingRequest.forEach(uid -> assertEquals(RequestStatus.READY, data.getRequestMap().get(uid).getStatus()));
        M.waitingRequest.forEach(uid -> assertEquals(RequestStatus.READY, data.getRequestMap().get(uid).getStatus()));

        // verify result
        assertFactoryGetResources(Hi, "metal", 1); // request 3 completes
        assertFactoryGetResources(D, "wood", 1); // request 1 completes
        assertRequestAccomplished(loadedData, request1);
        assertRequestAccomplished(loadedData, request3);
        stepper.step();
        stepper.step();
        assertFactoryGetResources(Ha, "metal", 1); // request 4 completes
        assertRequestAccomplished(loadedData, request4);
        assertMineFinishAllOrder(M);
        stepper.step();
        assertFactoryGetResources(D, "wood", 2); // request 2 completes
        assertRequestAccomplished(loadedData, request2);
        assertMineFinishAllOrder(W);
    }

    @Test
    void testMineRecursionBehavior() throws IOException {
        FactorySimulationData data = FactorySimulationDataTest.loadJsonToData(FactorySimulationDataTest.doors1);
        DataBuilder db = new DataBuilder(data);
        db.build();

        Building W = data.getExactBuilding("W");
        Request request = new Request("wood", "D", "W", 1, data);
        addRequestToPendingList(data, request, W);

        assertDoesNotThrow(W::callUpstreamToWork);
        assertDoesNotThrow(W::callUpstreamToDeliverResources);
        assertDoesNotThrow(() -> W.distributeRequestsToUpstream(request));

        // test simulation step
        SequenceStepper stepper = data.getSequenceStepper();
        stepper.attach(W);
        stepper.step();

        // verify the result
        Building D = data.getExactBuilding("D");

        assertFactoryGetResources(D, "wood", 1);
        assertRequestAccomplished(data, request);
        assertMineFinishAllOrder(W);
    }
}