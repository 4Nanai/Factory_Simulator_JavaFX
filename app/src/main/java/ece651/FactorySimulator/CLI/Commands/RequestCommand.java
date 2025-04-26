package ece651.FactorySimulator.CLI.Commands;

import ece651.FactorySimulator.Networking.DTOs.RequestDTO;
import ece651.FactorySimulator.Networking.NetworkClient;
import ece651.FactorySimulator.Networking.SimulationResponseCallback;
import ece651.FactorySimulator.Utils;

public class RequestCommand implements ISimulationCLICommand {
    @Override
    public String getKeyword() {
        return "request";
    }

    @Override
    public void execute(String[] args, NetworkClient client, long progressID, SimulationResponseCallback callback) {
        if(args.length != 3
                || !Utils.isAt(args, 1, "from")
                || !(Utils.isStringLiteral(args[0]) && Utils.isStringLiteral(args[2]))
        ) {
            throw new IllegalArgumentException("Syntax error: request '<item>' from '<building>'");
        }

        String recipeName = Utils.removeStringLiteral(args[0]);
        String buildingName = Utils.removeStringLiteral(args[2]);

        client.request(progressID, new RequestDTO(buildingName, recipeName), callback);
    }
}
