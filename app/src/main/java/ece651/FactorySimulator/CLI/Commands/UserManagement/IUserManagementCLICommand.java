package ece651.FactorySimulator.CLI.Commands.UserManagement;

import ece651.FactorySimulator.Networking.NetworkClient;
import ece651.FactorySimulator.Networking.ResponseCallback;

public interface IUserManagementCLICommand {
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
    void execute(String[] args, NetworkClient client, ResponseCallback<String> callback);
}
