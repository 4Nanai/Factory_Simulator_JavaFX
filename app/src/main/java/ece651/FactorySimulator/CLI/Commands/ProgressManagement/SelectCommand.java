package ece651.FactorySimulator.CLI.Commands.ProgressManagement;

import ece651.FactorySimulator.Networking.NetworkClient;
import ece651.FactorySimulator.Networking.SessionedResponseCallback;

public class SelectCommand implements IProgressManagementCLICommand<Long> {
    public String getKeyword() {
        return "select";
    }

    @Override
    public void execute(String[] args, NetworkClient client, SessionedResponseCallback<Long> callback) {
        if (args.length != 1) {
            throw new IllegalArgumentException("Syntax error: select <progress_name>");
        }

        String progressName = args[0];

        client.getGameProgressIDByName(progressName, callback);
    }
}
