package ece651.FactorySimulator;

import ece651.FactorySimulator.Recipes.Recipe;
import ece651.FactorySimulator.Types.Type;
import ece651.FactorySimulator.Builders.TypeBuilder;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TypeTest {

    @Test
    void testReconstructType() throws IOException {
        FactorySimulationData data = FactorySimulationDataTest.getSimulationData("src/test/resources/doors1.json");
        List<Type> allTypes = data.getTypes();
        for (Type type : allTypes) {
            List<Recipe> allRecipe = type.getRecipes();
            assertTrue(allRecipe.isEmpty());
        }
        TypeBuilder tb = new TypeBuilder();
        tb.build(data);
        testTypesUsingDoors1(allTypes);
    }

    public static void testTypesUsingDoors1(List<Type> allTypes) {
        assertEquals(3, allTypes.size());
        for (Type type : allTypes) {
            List<Recipe> allRecipe = type.getRecipes();
            assertFalse(allRecipe.isEmpty());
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
        assertFalse(type1.equals(obj));
    }
}