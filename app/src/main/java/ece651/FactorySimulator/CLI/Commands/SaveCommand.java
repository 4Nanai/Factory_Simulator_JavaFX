package ece651.FactorySimulator.CLI.Commands;

import ece651.FactorySimulator.FactorySimulationData;

import java.io.IOException;

public class SaveCommand implements ICLICommand {
    @Override
    public String getKeyword() {
        return "save";
    }

    @Override
    public boolean execute(String[] args, FactorySimulationData data) {
        if(args.length != 1) {
            throw new IllegalArgumentException("Syntax error: save <filename>");
        }

        try {
            data.saveJsonToFile(args[0]);
        }
        catch(IOException e) {
            throw new RuntimeException(e.getMessage());
        }
        catch (Exception e) {
            throw new RuntimeException(e);
        }

        return false;
    }
}
