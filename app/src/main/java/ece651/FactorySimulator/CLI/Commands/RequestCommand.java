package ece651.FactorySimulator.CLI.Commands;

import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Buildings.BuildingType;
import ece651.FactorySimulator.Buildings.Factory;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Recipes.Recipe;
import ece651.FactorySimulator.Requests.UserRequest;
import ece651.FactorySimulator.Utils;

public class RequestCommand implements ICLICommand {
    @Override
    public String getKeyword() {
        return "request";
    }

    @Override
    public boolean execute(String[] args, FactorySimulationData data) {
        if(args.length != 3
                || !Utils.isAt(args, 1, "from")
                || !(Utils.isStringLiteral(args[0]) && Utils.isStringLiteral(args[2]))
        ) {
            throw new IllegalArgumentException("Syntax error: request '<item>' from '<building>'");
        }

        String recipeName = Utils.removeStringLiteral(args[0]);

        String buildingName = Utils.removeStringLiteral(args[2]);
        Building building = data.getExactBuilding(buildingName); // propagates exception if not found
        if (!building.isFactory()) throw new IllegalArgumentException("Building " + buildingName + " is a mine, not a factory");

        // Check if the building can handle the corresponding recipe
        BuildingType buildingType = data.getExactType(((Factory)building).getTypeName());
        if(!buildingType.hasRecipe(recipeName)) {
            throw new IllegalArgumentException("Building " + buildingName + " cannot handle recipe " + recipeName);
        }

        // Add the request to the building and start dispatching
        Recipe recipe = data.getExactRecipe(recipeName);
        UserRequest request = new UserRequest(recipeName, buildingName, recipe.getLatency(), data);
        data.addUserRequestToPendingList(request);

        return false;
    }
}
