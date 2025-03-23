package ece651.FactorySimulator.CLI.Commands;

import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.TimeStamp.SequenceStepper;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FinishCommand implements ICLICommand {
    @Override
    public String getKeyword() {
        return "finish";
    }

    @Override
    public boolean execute(String[] args, FactorySimulationData data) {
        if(args.length != 0) {
            throw new IllegalArgumentException("Syntax error: finish (no arguments)");
        }

        SequenceStepper sequenceStepper = data.getSequenceStepper();
        while(data.hasAnyRequests()) {
            sequenceStepper.step();
        }

        return true;
    }
}
