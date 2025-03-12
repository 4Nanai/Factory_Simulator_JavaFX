package ece651.FactorySimulator.Builders;

import ece651.FactorySimulator.*;
import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Recipes.Recipe;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

class AbstractBuilderTest {
    @Test
    void testBuild() throws IOException {
        FactorySimulationData data = FactorySimulationDataTest.getSimulationData("src/test/resources/doors1.json");
        AbstractBuilder ab = new AbstractBuilder(data);
        ab.build();
        List<Building> buildings = data.getBuildings();
        List<Recipe> recipes = data.getRecipes();
        BuildingTest.testBuildingsUsingDoors1(buildings);
        RecipeTest.testRecipesUsingDoors1(recipes);
    }
}