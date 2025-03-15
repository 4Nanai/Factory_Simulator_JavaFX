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

class MineTest {

    @Test
    void testStep() throws IOException {
        FactorySimulationData data = FactorySimulationDataTest.loadJsonToData(FactorySimulationDataTest.doors1);
        DataBuilder db = new DataBuilder(data);
        Request request = new Request("wood", "D", "W", 1);
        data.getRequests().add(request);
        db.build();

        Building W = data.getExactBuilding("W");
        W.addPendingRequest(request.getUid());
        // No need to add new Request Mine, build() will add it to target factory automatically

        // test simulation step
        SequenceStepper stepper = SequenceStepper.getInstance();
        stepper.attach(W);
        stepper.step(1);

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
    void testMoreSteps() throws IOException {
        FactorySimulationData data = FactorySimulationDataTest.loadJsonToData(FactorySimulationDataTest.doors1);
        DataBuilder db = new DataBuilder(data);
        Request request1 = new Request("wood", "D", "W", 3);
        Request request2 = new Request("wood", "D", "W", 3);
        Request request3 = new Request("metal", "Hi", "M", 3);
        Request request4 = new Request("metal", "Ha", "M", 2);
        data.getRequests().addAll(List.of(request1, request2, request3, request4));
        db.build();
        Building W = data.getExactBuilding("W");
        Building M = data.getExactBuilding("M");
        Building D;
        Building Hi;
        Building Ha;

        // load request to target Mine
        W.addPendingRequest(request1.getUid());
        W.addPendingRequest(request2.getUid());
        M.addPendingRequest(request3.getUid());
        M.addPendingRequest(request4.getUid());

        SequenceStepper stepper = SequenceStepper.getInstance();
        stepper.attach(List.of(W, M));
        stepper.step(1);

        // verify pending list empty

        assertTrue(W.pendingRequest.isEmpty());
        assertTrue(M.pendingRequest.isEmpty());

        stepper.step(1);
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
        stepper.attach(List.of(W, M));
        stepper.step(1);

        // verify order status
        W.waitingRequest.forEach(uid -> assertEquals(RequestStatus.READY, data.getRequestMap().get(uid).getStatus()));
        M.waitingRequest.forEach(uid -> assertEquals(RequestStatus.READY, data.getRequestMap().get(uid).getStatus()));

        // verify result
        assertFactoryGetResources(Hi, "metal", 1); // request 3 completes
        assertFactoryGetResources(D, "wood", 1); // request 1 completes
        assertRequestAccomplished(loadedData, request1);
        assertRequestAccomplished(loadedData, request3);
        stepper.step(2);
        assertFactoryGetResources(Ha, "metal", 1); // request 4 completes
        assertRequestAccomplished(loadedData, request4);
        assertMineFinishAllOrder(M);
        stepper.step(1);
        assertFactoryGetResources(D, "wood", 2); // request 2 completes
        assertRequestAccomplished(loadedData, request2);
        assertMineFinishAllOrder(W);
    }
}