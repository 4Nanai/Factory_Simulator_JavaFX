package ece651.FactorySimulator.CLI.Commands;

import ece651.FactorySimulator.Events.IVerbosityLimited;
import ece651.FactorySimulator.FactorySimulationData;

public class VerbosityCommand implements ICLICommand {


    @Override
    public String getKeyword() {
        return "verbose";
    }

    @Override
    public boolean execute(String[] args, FactorySimulationData data) {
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

        data.setVerbosity(verbosity);

        return false;
    }
}
