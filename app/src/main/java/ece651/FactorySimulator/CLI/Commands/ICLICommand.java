package ece651.FactorySimulator.CLI.Commands;

import ece651.FactorySimulator.FactorySimulationData;

public interface ICLICommand {
    String getKeyword();
    void execute(String[] args, FactorySimulationData data);
}
