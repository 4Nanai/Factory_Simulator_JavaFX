package ece651.FactorySimulator.CLI.Commands;

import ece651.FactorySimulator.FactorySimulationData;

public interface ICLICommand {
    /**
     * Get the keyword of the command
     * @return the keyword of the command
     */
    String getKeyword();

    /**
     * Execute the command
     * @param args is the user input arguments of the command, split by one or more spaces
     * @param data is the FactorySimulationData object
     * @return true if the CLI should check for simulation finish (and exit if so) after this command
     */
    boolean execute(String[] args, FactorySimulationData data);
}
