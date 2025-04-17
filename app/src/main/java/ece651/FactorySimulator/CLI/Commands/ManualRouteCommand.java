package ece651.FactorySimulator.CLI.Commands;

import ece651.FactorySimulator.Board.Algorithm.AStarPathfinder;
import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Board.Path.Path;
import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Utils;

import java.util.ArrayList;
import java.util.List;

public class ManualRouteCommand implements ICLICommand {
    /**
     * Get the keyword of the command
     *
     * @return the keyword of the command
     */
    @Override
    public String getKeyword() {
        return "manualroute";
    }

    /**
     * Execute the command
     *
     * @param args is the user input arguments of the command, split by one or more spaces
     * @param data is the FactorySimulationData object
     * @return true if the CLI should check for simulation finish (and exit if so) after this command
     */
    @Override
    public boolean execute(String[] args, FactorySimulationData data) {
        // Format: manualroute '<source_building>' to '<target_building>' via <coord1> <coord2> ...
        if (args.length < 5
                || !Utils.isStringLiteral(args[0])
                || !Utils.isAt(args, 1, "to")
                || !Utils.isStringLiteral(args[2])
                || !Utils.isAt(args, 3, "via")) {
            throw new IllegalArgumentException("Syntax error: manualroute '<source_building>' to '<target_building>' via <coord1> <coord2> ...");
        }

        String sourceName = Utils.removeStringLiteral(args[0]);
        String targetName = Utils.removeStringLiteral(args[2]);

        // Check if buildings exist
        Building sourceBuilding = data.getBuildingMap().get(sourceName);
        if (sourceBuilding == null) {
            throw new IllegalArgumentException("Source building '" + sourceName + "' does not exist");
        }

        Building targetBuilding = data.getBuildingMap().get(targetName);
        if (targetBuilding == null) {
            throw new IllegalArgumentException("Target building '" + targetName + "' does not exist");
        }

        // Check if target building's unconnected sources include the source building
        if (!targetBuilding.findUnconnectedSource().contains(sourceName)) {
            throw new IllegalArgumentException("Building '" + targetName + "' cannot use '" + sourceName + "' as a source");
        }

        // Parse intermediary coordinates
        List<Coordinate> coordinates = new ArrayList<>();
        for (int i = 4; i < args.length; i++) {
            try {
                Coordinate coord = Coordinate.fromString(args[i]);
                if (!coord.isValid()) {
                    throw new IllegalArgumentException("Invalid coordinate: " + args[i]);
                }
                coordinates.add(coord);
            } catch (Exception e) {
                throw new IllegalArgumentException("Invalid coordinate format: " + args[i] + ". Expected format: (row, column)");
            }
        }

        // Create paths between each segment
        Coordinate startCoord = sourceBuilding.getCoordinate();
        AStarPathfinder pathfinder = new AStarPathfinder(data.getSimulationBoard());

        for (Coordinate c : coordinates) {
            try {
                Path path = pathfinder.astar(startCoord, c);
                path.addToBoard(data.getSimulationBoard());
                startCoord = c;
            } catch (Exception e) {
                throw new IllegalArgumentException("Failed to find path: " + e.getMessage());
            }
        }

        // Connect the last coordinate to the target building
        try {
            Path path = pathfinder.astar(startCoord, targetBuilding.getCoordinate());
            path.addToBoard(data.getSimulationBoard());
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to find path: " + e.getMessage());
        }
        return false;
    }
}
