package ece651.FactorySimulator.Buildings;

import ece651.FactorySimulator.Board.Algorithm.AStarPathfinder;
import ece651.FactorySimulator.Builders.DataBuilder;
import ece651.FactorySimulator.Events.EventQueue;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Requests.Request;
import ece651.FactorySimulator.Requests.RequestStatus;
import ece651.FactorySimulator.TestUtility;
import ece651.FactorySimulator.TimeStamp.SequenceStepper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StorageTest {

    private FactorySimulationData data;
    private Storage s;
    //private String sourceName;
    private SequenceStepper stepper;
    private String item;

    @BeforeEach
    void setUp() throws IOException {
        data = FactorySimulationData.loadJsonToData(TestUtility.storage1);
        DataBuilder builder = new DataBuilder(data);
        EventQueue eventQueue = new EventQueue();
        builder.setEventProducer(eventQueue);
        builder.build();
        Building notStorage = data.getExactBuilding("D");
        assertFalse(notStorage instanceof Storage);
        s = (Storage) data.getExactBuilding("MetalStorage");
        s.currentTime = 0;
        //sourceName = s.getSourcesName().get(0);
        stepper = data.getSequenceStepper();
        item = s.getItemTypeStored();
    }

    @Test
    void loadStorageFromJSONTest() {
        Storage storage = s;
        
        assertEquals("MetalStorage", storage.getName());
        assertEquals("Storage", storage.getBuildingType());
        
        assertEquals("metal", storage.getItemTypeStored());
        assertEquals(50, storage.getCapacity());
        assertEquals(1.5, storage.getPriority());

        assertEquals(1, storage.getSourcesName().size());
        assertEquals("M", storage.getSourcesName().get(0));


    }

    @Test
    void getRemainingCapacityTest() {
        int capacity = s.getCapacity();
        assertEquals(capacity, s.getRemainingCapacity()); // initially should be the same as capacity

        String item = s.getItemTypeStored();

        s.resources.put(item, 3);
        assertEquals(47, s.getRemainingCapacity());

        s.waitingRequest.add(123);
        s.waitingRequest.add(124);
        s.waitingRequest.add(125);
        s.addResource(item);

        assertEquals(3, s.waitingRequest.size());
        assertEquals(capacity - 1, s.getRemainingCapacity()); // 50 - 4 - 0 + 3 = 49

        s.resources.put(item, capacity);
        s.waitingRequest.clear();
        assertEquals(0, s.getRemainingCapacity());

    }

    // --- Tests for workWork ---

    @Test
    void workWork_NoAction_AlreadyWorked() {
        int initialTime = stepper.getTimestamp(); // Should be 0
        s.currentTime = initialTime;
        int initialStock = 5;
        s.resources.put(item, initialStock);


        // Act
        s.workWork(0); // Should fetch globalTime = 0
        addDummyRequestToWaitingList(s, 0);

        // Assert: No changes because currentTime == globalTime
        assertEquals(initialTime, s.currentTime);
        assertEquals(initialStock, s.resources.getOrDefault(item, 0));
        assertEquals(1, s.waitingRequest.size());

        addDummyRequestToWaitingList(s, 1);
        assertEquals(2, s.waitingRequest.size());
        assertEquals(0, s.getOutstandingRequestsAmount());
        assertFalse(s.isBusy);
    }

    @Test
    void workWork_FulfillmentOnly_StockAvailable() {
        // Arrange: Stock, waiting requests, ensure restocking doesn't happen

        addDummyRequestToWaitingList(s, 0);
        addDummyRequestToWaitingList(s, 1);
        addDummyRequestToWaitingList(s, 2); // 3 requests waiting

        // Make sure restocking won't happen
        s.resources.put(item, s.getCapacity() + 3);
        System.out.println(s.resources);
        assertEquals(0, s.getRemainingCapacity());

        // Act: Simulate step 1
        stepper.step(); // Advance time to 1
        s.workWork(1); // storage.currentTime=0, globalTime=1

        // Assert: FIFO fulfillment occurred
        assertEquals(1, s.currentTime); // Time advanced
        assertEquals(s.getCapacity() , s.resources.getOrDefault(item, 0));
        assertEquals(0, s.waitingRequest.size()); // 0 request remaining (103)
        assertEquals(3, s.workingRequest.size()); // 3 requests moved to working
        assertTrue(s.workingRequest.contains(0));
        assertTrue(s.workingRequest.contains(2));
        assertTrue(s.isBusy); // Should be set busy
        assertEquals(0, s.getOutstandingRequestsAmount()); // No restocking

        // Assert status of processed requests (assuming processRequest makes them COMPLETED)
        assertEquals(RequestStatus.COMPLETED, data.getExactRequest(0).getStatus());
        assertEquals(RequestStatus.COMPLETED, data.getExactRequest(2).getStatus());
    }

    @Test
    void restockingTest() {
        stepper.attach(s);
        stepper.attach(data.getExactBuilding("M"));
        assertEquals(50, s.getRemainingCapacity());
        stepper.step();
        s.workWork(1);
        assertEquals(50, s.getRemainingCapacity());
        stepper.stepTo(34);

        assertEquals(49, s.getRemainingCapacity()); // request and get 1 metal from M
        assertEquals(0, s.getOutstandingRequestsAmount());
        stepper.step();
        assertEquals(48, s.getRemainingCapacity()); // request 1 metal from M
        //assertEquals(1, s.resources.get(item));
        assertEquals(0, data.getExactBuilding("M").getWaitingQueueSize());
        assertEquals(2, s.resources.get(item));
    }

    // --- Tests for handlePendingRequest ---

    @Test
    void handlePendingRequest_ValidItem() {
        int validUid = addDummyRequestToData(item, "Ha", s.getName(), 0);
        s.pendingRequest.add(validUid);
        assertEquals(1, s.pendingRequest.size());
        assertEquals(0, s.waitingRequest.size());

        // Act
        s.handlePendingRequest();

        // Assert
        assertEquals(0, s.pendingRequest.size(), "Pending queue should be empty");
        assertEquals(1, s.waitingRequest.size(), "Waiting queue should have 1 item");
        assertTrue(s.waitingRequest.contains(validUid), "Waiting queue should contain the valid UID");
        assertEquals(RequestStatus.WAITING, data.getExactRequest(validUid).getStatus(), "Request status should be WAITING");
    }

    @Test
    void handleThenWorkTest() {
        int uid = addDummyRequestToData(item, "Ha", s.getName(), 0);
        stepper.attach(s);
        stepper.attach(data.getExactBuilding("M"));
        stepper.stepTo(32);
        assertEquals(0, s.waitingRequest.size());
        assertEquals(0, s.pendingRequest.size());
        s.addPendingRequest(uid);
        s.handlePendingRequest();
        assertEquals(1, s.waitingRequest.size());
        assertEquals(51, s.getRemainingCapacity());
        stepper.stepTo(33);
        assertEquals(RequestStatus.WAITING, data.getExactRequest(uid).getStatus());

        stepper.step();
        // test simple delivery from MetalStorage to Ha
        assertEquals("{metal=1}",data.getExactBuilding("Ha").getResources().toString());
        assertEquals(1, data.getExactBuilding("Ha").resources.get("metal"));
    }

    // Helper method to add a dummy request object to FactorySimulationData
    private int addDummyRequestToData(String recipeName, String sourceName, String targetName, int expectedUid) {
        //Building b = data.getExactBuilding(sourceName);
        Request dummyRequest = new Request(recipeName, sourceName, targetName, 1 , data);
        assertEquals(expectedUid, dummyRequest.getUid());
        data.getRequests().add(dummyRequest);

        data.getRequestMap().put(expectedUid, dummyRequest);
        return expectedUid;
    }


    // Helper method to add a dummy request for testing purposes
    private void addDummyRequestToWaitingList(Building building, int expectedUid) {
        Request dummyRequest = new Request(item, "SomeOtherBuilding", building.getName(), 1, data);

        assertEquals(expectedUid, dummyRequest.getUid());
        data.getRequests().add(dummyRequest);
        data.getRequestMap().put(dummyRequest.getUid(), dummyRequest);
        //assertEquals("Request 0 : PENDING (Created at 0)",data.getRequestMap().get(dummyRequest.getUid()).toString());
        building.waitingRequest.add(expectedUid);
    }

    @Test
    void testFindUndocumentedBuildingsProvidingRecipes() {
        List<String> undocumentedBuildingsProvidingRecipes = s.findUndocumentedBuildingsProvidingRecipes();
        assertTrue(undocumentedBuildingsProvidingRecipes.isEmpty());
    }

    @Test
    void testIsReadyToContinue() {
        assertFalse(s.isReadyToContinue());
        AStarPathfinder pathfinder = new AStarPathfinder(data.getSimulationBoard());
        pathfinder.astar(data.getExactBuilding("M").getCoordinate(), s.getCoordinate()).addToBoard(data.getSimulationBoard());
        assertTrue(s.isReadyToContinue());
    }
    @Test
    void testGetSourceConnectedForIngredient() {
        String ingredient = "metal";
        List<Building> sources = s.getSourceConnectedForIngredient(ingredient);
        assertTrue(sources.isEmpty());
    }
}