package ece651.FactorySimulator;

import ece651.FactorySimulator.CLI.StreamCLI;
import ece651.FactorySimulator.Networking.NetworkClient;

import java.io.InputStream;
import java.io.PrintStream;

public class CLIMain {
    private final StreamCLI cli;

    public CLIMain(InputStream in, PrintStream out, NetworkClient client) {
        this.cli = new StreamCLI(in, out, client);
    }

    public void run() {
        cli.run();
    }
}
