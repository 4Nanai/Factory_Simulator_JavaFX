package ece651.FactorySimulator.CLI;

import ece651.FactorySimulator.CLI.Commands.*;
import ece651.FactorySimulator.Events.CLIEventVisitor;
import ece651.FactorySimulator.Events.Core.EventBase;
import ece651.FactorySimulator.Events.EventQueue;
import ece651.FactorySimulator.FactorySimulationData;

import java.io.InputStream;
import java.io.PrintStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class StreamCLI {
    private final InputStream in;
    private final PrintStream out;

    private final Map<String, ICLICommand> commands;
    private final EventQueue eventQueue;
    private final CLIEventVisitor eventVisitor;

    private final FactorySimulationData data;

    private void loadCommands() {
        RequestCommand requestCommand = new RequestCommand();
        commands.put(requestCommand.getKeyword(), requestCommand);

        StepCommand stepCommand = new StepCommand();
        commands.put(stepCommand.getKeyword(), stepCommand);

        FinishCommand finishCommand = new FinishCommand();
        commands.put(finishCommand.getKeyword(), finishCommand);

        SaveCommand saveCommand = new SaveCommand();
        commands.put(saveCommand.getKeyword(), saveCommand);

        LoadCommand loadCommand = new LoadCommand(eventQueue);
        commands.put(loadCommand.getKeyword(), loadCommand);

        VerbosityCommand verbosityCommand = new VerbosityCommand();
        commands.put(verbosityCommand.getKeyword(), verbosityCommand);

        SetCommand setCommand = new SetCommand(this.data.getRecipeSelectionPolicyMap().keySet(),
                this.data.getSourceSelectionPolicyMap().keySet());
        commands.put(setCommand.getKeyword(), setCommand);
        
        // Add new commands
        BuildCommand buildCommand = new BuildCommand();
        commands.put(buildCommand.getKeyword(), buildCommand);
        
        RenameCommand renameCommand = new RenameCommand();
        commands.put(renameCommand.getKeyword(), renameCommand);
        
        AutoRouteCommand autoRouteCommand = new AutoRouteCommand();
        commands.put(autoRouteCommand.getKeyword(), autoRouteCommand);
        
        ManualRouteCommand manualRouteCommand = new ManualRouteCommand();
        commands.put(manualRouteCommand.getKeyword(), manualRouteCommand);
    }

    public void run() {
        Scanner scanner = new Scanner(in);

        while(true) {
            out.print(data.getSequenceStepper().getTimestamp() + ">");

            String line = scanner.nextLine().trim();
            if(line.isEmpty()) {
                continue;
            }

            String[] parts = line.split(" +");
            String command = parts[0];
            if(commands.containsKey(command)) {
                // Get the command and arguments
                ICLICommand cmd = commands.get(command);
                String[] args = new String[parts.length - 1];
                System.arraycopy(parts, 1, args, 0, parts.length - 1);

                // Execute the command
                boolean checkFinish = false;
                try {
                    checkFinish = cmd.execute(args, data);
                }
                catch (Exception e) {
                    out.println(cmd.getKeyword() + ": " + e.getMessage());
                }

                // Process all events in the queue according to current verbosity
                while(eventQueue.hasAny()) {
                    EventBase event = eventQueue.get();
                    if(event.getVerbosity() <= data.getVerbosity()) {
                        event.accept(eventVisitor);
                    }
                }

                // Check simulation finish and exit if needed
                if(checkFinish && !data.hasAnyRequests()) {
                    out.println("Simulation completed at time-step " + data.getSequenceStepper().getTimestamp());
                    break;
                }
            } else {
                out.println("Command not found: " + command);
            }
        }
    }

    public StreamCLI(InputStream in, PrintStream out, EventQueue eventQueue, CLIEventVisitor eventVisitor, FactorySimulationData data) {
        this.in = in;
        this.out = out;
        this.data = data;
        this.eventQueue = eventQueue;
        this.eventVisitor = eventVisitor;
        this.commands = new HashMap<>();
        loadCommands();
    }
}
