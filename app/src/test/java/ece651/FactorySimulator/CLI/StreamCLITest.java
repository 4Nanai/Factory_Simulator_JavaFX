//package ece651.FactorySimulator.CLI;
//
//import ece651.FactorySimulator.Buildings.Building;
//import ece651.FactorySimulator.Events.CLIEventVisitor;
//import ece651.FactorySimulator.Events.EventQueue;
//import ece651.FactorySimulator.FactorySimulationData;
//import ece651.FactorySimulator.Policies.RecipeSelectionPolicy.DefaultRecipeSelectionPolicyAdaptor;
//import ece651.FactorySimulator.Policies.RecipeSelectionPolicy.ReadyRecipeSelectionPolicy;
//import ece651.FactorySimulator.Policies.RecipeSelectionPolicy.SJFRecipeSelectionPolicy;
//
//import ece651.FactorySimulator.Policies.SourceSelectionPolicy.RecursivelatSourceSelectionPolicy;
//import ece651.FactorySimulator.Requests.UserRequest;
//import ece651.FactorySimulator.TestUtility;
//import java.nio.file.Files;
//import java.nio.file.Paths;
//import org.junit.jupiter.api.Test;
//
//import java.io.*;
//import java.util.NoSuchElementException;
//import java.util.function.Consumer;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//class StreamCLITest {
//    private String testCLIWithInputFile(String filePath, String input, String expectedOutput, boolean showEvents, Consumer<FactorySimulationData> hook) throws IOException {
//        InputStream is = new ByteArrayInputStream(input.getBytes());
//        ByteArrayOutputStream os = new ByteArrayOutputStream();
//        PrintStream ps = new PrintStream(os);
//
//        EventQueue eventQueue = new EventQueue();
//        FactorySimulationData data = TestUtility.getBuiltData(filePath, eventQueue);
//        data.routeAll();
//        CLIEventVisitor visitor = new CLIEventVisitor(showEvents ? ps : new PrintStream(new ByteArrayOutputStream()));
//        StreamCLI cli = new StreamCLI(is, ps, eventQueue, visitor, data);
//        hook.accept(data);
//        try {
//            cli.run();
//        }
//        catch(NoSuchElementException ex) {
//            if(!ex.getMessage().contains("No line found"))
//                throw ex;
//        }
//
//        String output = os.toString();
//        assertEquals(expectedOutput, output);
//        return output;
//    }
//
//    @Test
//    void testUserRequest() throws IOException {
//        String input = "request door D\nrequest door from D\nrequest 'xxx' from 'D'\nrequest 'door' from 'X'\nrequest 'door' from 'D'\nfinish\n";
//        String expectedOutput = """
//                                0>request: Syntax error: request '<item>' from '<building>'
//                                0>request: Syntax error: request '<item>' from '<building>'
//                                0>request: Building D cannot handle recipe xxx
//                                0>request: Try to get a non-existent Building
//                                0>0>Simulation completed at time-step 56
//                                """;
//        testCLIWithInputFile(TestUtility.doors1, input, expectedOutput, false,
//                (data) -> {});
//    }
//
//    @Test
//    void testRunStepAndFinish() throws IOException {
//        String input = "114514\nstep\n \n step    0\n step step\nstep 5\nfinish simulation\n\nfinish\n";
//        String expectedOutput = """
//                                0>Command not found: 114514
//                                0>step: Syntax error: step <steps>
//                                0>0>step: Argument error: steps must be between 1 and Integer.MAX_VALUE inclusive
//                                0>step: Argument error: steps must be an integer
//                                0>5>finish: Syntax error: finish (no arguments)
//                                5>5>Simulation completed at time-step 56
//                                """;
//        testCLIWithInputFile(TestUtility.doors1, input, expectedOutput, false,
//                (data) -> {
//                    UserRequest request = new UserRequest("door", "D", 12, data);
//                    data.addUserRequestToPendingList(request);
//                });
//    }
//
//    @Test
//    void testVerbosity() throws IOException {
//        String invalidInput = "verbose xxx xxx\nverbose xxx\nverbose -1\nverbose 3\n";
//        String invalidOutput = """
//                               0>verbose: Syntax error: verbose <verbosity>
//                               0>verbose: Argument error: verbosity must be an integer
//                               0>verbose: Argument error: steps must be between 0 and 2 inclusive
//                               0>verbose: Argument error: steps must be between 0 and 2 inclusive
//                               0>""";
//        testCLIWithInputFile(TestUtility.doors1, invalidInput, invalidOutput, true,
//                (data) -> {});
//
//        String level0Input = "verbose 0\nrequest 'door' from 'D'\nfinish\n";
//        String level0Output = """
//                              0>0>0>[order complete] Order 0 completed (door) at time 56
//                              Simulation completed at time-step 56
//                              """;
//        testCLIWithInputFile(TestUtility.doors1, level0Input, level0Output, true,
//                (data) -> {});
//
//        String level1Input = "verbose 1\nrequest 'door' from 'D'\nfinish\n";
//        String level1Output = """
//                              0>0>[ingredient assignment]: wood assigned to W to deliver to D
//                              [ingredient assignment]: handle assigned to Ha to deliver to D
//                              [ingredient assignment]: metal assigned to M to deliver to Ha
//                              [ingredient assignment]: hinge assigned to Hi to deliver to D
//                              [ingredient assignment]: metal assigned to M to deliver to Hi
//                              [ingredient assignment]: hinge assigned to Hi to deliver to D
//                              [ingredient assignment]: metal assigned to M to deliver to Hi
//                              [ingredient assignment]: hinge assigned to Hi to deliver to D
//                              [ingredient assignment]: metal assigned to M to deliver to Hi
//                              0>[ingredient delivered]: wood to D from W on cycle 1
//                              [ingredient delivered]: metal to Ha from M on cycle 1
//                              [ingredient delivered]: metal to Hi from M on cycle 2
//                              [ingredient delivered]: metal to Hi from M on cycle 3
//                              [ingredient delivered]: metal to Hi from M on cycle 4
//                              [ingredient delivered]: hinge to D from Hi on cycle 22
//                              [ingredient delivered]: hinge to D from Hi on cycle 23
//                              [ingredient delivered]: hinge to D from Hi on cycle 24
//                              [ingredient delivered]: handle to D from Ha on cycle 35
//                              [order complete] Order 0 completed (door) at time 56
//                              Simulation completed at time-step 56
//                              """;
//        testCLIWithInputFile(TestUtility.doors1, level1Input, level1Output, true,
//                (data) -> {});
//
//        String level2Input = "verbose 2\nrequest 'door' from 'D'\nfinish\n";
//        String level2Output =  new String(Files.readAllBytes(Paths.get("src/test/resources/PolicyJsonTestFile/doors1_verbosity2_output.txt")));
//        testCLIWithInputFile(TestUtility.doors1, level2Input, level2Output, true,
//                (data) -> {});
//    }
//
//    @Test
//    void testSave() throws IOException {
//        String input = "request 'door' from 'D'\nstep 5\nsave x x\nsave /\\/\\/\\\nsave src/test/resources/save_test.json\n";
//        String expectedOutput = """
//                                0>0>5>save: Syntax error: save <filename>
//                                5>save: /\\/\\/\\ (No such file or directory)
//                                5>5>""";
//        testCLIWithInputFile(TestUtility.doors2, input, expectedOutput, false,
//                (data) -> {});
//    }
//
//    @Test
//    void testLoad() throws IOException {
//        String input = "request 'door' from 'D'\nstep 10\n load x x\nload /\\/\\/\\\nload src/test/resources/load_test.json\nstep 10\nstep 3\n";
//        String expectedOutput = """
//                                0>0>10>load: Syntax error: load <filename>
//                                10>load: /\\/\\/\\ (No such file or directory)
//                                10>5>step: No path found from (5, 5) to (0, 0)
//                                6>9>""";
//        testCLIWithInputFile(TestUtility.doors1, input, expectedOutput, false,
//                (data) -> {});
//    }
//
//    @Test
//    void testRequestPolicyInvalid() throws IOException {
//        String input = "set xxx\nset policy xxx\nset policy request xxx\nset policy request xxx on 'xxx'\nset policy request 'xxx' on xxx\nset policy request 'door' in 'D'\nset policy request 'xxx' on 'D'\nset policy request 'fifo' on 'xxx'\n";
//        String expectedOutput = """
//                                0>set: Syntax error: set <type> <type-specific-args> (type=policy)
//                                0>set: Syntax error: set policy <type> (type=source|request)
//                                0>set: Syntax error: set policy request <policy> on <target> (policy=fifo|ready|sjf)
//                                0>set: Syntax error: set policy request <policy> on <target> (policy=fifo|ready|sjf)
//                                0>set: Syntax error: set policy request <policy> on <target> (policy=fifo|ready|sjf)
//                                0>set: Syntax error: set policy request <policy> on <target> (policy=fifo|ready|sjf)
//                                0>set: Try to get a non-existent Recipe Selection Policy
//                                0>set: Try to get a non-existent Building
//                                0>""";
//        testCLIWithInputFile(TestUtility.doors1, input, expectedOutput, false,
//                (data) -> {});
//    }
//
//    @Test
//    void testRequestPolicyDefault() throws IOException {
//        String input = """
//                       set policy request 'sjf' on 'D'
//                       save src/test/resources/PolicyJsonTestFile/policy_test_d_sjf.json
//                       set policy request default on 'D'
//                       save src/test/resources/PolicyJsonTestFile/policy_test_d_default.json
//                       set policy request 'ready' on default
//                       save src/test/resources/PolicyJsonTestFile/policy_test_default_ready.json
//                       """;
//        String expectedOutput = "0>0>0>0>0>0>0>";
//        testCLIWithInputFile(TestUtility.doors1, input, expectedOutput, false,
//                (data) -> {});
//
//        FactorySimulationData data1 = TestUtility.getBuiltData("src/test/resources/PolicyJsonTestFile/policy_test_d_sjf.json", new EventQueue());
//        assertEquals(SJFRecipeSelectionPolicy.class, data1.getExactBuilding("D").getRecipeSelectionPolicy().getClass());
//
//        FactorySimulationData data2 = TestUtility.getBuiltData("src/test/resources/PolicyJsonTestFile/policy_test_d_default.json", new EventQueue());
//        assertEquals(DefaultRecipeSelectionPolicyAdaptor.class, data2.getExactBuilding("D").getRecipeSelectionPolicy().getClass());
//        assertEquals(data2.getDefaultRecipeSelectionPolicy(), data2.getExactBuilding("D").getRecipeSelectionPolicy());
//
//        FactorySimulationData data3 = TestUtility.getBuiltData("src/test/resources/PolicyJsonTestFile/policy_test_default_ready.json", new EventQueue());
//        assertEquals(DefaultRecipeSelectionPolicyAdaptor.class, data3.getExactBuilding("D").getRecipeSelectionPolicy().getClass());
//        assertEquals(data3.getDefaultRecipeSelectionPolicy(), data3.getExactBuilding("D").getRecipeSelectionPolicy());
//        assertEquals(ReadyRecipeSelectionPolicy.class, data3.getDefaultRecipeSelectionPolicy().getActualPolicy().getClass());
//    }
//
//    @Test
//    void testRequestPolicyWildcard() throws IOException {
//        String input = """
//                       set policy request 'sjf' on *
//                       save src/test/resources/PolicyJsonTestFile/policy_test_wildcard_sjf.json
//                       set policy request default on *
//                       save src/test/resources/PolicyJsonTestFile/policy_test_wildcard_default.json
//                       """;
//        String expectedOutput = "0>0>0>0>0>";
//        testCLIWithInputFile(TestUtility.doors1, input, expectedOutput, false,
//                (data) -> {});
//
//        FactorySimulationData data1 = TestUtility.getBuiltData("src/test/resources/PolicyJsonTestFile/policy_test_wildcard_sjf.json", new EventQueue());
//        for(Building building : data1.getBuildings()) {
//            assertEquals(SJFRecipeSelectionPolicy.class, building.getRecipeSelectionPolicy().getClass());
//        }
//
//        FactorySimulationData data2 = TestUtility.getBuiltData("src/test/resources/PolicyJsonTestFile/policy_test_wildcard_default.json", new EventQueue());
//        for(Building building : data2.getBuildings()) {
//            assertEquals(DefaultRecipeSelectionPolicyAdaptor.class, building.getRecipeSelectionPolicy().getClass());
//            assertEquals(data2.getDefaultRecipeSelectionPolicy(), building.getRecipeSelectionPolicy());
//        }
//    }
//
//    @Test
//    void testRequestPolicyDefaultSelf() throws IOException {
//        String input = """
//                       set policy request 'ready' on default
//                       set policy request default on default
//                       save src/test/resources/PolicyJsonTestFile/policy_test_default_self.json
//                       """;
//        String expectedOutput = "0>0>0>0>";
//        testCLIWithInputFile(TestUtility.doors1, input, expectedOutput, false,
//                (data) -> {});
//
//        FactorySimulationData data = TestUtility.getBuiltData("src/test/resources/PolicyJsonTestFile/policy_test_default_self.json", new EventQueue());
//        assertEquals(ReadyRecipeSelectionPolicy.class, data.getDefaultRecipeSelectionPolicy().getActualPolicy().getClass());
//    }
//
//    @Test
//    void testSourceSelectionPolicyInvalid() throws IOException {
//        String level2Input = "set xxx\nset policy xxx\nset policy source xxx\nset policy source xxx on 'xxx'\nset policy source 'xxx' on xxx\nset policy source 'qlen' in 'D'\nset policy source 'xxx' on 'D'\nset policy source 'qlen' on 'xxx'\n";
//        String level2Output = """
//                              0>set: Syntax error: set <type> <type-specific-args> (type=policy)
//                              0>set: Syntax error: set policy <type> (type=source|request)
//                              0>set: Syntax error: set policy request <policy> on <target> (policy=qlen|recursivelat|simplelat)
//                              0>set: Syntax error: set policy request <policy> on <target> (policy=qlen|recursivelat|simplelat)
//                              0>set: Syntax error: set policy request <policy> on <target> (policy=qlen|recursivelat|simplelat)
//                              0>set: Syntax error: set policy request <policy> on <target> (policy=qlen|recursivelat|simplelat)
//                              0>set: Try to get a non-existent Source Selection Policy
//                              0>set: Try to get a non-existent Building
//                              0>""";
//        testCLIWithInputFile(TestUtility.doors1, level2Input, level2Output, true,
//                (data) -> {});
//    }
//
//    @Test
//    void testSourceSelectionPolicyDefaultSelf() throws IOException {
//        String input = """
//                       set policy source 'recursivelat' on default
//                       set policy source default on default
//                       save src/test/resources/PolicyJsonTestFile/policy_test_source_default_self.json
//                       """;
//        String expectedOutput = "0>0>0>0>";
//        testCLIWithInputFile(TestUtility.doors1, input, expectedOutput, false,
//                (data) -> {});
//
//        FactorySimulationData data = TestUtility.getBuiltData("src/test/resources/PolicyJsonTestFile/policy_test_source_default_self.json", new EventQueue());
//        assertEquals(RecursivelatSourceSelectionPolicy.class, data.getDefaultSourceSelectionPolicy().getActualPolicy().getClass());
//    }
//
//    @Test
//    void testSimplelatSourceSelectionPolicy() throws IOException {
//        String level2Input = "verbose 2\nset policy source 'simplelat' on *\nrequest 'door' from 'D'\nstep 3\nrequest 'door' from 'D'\nfinish\n";
//        String level2Output = new String(Files.readAllBytes(Paths.get("src/test/resources/PolicyJsonTestFile/doors1_simplelat_test_output.txt")));
//        testCLIWithInputFile(TestUtility.doors1, level2Input, level2Output, true,
//                (data) -> {});
//    }
//
//    @Test
//    void testSimplelatAndQlenPolicy() throws IOException {
//        String level2Input = "verbose 2\nset policy source 'qlen' on *\nrequest 'door' from 'D'\nstep 3\nrequest 'door' from 'D'\nfinish\n";
//        String qlenOutput = new String(Files.readAllBytes(Paths.get("src/test/resources/PolicyJsonTestFile/doors1_qlen_test_output.txt")));
//        String simplelatOutput = new String(Files.readAllBytes(Paths.get("src/test/resources/PolicyJsonTestFile/doors1_simplelat_test_output.txt")));
//        String output = testCLIWithInputFile(TestUtility.doors1, level2Input, qlenOutput, true,
//                (data) -> {});
//        assertNotEquals(simplelatOutput, output);
//    }
//
//    @Test
//    void testDoors2Json() throws IOException {
//        String level2Input = "verbose 2\nrequest 'door' from 'D'\nfinish\n";
//        String doors2Output = new String(Files.readAllBytes(Paths.get("src/test/resources/PolicyJsonTestFile/doors2_default_output.txt")));
//        testCLIWithInputFile(TestUtility.doors2, level2Input, doors2Output, true,
//                (data) -> {});
//    }
//
//    @Test
//    void testRecursivelatSourceSelectionPolicy() throws IOException {
//        String level2Input = "verbose 2\nset policy source 'recursivelat' on *\nrequest 'door' from 'D'\nfinish\n";
//        String level2Output = new String(Files.readAllBytes(Paths.get("src/test/resources/PolicyJsonTestFile/doors1_recursivelat_test_output.txt")));
//        testCLIWithInputFile(TestUtility.doors1, level2Input, level2Output, true,
//                (data) -> {});
//    }
//
//    @Test
//    void testDoors2_2DoorsSimplelatSourceSelectionPolicy() throws IOException {
//        String level2Input = "verbose 2\nset policy source 'simplelat' on *\nrequest 'door' from 'D'\nstep 5\nrequest 'door' from 'D'\nfinish\n";
//        String level2Output = new String(Files.readAllBytes(Paths.get("src/test/resources/PolicyJsonTestFile/doors2_simplelat_test_output.txt")));
//        testCLIWithInputFile(TestUtility.doors2, level2Input, level2Output, true,
//                (data) -> {});
//    }
//
//    @Test
//    void testDoors2_2DoorsRecursivelatSourceSelectionPolicy() throws IOException {
//        String level2Input = "verbose 2\nset policy source 'recursivelat' on *\nrequest 'door' from 'D'\nstep 5\nrequest 'door' from 'D'\nfinish\n";
//        String level2Output = new String(Files.readAllBytes(Paths.get("src/test/resources/PolicyJsonTestFile/doors2_recursivelat_test_output.txt")));
//        testCLIWithInputFile(TestUtility.doors2, level2Input, level2Output, true,
//                (data) -> {});
//    }
//
//    @Test
//    void testDoors1ValidCircularDependency() throws IOException {
//        String input = "verbose 1\nrequest 'double_doors' from 'DD'\nfinish\n";
//        String expectedOutput = new String(Files.readAllBytes(Paths.get("src/test/resources/ValidatorJsonFiles/doors1_valid_circular_dependency_output.txt")));
//        testCLIWithInputFile(TestUtility.doors1_valid_circular_dependency, input, expectedOutput, true,
//                (data) -> {});
//    }
//
//    @Test
//    void testDoors1WithStorage() throws IOException {
//        String input = "verbose 2\nrequest 'door' from 'D'\nfinish\n";
//        String expectedOutput = new String(Files.readAllBytes(Paths.get("src/test/resources/StorageJsonFiles/simpleStorage_simulation_output.txt")));
//        testCLIWithInputFile(TestUtility.storage1, input, expectedOutput, true, data -> {});
//    }
//}
