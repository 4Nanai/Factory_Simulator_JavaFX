package ece651.FactorySimulator.InputValidators;

import ece651.FactorySimulator.FactorySimulationData;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static ece651.FactorySimulator.InputValidators.BuildingTypeValidatorTest.buildMap;

class FactoryRecipeValidatorTest {
    @Test
    void checkMyRule() throws IOException {
        FactorySimulationData invalidType = buildMap("src/test/resources/ValidatorJsonFiles/doors1_invalid_type_name.json");
        FactoryRecipeValidator frv = new FactoryRecipeValidator(null);
        assertEquals("Error: The Recipe hinge doesn't have any input ingredient", frv.checkMyRule(invalidType));
        FactorySimulationData validType = buildMap("src/test/resources/doors1.json");
        assertNull(frv.checkMyRule(validType));
    }

}