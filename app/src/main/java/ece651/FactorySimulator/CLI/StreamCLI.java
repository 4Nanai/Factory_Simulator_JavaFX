package ece651.FactorySimulator.CLI;

import ece651.FactorySimulator.CLI.Commands.FinishCommand;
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

    private final FactorySimulationData data;

    private void loadCommands() {
        RequestCommand requestCommand = new RequestCommand();
        commands.put(requestCommand.getKeyword(), requestCommand);

        StepCommand stepCommand = new StepCommand();
        commands.put(stepCommand.getKeyword(), stepCommand);

        FinishCommand finishCommand = new FinishCommand();
        commands.put(finishCommand.getKeyword(), finishCommand);
    }

    public void run() {
        Scanner scanner = new Scanner(in);

        while(true) {
            out.print(data.getSequenceStepper().getTimestamp() + ">");

            String line = scanner.nextLine().trim();
            if(line.isEmpty()) {
                continue;
            }

            String[] parts = line.split("\\s+");
            String command = parts[0];
            if(commands.containsKey(command)) {
                ICLICommand cmd = commands.get(command);
                String[] args = new String[parts.length - 1];
                System.arraycopy(parts, 1, args, 0, parts.length - 1);

                boolean checkFinish = false;
                try {
                    checkFinish = cmd.execute(args, data);
                }
                catch (Exception e) {
                    out.println(cmd.getKeyword() + ": " + e.getMessage());
                }

                // Collect events and output them

                if(checkFinish && !data.hasAnyRequests()) {
                    out.println("Simulation completed at time-step " + data.getSequenceStepper().getTimestamp());
                    break;
                }
            } else {
                out.println("Command not found: " + command);
            }
        }
    }

    public StreamCLI(InputStream in, PrintStream out, FactorySimulationData data) {
        this.in = in;
        this.out = out;
        this.data = data;
        this.commands = new HashMap<>();
        loadCommands();
    }
}
