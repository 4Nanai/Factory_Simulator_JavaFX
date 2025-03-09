package ece651.FactorySimulator;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TypeTest {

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