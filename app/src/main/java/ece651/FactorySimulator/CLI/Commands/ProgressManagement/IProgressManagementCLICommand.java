package ece651.FactorySimulator.CLI.Commands.ProgressManagement;

import ece651.FactorySimulator.Networking.NetworkClient;
import ece651.FactorySimulator.Networking.SessionedResponseCallback;

public interface IProgressManagementCLICommand<T> {
    /**
     * Get the keyword of the command
     *
     * @return the keyword of the command
     */
    String getKeyword();

    /**
     * Execute the command
     *
     * @param args is the user input arguments of the command, split by one or more spaces
     */
    void execute(String[] args, NetworkClient client, SessionedResponseCallback<T> callback);
}
