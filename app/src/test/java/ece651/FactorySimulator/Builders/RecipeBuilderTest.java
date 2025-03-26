package ece651.FactorySimulator.Builders;

import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.FactorySimulationDataTest;
import ece651.FactorySimulator.Recipes.RawRecipe;
import ece651.FactorySimulator.Recipes.Recipe;
import ece651.FactorySimulator.TestUtility;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecipeBuilderTest {

    @Test
    void testBuild() throws IOException {
        FactorySimulationData data = FactorySimulationData.loadJsonToData(TestUtility.doors1);
        Recipe originalRecipe = data.getRecipes().get(0);
        DataBuilder db = new DataBuilder(data);
        db.build();
        Recipe currentRecipe = data.getRecipes().get(0);
        assertEquals(originalRecipe.getOutput(), currentRecipe.getOutput());

        for (Recipe recipe : data.getRecipes()) {
            if (recipe instanceof RawRecipe) {
                assertTrue(recipe.isRaw());
            } else {
                assertTrue(recipe.isProcessed());
            }
        }
    }
}