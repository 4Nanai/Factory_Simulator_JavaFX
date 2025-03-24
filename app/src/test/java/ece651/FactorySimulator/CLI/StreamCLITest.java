package ece651.FactorySimulator.CLI;

import ece651.FactorySimulator.Builders.DataBuilder;
import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Events.EventQueue;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.FactorySimulationDataTest;
import ece651.FactorySimulator.Requests.Request;
import ece651.FactorySimulator.Requests.UserRequest;
import org.junit.jupiter.api.Test;

import java.io.*;
import java.util.function.Consumer;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;

class StreamCLITest {
    private void testCLIWithInputFile(String filePath, String input, String expectedOutput, Consumer<FactorySimulationData> hook) throws IOException {
        InputStream is = new ByteArrayInputStream(input.getBytes());
        ByteArrayOutputStream os = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(os);

        FactorySimulationData data = FactorySimulationDataTest.loadJsonToData(filePath);
        DataBuilder db = new DataBuilder(data);
        EventQueue eventQueue = new EventQueue();
        db.setEventProducer(eventQueue);
        db.build();

        hook.accept(data);

        StreamCLI cli = new StreamCLI(is, ps, data);
        cli.run();

        String output = os.toString();
        assertEquals(expectedOutput, output);
    }

    @Test
    void testUserRequest() throws IOException {
        String input = "request door D\nrequest door from D\nrequest 'xxx' from 'D'\nrequest 'door' from 'X'\nrequest 'door' from 'D'\nfinish\n";
        String expectedOutput = "0>request: Syntax error: request '<item>' from '<building>'\n" +
                "0>request: Syntax error: request '<item>' from '<building>'\n" +
                "0>request: Building D cannot handle recipe xxx\n" +
                "0>request: Try to get a non-existent Building\n" +
                "0>0>Simulation completed at time-step 18\n";
        testCLIWithInputFile(FactorySimulationDataTest.doors1, input, expectedOutput,
                (data) -> {
                    data.getSequenceStepper().attach(data.getExactBuilding("D"));
                });
    }

    @Test
    void testFinishTimingEquality() throws IOException {
        String input1 = "step 5\nstep 8\nstep 5\n";
        String expectedOutput1 = "0>5>13>Simulation completed at time-step 18\n";
        String input2 = "step 5\nstep 8\nfinish\n";
        String expectedOutput2 = "0>5>13>Simulation completed at time-step 18\n";
        String input3= "step 5\nstep 8\nfinish\n";
        String expectedOutput3 = "0>5>13>Simulation completed at time-step 18\n";
        String input4 = "step 5\nstep 8\nstep 4\nstep 999\n";
        String expectedOutput4 = "0>5>13>17>Simulation completed at time-step 18\n";

        Consumer<FactorySimulationData> hook = (data) -> {
            Request request = new UserRequest("door", "D", 12, data);
            data.addRequestToPendingList(request);
            data.getSequenceStepper().attach(data.getExactBuilding(request.getTargetFactoryName()));
        };
        testCLIWithInputFile(FactorySimulationDataTest.doors1, input1, expectedOutput1, hook);
        testCLIWithInputFile(FactorySimulationDataTest.doors1, input2, expectedOutput2, hook);
        testCLIWithInputFile(FactorySimulationDataTest.doors1, input3, expectedOutput3, hook);
        testCLIWithInputFile(FactorySimulationDataTest.doors1, input4, expectedOutput4, hook);
    }


    @Test
    void testRunStepAndFinish() throws IOException {
        String input = "114514\nstep\n \n step    0\n step step\nstep 5\nfinish simulation\n\nfinish\n";
        String expectedOutput = "0>Command not found: 114514\n" +
                "0>step: Syntax error: step <steps>\n" +
                "0>0>step: Argument error: steps must be between 1 and Integer.MAX_VALUE\n" +
                "0>step: Argument error: steps must be an integer\n" +
                "0>5>finish: Syntax error: finish (no arguments)\n" +
                "5>5>Simulation completed at time-step 18\n";
        testCLIWithInputFile(FactorySimulationDataTest.doors1, input, expectedOutput,
                (data) -> {
                    Request request = new UserRequest("door", "D", 12, data);
                    data.addRequestToPendingList(request);
                    data.getSequenceStepper().attach(data.getExactBuilding(request.getTargetFactoryName()));
                });
    }
}
