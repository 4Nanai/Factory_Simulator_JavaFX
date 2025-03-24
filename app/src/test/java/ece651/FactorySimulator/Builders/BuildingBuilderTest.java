package ece651.FactorySimulator.Builders;

import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Events.EventQueue;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.FactorySimulationDataTest;
import ece651.FactorySimulator.Requests.Request;
import ece651.FactorySimulator.Requests.UserRequest;
import ece651.FactorySimulator.TestUtility;
import ece651.FactorySimulator.TimeStamp.SequenceStepper;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class BuildingBuilderTest {

    @Test
    void testBuild() throws IOException {
        FactorySimulationData data = FactorySimulationDataTest.loadJsonToData(FactorySimulationDataTest.doors1);
        Building originalBuilding = data.getBuildings().get(0);
        DataBuilder db = new DataBuilder(data);
        db.build();
        Building currentBuilding = data.getBuildings().get(0);
        assertEquals(originalBuilding.getName(), currentBuilding.getName());
    }

    @Test
    void testEventProducerInjection() throws IOException {
        EventQueue eventQueue = new EventQueue();
        assertFalse(eventQueue.any());
        FactorySimulationData data = TestUtility.getBuiltData(FactorySimulationDataTest.doors1, eventQueue);
        Request request = new UserRequest("door", "D", 12, data);
        data.addRequestToPendingList(request);
        SequenceStepper stepper = data.getSequenceStepper();
        Building D = data.getExactBuilding("D");
        stepper.attach(D);
        stepper.step();
        assertTrue(eventQueue.any());
    }

    @Test
    void testPostException() throws IOException {
        FactorySimulationData data = TestUtility.getBuiltData(FactorySimulationDataTest.doors1, null);
        Building building = data.getExactBuilding("D");
        Request request = new UserRequest("door", "D", 12, data);
        data.addRequestToPendingList(request);
        SequenceStepper stepper = data.getSequenceStepper();
        stepper.attach(building);
        assertThrows(UnsupportedOperationException.class, stepper::step);
    }
}