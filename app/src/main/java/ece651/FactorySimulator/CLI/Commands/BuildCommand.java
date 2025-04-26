package ece651.FactorySimulator.CLI.Commands;

import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Networking.DTOs.BuildDTO;
import ece651.FactorySimulator.Networking.DTOs.CoordinateDTO;
import ece651.FactorySimulator.Networking.NetworkClient;
import ece651.FactorySimulator.Networking.SimulationResponseCallback;
import ece651.FactorySimulator.Utils;


public class BuildCommand implements ISimulationCLICommand {
    /**
     * Get the keyword of the command
     *
     * @return the keyword of the command
     */
    @Override
    public String getKeyword() {
        return "build";
    }

    /**
     * Execute the command
     *
     * @param args is the user input arguments of the command, split by one or more spaces
     * @return true if the CLI should check for simulation finish (and exit if so) after this command
     */
    @Override
    public void execute(String[] args, NetworkClient client, long progressID, SimulationResponseCallback callback) {
        if (args.length != 4 
                || !Utils.isStringLiteral(args[0])
                || !Utils.isStringLiteral(args[1])
                || !Utils.isAt(args, 2, "at")
                || !Utils.isStringLiteral(args[3])) {
            throw new IllegalArgumentException("Syntax error: build '<name>' '<type>' at '<coordinate>'");
        }

        String buildingName = Utils.removeStringLiteral(args[0]);
        String buildingType = Utils.removeStringLiteral(args[1]);
        String coordinateString = Utils.removeStringLiteral(args[3]);
        Coordinate coordinate = Coordinate.fromString(coordinateString);
        CoordinateDTO coordinateDTO = new CoordinateDTO(coordinate);

        client.build(progressID, new BuildDTO(buildingName, buildingType, coordinateDTO), callback);
    }
}
