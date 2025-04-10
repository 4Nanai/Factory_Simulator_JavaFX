package ece651.FactorySimulator.Policies.SourceSelectionPolicy;

import ece651.FactorySimulator.Builders.DataBuilder;
import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Buildings.Storage;
import ece651.FactorySimulator.Events.Core.SourceSelectionResultEvent;
import ece651.FactorySimulator.Events.EventQueue;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Requests.RecipeWrappedRequest;
import ece651.FactorySimulator.Requests.Request;
import ece651.FactorySimulator.TestUtility;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static ece651.FactorySimulator.Policies.SourceSelectionPolicy.RecursivelatSourceSelectionPolicy.PathNode;
import static org.junit.jupiter.api.Assertions.*;

class StorageSourceSelectionPolicyTest {

    @Test
    void testQlenPolicyWithStorage() throws IOException {
        // Load test data with storage buildings
        FactorySimulationData data = FactorySimulationData.loadJsonToData(TestUtility.storage1);
        EventQueue eventQueue = new EventQueue();
        DataBuilder dataBuilder = new DataBuilder(data);
        dataBuilder.setEventProducer(eventQueue);
        dataBuilder.build();

        // Get the buildings we'll work with
        Building doorFactory = data.getExactBuilding("D");
        Building metalStorage = data.getExactBuilding("MetalStorage");
        Building mineM = data.getExactBuilding("M");
        
        // Setup the policy
        QlenSourceSelectionPolicy qlenPolicy = new QlenSourceSelectionPolicy();
        doorFactory.setSourceSelectionPolicy(qlenPolicy);
        
        // Test 1: Storage with no items should behave like normal building
        SourceSelectionResultEvent event1 = new SourceSelectionResultEvent();
        assertEquals(0, metalStorage.getWaitingQueueSize());
        assertEquals(0, mineM.getWaitingQueueSize());
        
        // Test 2: Storage with items should report negative queue length
        metalStorage.addResource("metal");
        metalStorage.addResource("metal");
        metalStorage.addResource("metal");
        assertEquals(-3, metalStorage.getWaitingQueueSize());

        // Test that the policy selects storage when it has items in stock
        List<Building> sources = new ArrayList<>();
        sources.add(metalStorage);
        sources.add(mineM);
        
        Building selected = qlenPolicy.applySourcePolicy(doorFactory, sources, event1);
        assertEquals(metalStorage, selected);
        
        // Verify scores in event
        Map<String, Integer> scores = event1.getFactoryScores();
        assertEquals(-3, scores.get(metalStorage.getName()));
        
        // The map might not contain the mineM if it wasn't considered due to storage being chosen
        assertTrue(scores.containsKey(metalStorage.getName()), "Scores should contain the metalStorage key");
        if (scores.containsKey(mineM.getName())) {
            assertEquals(0, scores.get(mineM.getName()));
        }
    }

