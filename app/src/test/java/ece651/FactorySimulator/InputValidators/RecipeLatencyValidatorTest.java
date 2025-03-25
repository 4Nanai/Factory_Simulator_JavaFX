package ece651.FactorySimulator.InputValidators;

import ece651.FactorySimulator.FactorySimulationData;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static ece651.FactorySimulator.FactorySimulationDataTest.loadJsonToData;
import static org.junit.jupiter.api.Assertions.*;

class RecipeLatencyValidatorTest {

    @Test
    void checkMyRule() throws IOException {
        FactorySimulationData invalidRecipe = loadJsonToData("src/test/resources/ValidatorJsonFiles/doors1_invalid_latency.json");
        RecipeLatencyValidator r = new RecipeLatencyValidator(null);
        assertEquals("Error: The latency for recipe \"hinge\" must be at least 1 and not more than Integer.MAX_VALUE, but was: 0",
                r.checkMyRule(invalidRecipe));
        FactorySimulationData validRecipe = loadJsonToData("src/test/resources/doors1.json");
        assertNull(r.checkMyRule(validRecipe));
    }
}