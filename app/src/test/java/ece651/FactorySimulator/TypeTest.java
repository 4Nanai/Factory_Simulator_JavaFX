package ece651.FactorySimulator;

import ece651.FactorySimulator.Buildings.BuildingType;
import ece651.FactorySimulator.Recipes.Recipe;
import ece651.FactorySimulator.Types.Type;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TypeTest {
    @Test
    void testToString() {
        List<String> recipesName = new ArrayList<>();
        recipesName.add("recipe1");
        recipesName.add("recipe2");
        Type type = new Type("TestType", recipesName);
        String expected = "type \"TestType\" : [recipe1, recipe2]";
        assertEquals(expected, type.toString());
    }

    @Test
    void testReconstructType() throws IOException {
        FactorySimulationData data = FactorySimulationData.loadJsonToData("src/test/resources/doors1.json");
        List<BuildingType> types = data.getTypes();
        List<Recipe> recipes = data.getRecipes();
        List<String> recipeName = new ArrayList<>();
        for (Recipe recipe : recipes) {
            recipeName.add(recipe.getOutput());
        }
        for (BuildingType type : types) {
            for (String recipe : type.getRecipesName()) {
                assertTrue(recipeName.contains(recipe));
            }
        }
    }

    @Test
    void testHashCode() {
        Type type1 = new Type();
        Type type2 = new Type();
        Object obj = new Object();
        assertEquals(type1, type2);
        assertEquals(type1.hashCode(), type2.hashCode());
        assertNotEquals(obj, type1);
        assertNotEquals(type1, obj);
    }
}