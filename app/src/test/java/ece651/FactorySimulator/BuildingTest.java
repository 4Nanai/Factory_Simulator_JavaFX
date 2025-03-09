package ece651.FactorySimulator;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BuildingTest {

    @Test
    void testHashCode() {
        Building building1 = new Building();
        Building building2 = new Building();
        Object obj = new Object();
        assertEquals(building1, building2);
        assertEquals(building1.hashCode(), building2.hashCode());
        assertFalse(building1.equals(obj));
    }
}