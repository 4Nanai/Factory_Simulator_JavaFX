package ece651.FactorySimulator.Resources;

import ece651.FactorySimulator.Board.Path.Path;
import ece651.FactorySimulator.Board.SimulationBoard;
import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Events.EventQueue;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.JsonUtility;
import ece651.FactorySimulator.Requests.UserRequest;
import ece651.FactorySimulator.TestUtility;
import ece651.FactorySimulator.TimeStamp.SequenceStepper;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ResourcePipeTest {
    @Test
    void testToString() throws IOException {
        FactorySimulationData data = TestUtility.getBuiltDataWithInputValidation(TestUtility.door_simple_pipe_test, new EventQueue());
        SimulationBoard simulationBoard = data.getSimulationBoard();
        Path path = Path.fromString("(5, 5) -> (4, 5) -> (4, 4) -> (3, 4) -> (3, 3) -> (2, 3) -> (2, 2) -> (1, 2) -> (1, 1) -> (0, 1) -> (0, 0)");
        path.addToBoard(simulationBoard);
        UserRequest userRequest = new UserRequest("door", "D", 5, data);
        data.addUserRequestToPendingList(userRequest);
        SequenceStepper sequenceStepper = data.getSequenceStepper();
        sequenceStepper.stepTo(5);

        Building W = data.getExactBuilding("W");
        // Use reflection to validate the private fields
        try {
            Field resourcePipelinesField = Building.class.getDeclaredField("resourcePipes");
            resourcePipelinesField.setAccessible(true);
            List<ResourcePipe> resourcePipes = (List<ResourcePipe>) resourcePipelinesField.get(W);
            if (resourcePipes != null && !resourcePipes.isEmpty()) {
                ResourcePipe firstPipeline = resourcePipes.get(0);
                assertEquals("Pipe for wood to: D At: (2, 3)", firstPipeline.getName());
                assertEquals("Pipe for wood to: D At: (2, 3)", firstPipeline.toString());
            } else {
                System.out.println("No ResourcePipelines found in Building W.");
            }
        } catch (NoSuchFieldException | IllegalAccessException e) {
            e.printStackTrace();
        }

        JsonUtility.serializeToFile(TestUtility.door_simple_pipe_test_save, data);
        FactorySimulationData data1 = TestUtility.getBuiltDataWithInputValidation(TestUtility.door_simple_pipe_test_save, new EventQueue());
        assertEquals(data, data1);
        data1.getSequenceStepper().stepTo(10);
        assertEquals(1, data1.getExactBuilding("D").getResources().get("wood"));
    }

    @Test
    void testDeliverResource() {
        ResourcePipe pipeline = new ResourcePipe();
        assertDoesNotThrow(() -> pipeline.deliverResource(0));
    }

    @Test
    void testEquals() {
        ResourcePipe pipeline1 = new ResourcePipe();
        ResourcePipe pipeline2 = new ResourcePipe();
        assertEquals(pipeline1, pipeline2);
        assertNotEquals(pipeline1, null);
        assertNotEquals(pipeline1, new Object());
        assertEquals(pipeline1.hashCode(), pipeline2.hashCode());
    }
}