package ece651.FactorySimulator.CLI;

import ece651.FactorySimulator.Builders.DataBuilder;
import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.FactorySimulationDataTest;
import ece651.FactorySimulator.Requests.Request;
import ece651.FactorySimulator.Requests.UserRequest;
import org.junit.jupiter.api.Test;

import java.io.*;

import static ece651.FactorySimulator.Requests.RequestTest.addRequestToPendingList;
import static org.junit.jupiter.api.Assertions.*;

class StreamCLITest {
    @Test
    void testRunStepAndFinish() throws IOException {
        String input = "114514\nstep\n \n step    0\n step step\nstep 5\nfinish simulation\n\nfinish\n";
        InputStream is = new ByteArrayInputStream(input.getBytes());
        ByteArrayOutputStream os = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(os);

        FactorySimulationData data = FactorySimulationDataTest.loadJsonToData(FactorySimulationDataTest.doors1);
        DataBuilder db = new DataBuilder(data);
        db.build();

        Request request = new UserRequest("door", "D", 12, data);
        Building D = data.getExactBuilding("D");
        addRequestToPendingList(data, request, D);
        data.getSequenceStepper().attach(D);

        StreamCLI cli = new StreamCLI(is, ps, data);
        cli.run();

        String output = os.toString();
        assertTrue(output.contains("Simulation completed at time-step 18"));
    }
}