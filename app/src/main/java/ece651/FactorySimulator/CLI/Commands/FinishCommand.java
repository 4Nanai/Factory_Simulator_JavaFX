package ece651.FactorySimulator.CLI.Commands;

import ece651.FactorySimulator.Networking.NetworkClient;
import ece651.FactorySimulator.Networking.SimulationResponseCallback;

public class FinishCommand implements ISimulationCLICommand {
    @Override
    public String getKeyword() {
        return "finish";
    }

    @Override
    public void execute(String[] args, NetworkClient client, long progressID, SimulationResponseCallback callback) {
        if(args.length != 0) {
            throw new IllegalArgumentException("Syntax error: finish (no arguments)");
        }

        client.finish(progressID, callback);
    }
}
