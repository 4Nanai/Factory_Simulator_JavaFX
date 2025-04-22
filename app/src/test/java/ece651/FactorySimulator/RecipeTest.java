package ece651.FactorySimulator;

import ece651.FactorySimulator.Recipes.ProcessedRecipe;
import ece651.FactorySimulator.Recipes.RawRecipe;
import ece651.FactorySimulator.Recipes.Recipe;
import ece651.FactorySimulator.Builders.RecipeBuilder;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;

public class RecipeTest {

    @Test
    void testReconstructRecipe() throws IOException {
        FactorySimulationData data = FactorySimulationData.loadJsonToData("src/test/resources/doors1.json");
        RecipeBuilder rb = new RecipeBuilder(data);
        rb.build();
        List<Recipe> allRecipes = data.getRecipes();
        assertEquals(5, allRecipes.size());
        testRecipesUsingDoors1(allRecipes);
        allRecipes.get(0).getIngredientsMap();
    }

    public static void testRecipesUsingDoors1(List<Recipe> allRecipes) {
        for (Recipe recipe: allRecipes) {
            if (Objects.equals(recipe.getOutput(), "door")) {
                assertEquals(ProcessedRecipe.class, recipe.getClass());
            }
            if (Objects.equals(recipe.getOutput(), "handle")) {
                assertEquals(ProcessedRecipe.class, recipe.getClass());
            }
            if (Objects.equals(recipe.getOutput(), "hinge")) {
                assertEquals(ProcessedRecipe.class, recipe.getClass());
            }
            if (Objects.equals(recipe.getOutput(), "wood")) {
                assertEquals(RawRecipe.class, recipe.getClass());
            }
            if (Objects.equals(recipe.getOutput(), "metal")) {
                assertEquals(RawRecipe.class, recipe.getClass());
            }
        }
    }

    @Test
    void testHashCode() {
        Recipe recipe1 = new Recipe();
        Recipe recipe2 = new Recipe();
        Object obj = new Object();
        assertEquals(recipe1, recipe2);
        assertEquals(recipe1.hashCode(), recipe2.hashCode());
        assertNotEquals(recipe1, obj);
    }
}