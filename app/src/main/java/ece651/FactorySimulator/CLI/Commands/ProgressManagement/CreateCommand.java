package ece651.FactorySimulator.CLI.Commands.ProgressManagement;

import ece651.FactorySimulator.Networking.DTOs.GameProgressCreateDTO;
import ece651.FactorySimulator.Networking.DTOs.GameProgressSummaryDTO;
import ece651.FactorySimulator.Networking.NetworkClient;
import ece651.FactorySimulator.Networking.SessionedResponseCallback;

public class CreateCommand implements IProgressManagementCLICommand<GameProgressSummaryDTO> {

    @Override
    public String getKeyword() {
        return "create";
    }

    @Override
    public void execute(String[] args, NetworkClient client, SessionedResponseCallback<GameProgressSummaryDTO> callback) {
        if (args.length != 2) {
            throw new IllegalArgumentException("Syntax error: create <progress_name> <init_json_name>");
        }

        String progressName = args[0];
        String initJsonName = args[1];

        client.createGameProgress(new GameProgressCreateDTO(progressName, initJsonName), callback);
    }
}
