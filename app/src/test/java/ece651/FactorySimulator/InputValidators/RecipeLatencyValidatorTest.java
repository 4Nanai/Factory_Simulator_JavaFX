package ece651.FactorySimulator.InputValidators;

import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.TestUtility;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class RecipeLatencyValidatorTest {

    @Test
    void checkMyRule() throws IOException {
        FactorySimulationData invalidRecipe = FactorySimulationData.loadJsonToData("src/test/resources/ValidatorJsonFiles/doors1_invalid_latency.json");
        RecipeLatencyValidator r = new RecipeLatencyValidator(null);
        assertEquals("Error: The latency for recipe \"hinge\" must be at least 1 and not more than Integer.MAX_VALUE, but was: 0",
                r.checkMyRule(invalidRecipe));
        FactorySimulationData validRecipe = FactorySimulationData.loadJsonToData(TestUtility.doors1);
        assertNull(r.checkMyRule(validRecipe));
    }
}