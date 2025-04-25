package ece651.FactorySimulator.CLI.Commands;

import ece651.FactorySimulator.Events.IVerbosityLimited;
import ece651.FactorySimulator.Networking.DTOs.GlobalConfigDTO;
import ece651.FactorySimulator.Networking.NetworkClient;
import ece651.FactorySimulator.Networking.SimulationResponseCallback;

public class VerbosityCommand implements ISimulationCLICommand {

    @Override
    public String getKeyword() {
        return "verbose";
    }

    @Override
    public void execute(String[] args, NetworkClient client, long progressID, SimulationResponseCallback callback) {
        if(args.length != 1) {
            throw new IllegalArgumentException("Syntax error: verbose <verbosity>");
        }

        int verbosity;
        try {
            verbosity = Integer.parseInt(args[0]);
        }
        catch (NumberFormatException e) {
            throw new IllegalArgumentException("Argument error: verbosity must be an integer");
        }

        if (verbosity < 0 || verbosity > IVerbosityLimited.MAX_VERBOSITY) {
            throw new IllegalArgumentException("Argument error: steps must be between 0 and " + IVerbosityLimited.MAX_VERBOSITY + " inclusive");
        }

        client.setGlobalConfig(progressID, new GlobalConfigDTO(verbosity, null, null), callback);
    }
}
