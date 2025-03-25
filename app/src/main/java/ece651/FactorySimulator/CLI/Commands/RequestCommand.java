package ece651.FactorySimulator.CLI.Commands;

import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Recipes.Recipe;
import ece651.FactorySimulator.Requests.UserRequest;
import ece651.FactorySimulator.Types.Type;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class RequestCommand implements ICLICommand {
    @Override
    public String getKeyword() {
        return "request";
    }

    @Override
    public boolean execute(String[] args, FactorySimulationData data) {
        if(args.length != 3
                || !args[1].equals("from")
                || !(args[0].matches("'.+'") && args[2].matches("'.+'"))
        ) {
            throw new IllegalArgumentException("Syntax error: request '<item>' from '<building>'");
        }

        String recipeName = args[0].substring(1, args[0].length() - 1);

        String buildingName = args[2].substring(1, args[2].length() - 1);
        Building building = data.getExactBuilding(buildingName); // propagates exception if not found

        // Check if the building can handle the corresponding recipe
        Type buildingType = data.getExactType(building.getTypeName());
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
