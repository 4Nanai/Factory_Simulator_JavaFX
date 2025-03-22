package ece651.FactorySimulator.CLI.Commands;

import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Recipes.Recipe;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class RequestCommand implements ICLICommand {
    @Override
    public String getKeyword() {
        return "request";
    }

    @Override
    public void execute(String[] args, FactorySimulationData data) {
        if(args.length != 3
                || !args[1].equals("from")
                || !(args[0].matches("'.+'") && args[2].matches("'.+'"))
        ) {
            throw new IllegalArgumentException("Syntax error: request '<item>' from <building>");
        }

        String itemName = args[0].substring(1, args[0].length() - 1);
        Recipe recipe = data.getExactRecipe(itemName); // throws exception if not found

        String buildingName = args[2].substring(1, args[2].length() - 1);
        Building building = data.getExactBuilding(buildingName); // throws exception if not found

        // TODO: Check if building can produce the item

        // TODO: Make building handle the request
    }
}
