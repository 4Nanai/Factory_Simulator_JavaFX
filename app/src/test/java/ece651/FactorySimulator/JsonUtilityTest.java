package ece651.FactorySimulator;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JsonUtilityTest {
    @Test
    void testInvalidSerialize() {
        String json = "{\"name\":}"; // invalid JSON
        assertNull(JsonUtility.serialize(json, FactorySimulationData.class));
    }

    @Test
    void testInvalidDeserialize() {
        Object invalidObject = new Object(); // invalid object
        assertNull(JsonUtility.deserialize(invalidObject));
    }
}