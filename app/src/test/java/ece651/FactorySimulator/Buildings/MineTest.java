package ece651.FactorySimulator.Buildings;

import ece651.FactorySimulator.Builders.DataBuilder;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.FactorySimulationDataTest;
import ece651.FactorySimulator.JsonUtility;
import ece651.FactorySimulator.Requests.Request;
import ece651.FactorySimulator.TimeStamp.SequenceStepper;
import org.junit.jupiter.api.Test;

import java.io.IOException;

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

        // No need to add new Request Mine, build() will add it to target factory automatically

        // test simulation step
        SequenceStepper stepper = SequenceStepper.getInstance();
        stepper.attach(W);
        stepper.step(1);

        // verify the result
        Building D = data.getExactBuilding("D");
        assertTrue(D.resources.containsKey("wood"));
        assertEquals(1, (int) D.resources.get("wood"));
        assertFalse(data.getRequestMap().containsKey(request.getUid()));
        assertFalse(data.getRequests().contains(request));
        assertTrue(W.workingRequest.isEmpty());
        assertTrue(W.pendingRequest.isEmpty());
        assertTrue(W.waitingRequest.isEmpty());
        String json = JsonUtility.deserialize(data);

        FactorySimulationDataTest.saveJsonToFile(FactorySimulationDataTest.doors1_mine_test, json);
        FactorySimulationData mineTest = FactorySimulationDataTest.loadJsonToData(FactorySimulationDataTest.doors1_mine_test);
        DataBuilder db_test = new DataBuilder(mineTest);
        db_test.build();
        assertEquals(data, mineTest);
    }

}