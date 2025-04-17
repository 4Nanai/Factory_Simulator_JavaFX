package ece651.FactorySimulator.CLI.Commands;

import ece651.FactorySimulator.Board.Algorithm.AStarPathfinder;
import ece651.FactorySimulator.Board.Path.Path;
import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Utils;

public class AutoRouteCommand implements ICLICommand {
    /**
     * Get the keyword of the command
     *
     * @return the keyword of the command
     */
    @Override
    public String getKeyword() {
        return "autoroute";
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
        if (args.length != 3
                || !Utils.isStringLiteral(args[0])
                || !Utils.isAt(args, 1, "to")
                || !Utils.isStringLiteral(args[2])) {
            throw new IllegalArgumentException("Syntax error: autoroute '<source_building>' to '<target_building>'");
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

        // Create path using A* algorithm
        AStarPathfinder pathfinder = new AStarPathfinder(data.getSimulationBoard());
        Path path;
        try {
            path = pathfinder.astar(sourceBuilding.getCoordinate(), targetBuilding.getCoordinate());
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to find path: " + e.getMessage());
        }

        // Add path to board
        path.addToBoard(data.getSimulationBoard());

        return false;
    }
}
