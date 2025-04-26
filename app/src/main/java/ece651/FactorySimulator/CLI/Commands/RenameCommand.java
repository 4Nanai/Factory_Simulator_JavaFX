package ece651.FactorySimulator.CLI.Commands;

import ece651.FactorySimulator.Networking.DTOs.RenameDTO;
import ece651.FactorySimulator.Networking.NetworkClient;
import ece651.FactorySimulator.Networking.SimulationResponseCallback;
import ece651.FactorySimulator.Utils;

public class RenameCommand implements ISimulationCLICommand {
    /**
     * Get the keyword of the command
     *
     * @return the keyword of the command
     */
    @Override
    public String getKeyword() {
        return "rename";
    }

    @Override
    public void execute(String[] args, NetworkClient client, long progressID, SimulationResponseCallback callback) {
        if (args.length != 3
                || !Utils.isStringLiteral(args[0])
                || !Utils.isAt(args, 1, "to")
                || !Utils.isStringLiteral(args[2])) {
            throw new IllegalArgumentException("Syntax error: rename '<old_name>' to '<new_name>'");
        }

        String oldName = Utils.removeStringLiteral(args[1]);
        String newName = Utils.removeStringLiteral(args[2]);

        client.rename(progressID, new RenameDTO(oldName, newName), callback);
    }
}
