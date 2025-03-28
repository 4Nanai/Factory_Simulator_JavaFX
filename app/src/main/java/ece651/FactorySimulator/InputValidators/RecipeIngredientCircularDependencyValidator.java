package ece651.FactorySimulator.InputValidators;

import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Recipes.Recipe;

import java.util.List;
import java.util.ArrayList;
import java.util.Set;
import java.util.HashSet;

public class RecipeIngredientCircularDependencyValidator extends InputValidator {

    /**
     * Constructs an {@code InputValidator} with the specified next validator in the chain.
     *
     * @param next the next validator in the chain; may be {@code null} if this is the last validator.
     */
    public RecipeIngredientCircularDependencyValidator(InputValidator next) {
        super(next);
    }

    private String hasCycleWithPath(FactorySimulationData data, String recipeName, Set<String> visiting, Set<String> visited,
                                    List<String> currentPath) {
        visiting.add(recipeName);
        currentPath.add(recipeName);

        Recipe recipe = data.getExactRecipe(recipeName);
        if (recipe != null) {
            for (String ingredient : recipe.getIngredients()) {
                if (visiting.contains(ingredient)) {
                    int startIndex = currentPath.indexOf(ingredient);
                    List<String> cycle = new ArrayList<>(currentPath.subList(startIndex, currentPath.size()));
                    cycle.add(ingredient); // Complete the cycle
                    return String.join(" - ", cycle);
                }

                if (!visited.contains(ingredient) && data.getRecipeMap().containsKey(ingredient)) {
                    String cycle = hasCycleWithPath(data, ingredient, visiting, visited, currentPath);
                    if (cycle != null) {
                        return cycle;
                    }
                }
            }
        }

        visiting.remove(recipeName);
        currentPath.remove(currentPath.size() - 1);
        visited.add(recipeName);
        return null;
    }

    @Override
    protected String checkMyRule(FactorySimulationData data) {
        for (String recipeName : data.getRecipeMap().keySet()) {
            Set<String> visiting = new HashSet<>();
            Set<String> visited = new HashSet<>();

            String cycle = hasCycleWithPath(data, recipeName, visiting, visited, new ArrayList<>());
            if(cycle != null) {
                return "Error: the following ingredient path forms a circular dependency: " + cycle;
            }
        }
        return null;
    }
}
