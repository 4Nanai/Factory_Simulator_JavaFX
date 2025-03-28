package ece651.FactorySimulator.Policies.SourceSelectionPolicy;

import ece651.FactorySimulator.Builders.DataBuilder;
import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Events.EventQueue;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Requests.RecipeWrappedRequest;
import ece651.FactorySimulator.Requests.UserRequest;
import ece651.FactorySimulator.TestUtility;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RecursivelatSourceSelectionPolicyTest {

    @Test
    void testEstimate() throws IOException {
        FactorySimulationData data = FactorySimulationData.loadJsonToData(TestUtility.doors1);
        EventQueue eventQueue = new EventQueue();
        DataBuilder dataBuilder = new DataBuilder(data);
        dataBuilder.setEventProducer(eventQueue);
        dataBuilder.build();

        RecipeWrappedRequest request = new RecipeWrappedRequest("door", 0);
        Building testBuilding = data.getExactBuilding("D");
        int uid = RecursivelatSourceSelectionPolicy.uidGenerator.getUid();
        RecursivelatSourceSelectionPolicy.IngredientUsageTracker usage = new RecursivelatSourceSelectionPolicy.IngredientUsageTracker();
        List<RecursivelatSourceSelectionPolicy.PathNode> path = new ArrayList<>();
        path.add(new RecursivelatSourceSelectionPolicy.PathNode(testBuilding, uid));
        int ans = RecursivelatSourceSelectionPolicy.estimate(request, testBuilding, usage, path);
        assertEquals(13, ans);
    }

    @Test
    void testEstimateDoor1() throws IOException {
        FactorySimulationData data = FactorySimulationData.loadJsonToData(TestUtility.doors1);
        EventQueue eventQueue = new EventQueue();
        DataBuilder dataBuilder = new DataBuilder(data);
        dataBuilder.setEventProducer(eventQueue);
        dataBuilder.build();
        Building D = data.getExactBuilding("D");
        UserRequest userRequest = new UserRequest("door", "D", 12, data);
        data.addUserRequestToPendingList(userRequest);


        RecipeWrappedRequest request = new RecipeWrappedRequest("door", 0);

        int uid = RecursivelatSourceSelectionPolicy.uidGenerator.getUid();
        RecursivelatSourceSelectionPolicy.IngredientUsageTracker usage = new RecursivelatSourceSelectionPolicy.IngredientUsageTracker();
        List<RecursivelatSourceSelectionPolicy.PathNode> path = new ArrayList<>();
        path.add(new RecursivelatSourceSelectionPolicy.PathNode(D, uid));
        int ans = RecursivelatSourceSelectionPolicy.estimate(request, D, usage, path);
        assertEquals(56, ans);
    }

    @Test
    void testMoreEstimateDoor1() throws IOException {
        FactorySimulationData data = FactorySimulationData.loadJsonToData(TestUtility.doors1);
        EventQueue eventQueue = new EventQueue();
        DataBuilder dataBuilder = new DataBuilder(data);
        dataBuilder.setEventProducer(eventQueue);
        dataBuilder.build();
        Building D = data.getExactBuilding("D");
        UserRequest userRequest = new UserRequest("door", "D", 12, data);
        data.addUserRequestToPendingList(userRequest);

        D.addTargetResource("hinge", 2);

        RecipeWrappedRequest request = new RecipeWrappedRequest("door", 0);

        int uid = RecursivelatSourceSelectionPolicy.uidGenerator.getUid();
        RecursivelatSourceSelectionPolicy.IngredientUsageTracker usage = new RecursivelatSourceSelectionPolicy.IngredientUsageTracker();
        List<RecursivelatSourceSelectionPolicy.PathNode> path = new ArrayList<>();
        path.add(new RecursivelatSourceSelectionPolicy.PathNode(D, uid));
        int ans = RecursivelatSourceSelectionPolicy.estimate(request, D, usage, path);
        assertEquals(38, ans);
    }

    @Test
    void testEstimateDoor2() throws IOException {
        FactorySimulationData data = FactorySimulationData.loadJsonToData(TestUtility.doors2);
        EventQueue eventQueue = new EventQueue();
        DataBuilder dataBuilder = new DataBuilder(data);
        dataBuilder.setEventProducer(eventQueue);
        dataBuilder.build();
        Building D = data.getExactBuilding("D");
        UserRequest userRequest = new UserRequest("door", "D", 12, data);
        data.addUserRequestToPendingList(userRequest);


        RecipeWrappedRequest request = new RecipeWrappedRequest("door", 0);

        int uid = RecursivelatSourceSelectionPolicy.uidGenerator.getUid();
        RecursivelatSourceSelectionPolicy.IngredientUsageTracker usage = new RecursivelatSourceSelectionPolicy.IngredientUsageTracker();
        List<RecursivelatSourceSelectionPolicy.PathNode> path = new ArrayList<>();
        path.add(new RecursivelatSourceSelectionPolicy.PathNode(D, uid));
        int ans = RecursivelatSourceSelectionPolicy.estimate(request, D, usage, path);
        assertEquals(40, ans);
    }

    @Test
    void testMoreEstimateDoor2() throws IOException {
        FactorySimulationData data = FactorySimulationData.loadJsonToData(TestUtility.doors2);
        EventQueue eventQueue = new EventQueue();
        DataBuilder dataBuilder = new DataBuilder(data);
        dataBuilder.setEventProducer(eventQueue);
        dataBuilder.build();
        Building D = data.getExactBuilding("D");
        UserRequest userRequest = new UserRequest("door", "D", 12, data);
        data.addUserRequestToPendingList(userRequest);

        D.addTargetResource("hinge", 2);

        RecipeWrappedRequest request = new RecipeWrappedRequest("door", 0);

        int uid = RecursivelatSourceSelectionPolicy.uidGenerator.getUid();
        RecursivelatSourceSelectionPolicy.IngredientUsageTracker usage = new RecursivelatSourceSelectionPolicy.IngredientUsageTracker();
        List<RecursivelatSourceSelectionPolicy.PathNode> path = new ArrayList<>();
        path.add(new RecursivelatSourceSelectionPolicy.PathNode(D, uid));
        int ans = RecursivelatSourceSelectionPolicy.estimate(request, D, usage, path);
        assertEquals(30, ans);
    }
}