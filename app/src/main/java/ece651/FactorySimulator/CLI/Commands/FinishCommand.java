package ece651.FactorySimulator.CLI.Commands;

import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.TimeStamp.SequenceStepper;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FinishCommand implements ICLICommand {
    private final Pattern pattern = Pattern.compile("finish");

    @Override
    public String getKeyword() {
        return "finish";
    }

    @Override
    public void execute(String line, FactorySimulationData data) {
        Matcher matcher = pattern.matcher(line);
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Syntax error: finish");
        }

        SequenceStepper sequenceStepper = data.getSequenceStepper();
        while(data.hasAnyRequests()) {
            sequenceStepper.step();
        }
    }
}
