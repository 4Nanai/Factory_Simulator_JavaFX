package ece651.FactorySimulator.CLI.Commands;

import ece651.FactorySimulator.Networking.DTOs.StepDTO;
import ece651.FactorySimulator.Networking.NetworkClient;
import ece651.FactorySimulator.Networking.SimulationResponseCallback;

public class StepCommand implements ISimulationCLICommand {
    @Override
    public String getKeyword() {
        return "step";
    }

    @Override
    public void execute(String[] args, NetworkClient client, long progressID, SimulationResponseCallback callback) {
        if(args.length != 1) {
            throw new IllegalArgumentException("Syntax error: step <steps>");
        }

        long steps;
        try {
            steps = Long.parseLong(args[0]);
        }
        catch (NumberFormatException e) {
            throw new IllegalArgumentException("Argument error: steps must be an integer");
        }

        if (steps < 1 || steps > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Argument error: steps must be between 1 and Integer.MAX_VALUE inclusive");
        }

        client.step(progressID, new StepDTO((int) steps), callback);
    }
}
