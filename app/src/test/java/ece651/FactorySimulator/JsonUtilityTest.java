package ece651.FactorySimulator;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JsonUtilityTest {
    @Test
    void testInvalidDeserialize() {
        String json = "{\"name\":}"; // invalid JSON
        assertNull(JsonUtility.deserialize(json, FactorySimulationData.class));
    }

    @Test
    void testInvalidSerialize() {
        Object invalidObject = new Object(); // invalid object
        assertNull(JsonUtility.serialize(invalidObject));
    }
}