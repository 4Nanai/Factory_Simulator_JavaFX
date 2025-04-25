package ece651.FactorySimulator.CLI.Commands.ProgressManagement;

import ece651.FactorySimulator.Networking.DTOs.GameProgressSummaryDTO;
import ece651.FactorySimulator.Networking.NetworkClient;
import ece651.FactorySimulator.Networking.SessionedResponseCallback;

import java.util.List;

public class ListCommand implements IProgressManagementCLICommand<List<GameProgressSummaryDTO>> {
    @Override
    public String getKeyword() {
        return "list";
    }

    @Override
    public void execute(String[] args, NetworkClient client, SessionedResponseCallback<List<GameProgressSummaryDTO>> callback) {
        if (args.length != 0) {
            throw new IllegalArgumentException("Syntax error: list (no arguments)");
        }

        client.getGameProgresses(callback);
    }
}
