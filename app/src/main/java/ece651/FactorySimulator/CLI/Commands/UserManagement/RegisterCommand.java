package ece651.FactorySimulator.CLI.Commands.UserManagement;

import ece651.FactorySimulator.Networking.DTOs.UserRegistrationDTO;
import ece651.FactorySimulator.Networking.NetworkClient;
import ece651.FactorySimulator.Networking.ResponseCallback;

public class RegisterCommand implements IUserManagementCLICommand {
    @Override
    public String getKeyword() {
        return "register";
    }

    @Override
    public void execute(String[] args, NetworkClient client, ResponseCallback<String> callback) {
        if (args.length != 2) {
            throw new IllegalArgumentException("Usage: register <username> <password>");
        }

        String username = args[0];
        String password = args[1];
        client.register(new UserRegistrationDTO(username, password), callback);
    }
}
