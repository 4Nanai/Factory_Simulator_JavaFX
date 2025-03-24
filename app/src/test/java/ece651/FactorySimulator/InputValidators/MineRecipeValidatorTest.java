package ece651.FactorySimulator.InputValidators;

import ece651.FactorySimulator.FactorySimulationData;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static ece651.FactorySimulator.InputValidators.BuildingTypeValidatorTest.buildMap;

class MineRecipeValidatorTest {

    @Test
    void checkMyRule() throws IOException {
        FactorySimulationData invalidType = buildMap("src/test/resources/ValidatorJsonFiles/doors1_mine_with_ingredients.json");
        MineRecipeValidator mrv = new MineRecipeValidator(null);

        assertEquals("Error: The Recipe door used by Mine W must have no ingredients, but it has: [wood, handle, hinge]", mrv.checkMyRule(invalidType));
        FactorySimulationData validType = buildMap("src/test/resources/doors1.json");
        assertNull(mrv.checkMyRule(validType));

    }
}