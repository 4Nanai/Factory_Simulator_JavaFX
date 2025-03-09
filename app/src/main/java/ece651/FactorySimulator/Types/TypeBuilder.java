package ece651.FactorySimulator.Types;

import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Recipes.Recipe;

import java.util.List;

public class TypeBuilder {

    /**
     * Builds the types by associating them with their corresponding recipes.
     * build method should be called after Recipe is reconstructed and before Building is reconstructed.
     *
     * @param data the FactorySimulationData containing the list of types and recipes
     * @throws IllegalArgumentException if a recipe name in a type is not found in the list of recipes
     */
    public static void build(FactorySimulationData data) {
        List<Type> allTypes = data.getTypes();
        for (Type type : allTypes) {
            List<String> recipesName = type.getRecipesName();
            List<Recipe> recipes = data.getRecipes();
            for (String recipeName : recipesName) {
                Recipe recipe = recipes.stream().filter(r -> r.getOutput().equals(recipeName)).findFirst().orElse(null);
                if (recipe == null) {
                    throw new IllegalArgumentException("Recipe not found: " + recipeName);
                }
                type.getRecipes().add(recipe);
            }
        }
    }
}