    @Test
    void testSimplelatPolicyWithStorage() throws IOException {
        // Load test data with storage buildings
        FactorySimulationData data = FactorySimulationData.loadJsonToData(TestUtility.storage1);
        EventQueue eventQueue = new EventQueue();
        DataBuilder dataBuilder = new DataBuilder(data);
        dataBuilder.setEventProducer(eventQueue);
        dataBuilder.build();

        // Get the buildings we'll work with
        Building hingeFactory = data.getExactBuilding("Hi");
        Building metalStorage = data.getExactBuilding("MetalStorage");
        Building mineM = data.getExactBuilding("M");
        
        // Setup the policy
        SimplelatSourceSelectionPolicy simplelatPolicy = new SimplelatSourceSelectionPolicy();
        hingeFactory.setSourceSelectionPolicy(simplelatPolicy);
        
        // Add some requests to mine to give it positive latency
        Request mRequest = new Request("metal", "Hi", "M", 1, data);
        data.addRequestToPendingList(mRequest);
        mineM.handlePendingRequest();
        assertEquals(1, mineM.calculateTotalLatency());
        
        // Test 1: Storage with no items should behave like normal building
        assertEquals(0, metalStorage.calculateTotalLatency());
        
        // Test 2: Storage with items should report negative latency
        metalStorage.addResource("metal");
        metalStorage.addResource("metal");
        // Latency for metal is 1, so with 2 metals it should be -2
        assertEquals(-2, metalStorage.calculateTotalLatency());

        // Test that the policy selects storage when it has items in stock
        List<Building> sources = new ArrayList<>();
        sources.add(metalStorage);
        sources.add(mineM);
        
        SourceSelectionResultEvent event = new SourceSelectionResultEvent();
        Building selected = simplelatPolicy.applySourcePolicy(hingeFactory, sources, event);
        assertEquals(metalStorage, selected);
        
        // Verify scores in event
        Map<String, Integer> scores = event.getFactoryScores();
        assertEquals(-2, scores.get(metalStorage.getName()));
        
        // The map might not contain the mineM if it wasn't considered due to storage being chosen
        assertTrue(scores.containsKey(metalStorage.getName()), "Scores should contain the metalStorage key");
        if (scores.containsKey(mineM.getName())) {
            assertEquals(1, scores.get(mineM.getName()));
        }
    }
    
    @Test
    void testRecursivelatPolicyWithStorage() throws IOException {
        // Load test data
        FactorySimulationData data = TestUtility.getBuiltData(TestUtility.storage1, new EventQueue());
        
        // Get the buildings we'll work with
        Building hingeFactory = data.getExactBuilding("Hi");
        Storage metalStorage = (Storage) data.getExactBuilding("MetalStorage");
        Building mineM = data.getExactBuilding("M");
        
        // Setup what we need to test the estimate method directly
        String metalItem = "metal";
        RecipeWrappedRequest request = new RecipeWrappedRequest(metalItem, 1);
        
        // Test case 1: Storage has items in stock - should return 0 latency
        metalStorage.addResource(metalItem);
        metalStorage.addResource(metalItem);
        assertEquals(2, metalStorage.getResources().get(metalItem));
        
        int uid = RecursivelatSourceSelectionPolicy.uidGenerator.getUid();
        RecursivelatSourceSelectionPolicy.IngredientUsageTracker usage = 
            new RecursivelatSourceSelectionPolicy.IngredientUsageTracker();
        List<PathNode> path = new ArrayList<>();
        path.add(new PathNode(metalStorage, uid));
        
        int estimatedTime = RecursivelatSourceSelectionPolicy.estimate(request, metalStorage, usage, path);
        assertEquals(0, estimatedTime, "Storage with items in stock should have 0 latency");
        
        // Test case 2: Storage is out of stock but has sources
        // First clear the tracker and resources
        usage = new RecursivelatSourceSelectionPolicy.IngredientUsageTracker();
        metalStorage.getResources().put(metalItem, 0);
        
        // Now test when storage needs to get metal from its source (mine M)
        uid = RecursivelatSourceSelectionPolicy.uidGenerator.getUid();
        path = new ArrayList<>();
        path.add(new PathNode(metalStorage, uid));
        
        estimatedTime = RecursivelatSourceSelectionPolicy.estimate(request, metalStorage, usage, path);
        assertEquals(1, estimatedTime, "Storage with no stock should have latency equal to its fastest source (M has latency 1)");
        
        // Test case 3: Test that policy correctly selects storage when it has items
        metalStorage.addResource(metalItem);
        RecursivelatSourceSelectionPolicy recursivelatPolicy = new RecursivelatSourceSelectionPolicy();
        
        List<Building> sources = new ArrayList<>();
        sources.add(metalStorage);
        sources.add(mineM);
        
        SourceSelectionResultEvent event = new SourceSelectionResultEvent();
        Building selected = recursivelatPolicy.applySourcePolicy(hingeFactory, sources, event);
        assertEquals(metalStorage, selected);
    }
} 