package ece651.FactorySimulator;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JsonUtilityTest {
    @Test
    void testFromJson() {
        String json = "{\"name\":}"; // invalid JSON
        assertNull(JsonUtility.fromJson(json, FactorySimulationData.class));
    }
}