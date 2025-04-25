package ece651.FactorySimulator.CLI.Commands.ProgressManagement;

import ece651.FactorySimulator.Networking.NetworkClient;
import ece651.FactorySimulator.Networking.SessionedResponseCallback;

import java.util.List;

public class InitJsonNamesCommand implements IProgressManagementCLICommand<List<String>> {
    @Override
    public String getKeyword() {
        return "initjson";
    }

    @Override
    public void execute(String[] args, NetworkClient client, SessionedResponseCallback<List<String>> callback) {
        if (args.length != 0) {
            throw new IllegalArgumentException("Syntax error: finish (no arguments)");
        }

        client.getInitJsonNames(callback);
    }
}
