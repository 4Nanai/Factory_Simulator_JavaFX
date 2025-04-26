package ece651.FactorySimulator.CLI.Commands.ProgressManagement;

import ece651.FactorySimulator.Networking.NetworkClient;
import ece651.FactorySimulator.Networking.SessionedResponseCallback;

public class DeleteCommand implements IProgressManagementCLICommand<String> {
    @Override
    public String getKeyword() {
        return "delete";
    }

    @Override
    public void execute(String[] args, NetworkClient client, SessionedResponseCallback<String> callback) {
        if (args.length != 1) {
            throw new IllegalArgumentException("Syntax error: delete <progress_name>");
        }

        String progressName = args[0];

        client.deleteGameProgress(progressName, callback);
    }
}
