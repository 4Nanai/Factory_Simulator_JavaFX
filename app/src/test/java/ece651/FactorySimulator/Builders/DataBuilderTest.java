package ece651.FactorySimulator.Builders;

import ece651.FactorySimulator.*;
import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Buildings.BuildingTest;
import ece651.FactorySimulator.Recipes.Recipe;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

class DataBuilderTest {
    @Test
    void testBuild() throws IOException {
        FactorySimulationData data = FactorySimulationDataTest.loadJsonToData("src/test/resources/doors1.json");
        DataBuilder ab = new DataBuilder(data);
        ab.build();
        List<Building> buildings = data.getBuildings();
        List<Recipe> recipes = data.getRecipes();
        BuildingTest.testBuildingsUsingDoors1(buildings);
        RecipeTest.testRecipesUsingDoors1(recipes);
    }
}