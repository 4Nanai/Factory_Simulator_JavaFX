package ece651.FactorySimulator.CLI.Commands;

import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.TimeStamp.SequenceStepper;

public class StepCommand implements ICLICommand {
    @Override
    public String getKeyword() {
        return "step";
    }

    @Override
    public boolean execute(String[] args, FactorySimulationData data) {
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

        SequenceStepper sequenceStepper = data.getSequenceStepper();
        for (int i = 0; i < steps; i++) {
            if(!data.hasAnyRequests()) {
                break;
            }
            sequenceStepper.step();
        }

        return true;
    }
}
