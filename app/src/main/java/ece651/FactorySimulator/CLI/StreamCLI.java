package ece651.FactorySimulator.CLI;

import ece651.FactorySimulator.CLI.Commands.ICLICommand;
import ece651.FactorySimulator.CLI.Commands.RequestCommand;
import ece651.FactorySimulator.CLI.Commands.StepCommand;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.TimeStamp.SequenceStepper;

import java.io.InputStream;
import java.io.PrintStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class StreamCLI {
    private final InputStream in;
    private final PrintStream out;

    private final Map<String, ICLICommand> commands;

    private final FactorySimulationData state;
    private boolean stop;

    private void loadCommands() {
        RequestCommand requestCommand = new RequestCommand();
        commands.put(requestCommand.getKeyword(), requestCommand);

        StepCommand stepCommand = new StepCommand();
        commands.put(stepCommand.getKeyword(), stepCommand);
    }

    public void run() {
        Scanner scanner = new Scanner(in);
        while(!stop) {
            out.print(SequenceStepper.getInstance().getTimeStamp() + ">");
            String line = scanner.nextLine().trim();
            if(line.isEmpty()) {
                continue;
            }
            String command = line.split(" ")[0];
            if(commands.containsKey(command)) {
                ICLICommand cmd = commands.get(command);
                try {
                    cmd.execute(line, state);
                }
                catch (Exception e) {
                    out.println(cmd.getKeyword() + ": " + e.getMessage());
                }
            } else {
                out.println("Command not found: " + command);
            }
        }
    }

    public void stop() {
        stop = true;
    }

    public StreamCLI(InputStream in, PrintStream out, FactorySimulationData state) {
        this.in = in;
        this.out = out;
        this.state = state;
        this.commands = new HashMap<>();
        this.stop = false;
        loadCommands();
    }
}
