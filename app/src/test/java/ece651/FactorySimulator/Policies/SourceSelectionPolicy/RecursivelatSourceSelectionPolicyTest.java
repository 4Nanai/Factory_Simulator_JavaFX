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

import static ece651.FactorySimulator.Policies.SourceSelectionPolicy.RecursivelatSourceSelectionPolicy.PathNode;
import static ece651.FactorySimulator.Policies.SourceSelectionPolicy.RecursivelatSourceSelectionPolicy.BuildingLatencyPair;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class RecursivelatSourceSelectionPolicyTest {

    @Test
    void testIntermediateDataStructureEquals() throws IOException {
        FactorySimulationData data = TestUtility.getBuiltData(TestUtility.doors1, new EventQueue());
        Building d = data.getExactBuilding("D");
        Building ha = data.getExactBuilding("Ha");

        PathNode node1 = new PathNode(d, 0);
        PathNode node2 = new PathNode(d, 0);
        PathNode node3 = new PathNode(d, 1);
        PathNode node4 = new PathNode(ha, 0);

        BuildingLatencyPair pair1 = new BuildingLatencyPair(d, 0);
        BuildingLatencyPair pair2 = new BuildingLatencyPair(d, 0);
        BuildingLatencyPair pair3 = new BuildingLatencyPair(d, 1);
        BuildingLatencyPair pair4 = new BuildingLatencyPair(ha, 0);

        assertNotEquals(node1, null);
        assertNotEquals(pair1, node1);
        assertEquals(node1, node2);
        assertNotEquals(node1, node3);
        assertNotEquals(node1, node4);
        assertEquals(node1.hashCode(), node2.hashCode());
        assertNotEquals(node1.hashCode(), node3.hashCode());

        assertNotEquals(pair1, null);
        assertNotEquals(node1, pair1);
        assertEquals(pair1, pair2);
        assertNotEquals(pair1, pair3);
        assertNotEquals(pair1, pair4);
        assertEquals(pair1.hashCode(), pair2.hashCode());
        assertNotEquals(pair1.hashCode(), pair3.hashCode());
    }

    @Test
    void testEstimate() throws IOException {
        FactorySimulationData data = TestUtility.getBuiltData(TestUtility.doors1, new EventQueue());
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
        FactorySimulationData data = TestUtility.getBuiltData(TestUtility.doors1, new EventQueue());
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
        FactorySimulationData data = TestUtility.getBuiltData(TestUtility.doors1, new EventQueue());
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
        FactorySimulationData data = TestUtility.getBuiltData(TestUtility.doors2, new EventQueue());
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
        FactorySimulationData data = TestUtility.getBuiltData(TestUtility.doors2, new EventQueue());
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