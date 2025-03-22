package ece651.FactorySimulator.CLI.Commands;

import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.TimeStamp.SequenceStepper;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class StepCommand implements ICLICommand {
    private final Pattern pattern = Pattern.compile("step (?<steps>\\d+)");

    @Override
    public String getKeyword() {
        return "step";
    }

    @Override
    public void execute(String line, FactorySimulationData data) {
        Matcher matcher = pattern.matcher(line);
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Syntax error: step <steps> (1 <= steps <= Integer.MAX_VALUE)");
        }

        long steps = Long.parseLong(matcher.group("steps"));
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
