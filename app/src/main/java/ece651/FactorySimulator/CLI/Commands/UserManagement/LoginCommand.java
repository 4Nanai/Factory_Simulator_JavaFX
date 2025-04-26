package ece651.FactorySimulator.CLI.Commands.UserManagement;

import ece651.FactorySimulator.Networking.DTOs.UserLoginDTO;
import ece651.FactorySimulator.Networking.NetworkClient;
import ece651.FactorySimulator.Networking.ResponseCallback;

public class LoginCommand implements IUserManagementCLICommand {
    @Override
    public String getKeyword() {
        return "login";
    }

    @Override
    public void execute(String[] args, NetworkClient client, ResponseCallback<String> callback) {
        if (args.length != 2) {
            throw new IllegalArgumentException("Usage: login <username> <password>");
        }

        String username = args[0];
        String password = args[1];
        client.login(new UserLoginDTO(username, password), callback);
    }
}
