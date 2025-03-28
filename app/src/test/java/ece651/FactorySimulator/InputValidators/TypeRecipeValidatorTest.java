package ece651.FactorySimulator.InputValidators;

import ece651.FactorySimulator.FactorySimulationData;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static ece651.FactorySimulator.InputValidators.BuildingTypeValidatorTest.buildMap;

class TypeRecipeValidatorTest {

    @Test
    void checkMyRule() throws IOException {
        FactorySimulationData invalidType = buildMap("src/test/resources/ValidatorJsonFiles/doors1_recipe_not_defined.json");
        TypeRecipeValidator tpv = new TypeRecipeValidator(null);
        assertEquals("Error: The Recipe NoHandle specified in Type type \"han'dle\" : [NoHandle] is not defined in Recipe section", tpv.checkMyRule(invalidType));
        FactorySimulationData validType = buildMap("src/test/resources/doors1.json");
        assertNull(tpv.checkMyRule(validType));
    }
}