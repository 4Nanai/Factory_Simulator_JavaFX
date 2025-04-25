package ece651.FactorySimulator.CLI.Commands;

import ece651.FactorySimulator.Networking.DTOs.RoutingDTO;
import ece651.FactorySimulator.Networking.NetworkClient;
import ece651.FactorySimulator.Networking.SimulationResponseCallback;
import ece651.FactorySimulator.Utils;

public class RouteCommand implements ISimulationCLICommand {
    /**
     * Get the keyword of the command
     *
     * @return the keyword of the command
     */
    @Override
    public String getKeyword() {
        return "route";
    }

    @Override
    public void execute(String[] args, NetworkClient client, long progressID, SimulationResponseCallback callback) {
        if (args.length != 3
                || !Utils.isStringLiteral(args[0])
                || !Utils.isAt(args, 1, "to")
                || !Utils.isStringLiteral(args[2])) {
            throw new IllegalArgumentException("Syntax error: route '<source_building>' to '<target_building>'");
        }

        String sourceName = Utils.removeStringLiteral(args[0]);
        String targetName = Utils.removeStringLiteral(args[2]);

        client.route(progressID, new RoutingDTO(sourceName, targetName), callback);
    }
}
