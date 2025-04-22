package ece651.FactorySimulator.Policies.RecipeSelectionPolicy;

import ece651.FactorySimulator.Builders.DataBuilder;
import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Events.EventQueue;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Requests.Request;
import ece651.FactorySimulator.TestUtility;
import ece651.FactorySimulator.TimeStamp.SequenceStepper;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class ReadyRecipeSelectionPolicyTest {

    @Test
    void testReadyRecipeSelectionPolicy() throws IOException {
        // Create an instance of SJFRecipeSelectionPolicy
        ReadyRecipeSelectionPolicy policy = new ReadyRecipeSelectionPolicy();

        FactorySimulationData data = FactorySimulationData.loadJsonToData(TestUtility.doors2_ready_recipe_selection_test);
        EventQueue eventQueue = new EventQueue();
        DataBuilder dataBuilder = new DataBuilder(data);
        dataBuilder.setEventProducer(eventQueue);
        dataBuilder.build();

        // Create a mock Building object
        Building building = data.getExactBuilding("Hw1");

        // Set the building's recipe selection policy to FIFO
        building.setRecipeSelectionPolicy(policy);

        // Add some requests to the building
        Request readyRequest1 = new Request("handle", "D", "Hw1", 100, data);
        Request readyRequest2 = new Request("hinge", "D", "Hw1", 1, data);
        Request readyRequest3 = new Request("handle", "D", "Hw1", 100, data);
        Request readyRequest4 = new Request("hinge", "D", "Hw1", 1, data);

        // Set the requests to the building
        data.addRequestToPendingList(readyRequest1);
        data.addRequestToPendingList(readyRequest2);
        data.addRequestToPendingList(readyRequest3);
        data.addRequestToPendingList(readyRequest4);

        building.handlePendingRequest();

        building.addTargetResource("metal", 1);

        assertEquals(readyRequest2, policy.applyRecipeSelectionPolicy(building));

        // Get stepper
        SequenceStepper stepper = data.getSequenceStepper();
        stepper.attach(building);
        data.routeAll();
        stepper.stepTo(1);
        building.addTargetResource("metal", 5);
        assertEquals(readyRequest1, policy.applyRecipeSelectionPolicy(building));

        stepper.stepTo(2);
        building.addTargetResource("metal", 5);
        assertEquals(readyRequest3, policy.applyRecipeSelectionPolicy(building));

        stepper.stepTo(102);
        building.addTargetResource("metal", 5);
        assertEquals(readyRequest4, policy.applyRecipeSelectionPolicy(building));

        stepper.stepTo(202);
        assertNull(policy.applyRecipeSelectionPolicy(building));
    }
}