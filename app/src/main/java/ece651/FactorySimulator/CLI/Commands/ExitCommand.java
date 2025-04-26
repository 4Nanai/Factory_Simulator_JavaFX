package ece651.FactorySimulator.CLI.Commands;

import ece651.FactorySimulator.Networking.NetworkClient;
import ece651.FactorySimulator.Networking.SimulationResponseCallback;

public class ExitCommand implements ISimulationCLICommand {
    @Override
    public String getKeyword() {
        return "exit";
    }

    @Override
    public void execute(String[] args, NetworkClient client, long progressID, SimulationResponseCallback callback) {
        if (args.length != 0) {
            throw new IllegalArgumentException("Syntax error: exit (no arguments)");
        }

        client.exit(progressID, callback);
    }
}
