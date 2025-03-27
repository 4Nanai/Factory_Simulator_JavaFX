package ece651.FactorySimulator.Policies.SourceSelectionPolicy;

import ece651.FactorySimulator.Builders.DataBuilder;
import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Events.EventQueue;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Requests.Request;
import ece651.FactorySimulator.TestUtility;
import ece651.FactorySimulator.TimeStamp.SequenceStepper;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SimplelatSourceSelectionPolicyTest {

    @Test
    void testApplySourcePolicy() throws IOException {
        // Create an instance of SJFRecipeSelectionPolicy
        SimplelatSourceSelectionPolicy policy = new SimplelatSourceSelectionPolicy();

        FactorySimulationData data = FactorySimulationData.loadJsonToData(TestUtility.doors2_ready_recipe_selection_test);
        EventQueue eventQueue = new EventQueue();
        DataBuilder dataBuilder = new DataBuilder(data);
        dataBuilder.setEventProducer(eventQueue);
        dataBuilder.build();

        // Create a mock Building object
        Building building = data.getExactBuilding("Hw1");
        Building M1 = data.getExactBuilding("M1");
        Building M2 = data.getExactBuilding("M2");
        // Set the building's recipe selection policy to FIFO
        building.setSourceSelectionPolicy(policy);

        // Add some requests to the building
        Request mineRequest1 = new Request("metal", "Hw1", "M1", 100, data);
        Request mineRequest2 = new Request("metal", "Hw1", "M2", 10, data);

        Request Hw1Request = new Request("handle", "D", "Hw1", 10, data);
        // Set the requests to the building
        data.addRequestToPendingList(mineRequest1);
        data.addRequestToPendingList(mineRequest2);
        data.addRequestToPendingList(Hw1Request);

        M1.handlePendingRequest();
        M2.handlePendingRequest();
        building.handlePendingRequest();
        assertEquals(3, M1.getWaitingRequest().size());
        assertEquals(4, M2.getWaitingRequest().size());

        SequenceStepper stepper = data.getSequenceStepper();
        stepper.attach(building);
        stepper.stepTo(1);

        Request Hw1NewRequest1 = new Request("handle", "D", "Hw1", 10, data);
        data.addRequestToPendingList(Hw1NewRequest1);
        building.handlePendingRequest();
        assertEquals(5, M1.getWaitingRequest().size());
        assertEquals(5, M2.getWaitingRequest().size());
    }
}