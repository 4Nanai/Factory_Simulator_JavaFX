package ece651.FactorySimulator.CLI.Commands;

import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Buildings.BuildingType;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Utils;


public class BuildCommand implements ICLICommand {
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
     * @param data is the FactorySimulationData object
     * @return true if the CLI should check for simulation finish (and exit if so) after this command
     */
    @Override
    public boolean execute(String[] args, FactorySimulationData data) {
        if (args.length != 4 
                || !Utils.isStringLiteral(args[0])
                || !Utils.isStringLiteral(args[1]) 
                || !Utils.isAt(args, 2, "at")) {
            throw new IllegalArgumentException("Syntax error: build '<name>' '<type>' at <coordinate>");
        }

        String buildingName = Utils.removeStringLiteral(args[0]);
        String buildingType = Utils.removeStringLiteral(args[1]);

        if (data.getBuildingMap().containsKey(buildingName)) {
            throw new IllegalArgumentException("The building name " + buildingName + " already exists");
        }
        
        // Check if building type exists
        if (!data.getBuildingTypes().containsKey(buildingType)) {
            throw new IllegalArgumentException("Building type '" + buildingType + "' does not exist");
        }

        // Parse coordinate
        Coordinate coordinate;
        try {
            coordinate = Coordinate.fromString(args[3]);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid coordinate format: " + args[3] + ". Expected format: (row, column)");
        }

        // Check if coordinate is valid
        if (!coordinate.isValid()) {
            throw new IllegalArgumentException("Invalid coordinate: " + coordinate);
        }

        // Check if coordinate is already occupied
        if (data.getSimulationBoard().getPlaceableAt(coordinate) != null) {
            throw new IllegalArgumentException("Coordinate " + coordinate + " is already occupied");
        }

        // Create building
        BuildingType type = data.getBuildingTypes().get(buildingType);
        Building building = data.getBuildingFactory().create(buildingName, type, coordinate, data);
        building.addToBoard(data.getSimulationBoard());

        return false;
    }
}
