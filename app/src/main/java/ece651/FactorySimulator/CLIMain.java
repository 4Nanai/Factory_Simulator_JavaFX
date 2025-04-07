package ece651.FactorySimulator;

import ece651.FactorySimulator.CLI.StreamCLI;
import ece651.FactorySimulator.Events.CLIEventVisitor;
import ece651.FactorySimulator.Events.EventQueue;

import java.io.InputStream;
import java.io.PrintStream;

public class CLIMain {
    private CLIEventVisitor visitor;
    private StreamCLI cli;

    public CLIMain(InputStream in, PrintStream out, EventQueue eventQueue, FactorySimulationData data) {
        visitor = new CLIEventVisitor(out);
        cli = new StreamCLI(in, out, eventQueue, visitor, data);
    }

    public void run() {
        cli.run();
    }
}
