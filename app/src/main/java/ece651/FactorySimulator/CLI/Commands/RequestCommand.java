package ece651.FactorySimulator.CLI.Commands;

import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Recipes.Recipe;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class RequestCommand implements ICLICommand {
    private final Pattern pattern = Pattern.compile("request '(?<item>.+)' from '(?<building>.+)'");

    @Override
    public String getKeyword() {
        return "request";
    }

    @Override
    public void execute(String line, FactorySimulationData state) {
        Matcher matcher = pattern.matcher(line);
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Syntax error: request '<item>' from '<building>'");
        }

        String itemName = matcher.group("item");
        Recipe recipe = state.getExactRecipe(itemName); // throws exception if not found

        String buildingName = matcher.group("building");
        Building building = state.getExactBuilding(buildingName); // throws exception if not found

        // TODO: Check if building can produce the item

        // TODO: Make building handle the request
    }
}
