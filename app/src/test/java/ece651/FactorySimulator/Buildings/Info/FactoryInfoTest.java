package ece651.FactorySimulator.Buildings.Info;

import ece651.FactorySimulator.Types.Info.FactoryInfo;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FactoryInfoTest {

    @Test
    void testEquals() {
        FactoryInfo factory1 = new FactoryInfo();
        FactoryInfo factory2 = new FactoryInfo();
        FactoryInfo factory3 = new FactoryInfo();
        factory3.getRecipes().add("Recipe1");

        // Reflexive
        assertEquals(factory1, factory1);

        // Symmetric
        assertEquals(factory1, factory2);
        assertEquals(factory2, factory1);

        // Transitive
        assertEquals(factory1, factory2);
        assertNotEquals(factory2, factory3);
        assertNotEquals(factory1, factory3);

        // Null comparison
        assertNotEquals(factory1, null);

        // Different class comparison
        assertNotEquals(factory1, new Object());
    }

    @Test
    void testHashCode() {
        FactoryInfo factory1 = new FactoryInfo();
        FactoryInfo factory2 = new FactoryInfo();
        FactoryInfo factory3 = new FactoryInfo();
        factory3.getRecipes().add("Recipe1");

        // Equal objects should have the same hash code
        assertEquals(factory1.hashCode(), factory2.hashCode());

        // Unequal objects should have different hash codes
        assertNotEquals(factory1.hashCode(), factory3.hashCode());
    }
}