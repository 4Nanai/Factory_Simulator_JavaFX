package ece651.FactorySimulator.CLI.Commands;

import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Utils;

public class RenameCommand implements ICLICommand {
    /**
     * Get the keyword of the command
     *
     * @return the keyword of the command
     */
    @Override
    public String getKeyword() {
        return "rename";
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
            throw new IllegalArgumentException("Syntax error: rename '<old_name>' to '<new_name>'");
        }

        String oldName = Utils.removeStringLiteral(args[1]);
        String newName = Utils.removeStringLiteral(args[2]);

        // check if building exists
        Building toRename = data.getBuildingMap().get(oldName);
        if (toRename == null) {
            throw new IllegalArgumentException("Building '" + oldName + "' does not exist");
        }

        // check if the new name is occupied
        if (data.getBuildingMap().containsKey(newName)) {
            throw new IllegalArgumentException("Building name '" + newName + "' already exists");
        }

        data.getBuildingMap().remove(oldName);
        toRename.setName(newName);
        data.getBuildingMap().put(newName, toRename);
        return false;
    }
}
