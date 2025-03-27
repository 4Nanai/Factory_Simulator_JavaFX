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
        UniqueFactory uniqueFactory = new UniqueFactory(0, data.getExactBuilding("D"));
        RecursivelatSourceSelectionPolicy.uidGenerator.getUid();
        Usage usage = new Usage();
        Path path = new Path(uniqueFactory);
        int ans = RecursivelatSourceSelectionPolicy.estimate(request, uniqueFactory, usage, path);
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

        UniqueFactory uniqueFactory = new UniqueFactory(0, D);
        RecursivelatSourceSelectionPolicy.uidGenerator.getUid();
        Usage usage = new Usage();
        Path path = new Path(uniqueFactory);
        int ans = RecursivelatSourceSelectionPolicy.estimate(request, uniqueFactory, usage, path);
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

        UniqueFactory uniqueFactory = new UniqueFactory(0, D);
        RecursivelatSourceSelectionPolicy.uidGenerator.getUid();
        Usage usage = new Usage();
        Path path = new Path(uniqueFactory);
        int ans = RecursivelatSourceSelectionPolicy.estimate(request, uniqueFactory, usage, path);
        assertEquals(38, ans);
    }
}