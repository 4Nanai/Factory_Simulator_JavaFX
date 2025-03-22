package ece651.FactorySimulator.CLI.Commands;

import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.TimeStamp.SequenceStepper;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class StepCommand implements ICLICommand {
    @Override
    public String getKeyword() {
        return "step";
    }

    @Override
    public void execute(String[] args, FactorySimulationData data) {
        if(args.length != 1) {
            throw new IllegalArgumentException("Syntax error: step <steps>");
        }

        long steps = Long.parseLong(args[0]);

        if (steps < 1 || steps > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Argument error: steps must be between 1 and Integer.MAX_VALUE");
        }

        SequenceStepper sequenceStepper = data.getSequenceStepper();
        for (int i = 0; i < steps; i++) {
            sequenceStepper.step();
            if(!data.hasAnyRequests()) {
                break;
            }
        }
    }
}
