package ece651.FactorySimulator;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RecipeTest {

    @Test
    void testHashCode() {
        Recipe recipe1 = new Recipe();
        Recipe recipe2 = new Recipe();
        Object obj = new Object();
        assertEquals(recipe1, recipe2);
        assertEquals(recipe1.hashCode(), recipe2.hashCode());
        assertFalse(recipe1.equals(obj));
    }
}