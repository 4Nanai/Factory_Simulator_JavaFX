package ece651.FactorySimulator.InputValidators;

import ece651.FactorySimulator.FactorySimulationData;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static ece651.FactorySimulator.InputValidators.BuildingTypeValidatorTest.buildMap;

class FactoryIngredientAvailabilityValidatorTest {

    @Test
    void checkMyRule() throws IOException {
        //FactorySimulationData invalidFactory = buildMap("src/test/resources/doors1.json");

        FactorySimulationData invalidFactory = buildMap("src/test/resources/ValidatorJsonFiles/doors1_ingredient_not_available.json");
        FactoryIngredientAvailabilityValidator f = new FactoryIngredientAvailabilityValidator(null);
        assertEquals("Error: Factory CantMakeFactory requires ingredient wood for recipe SomethingCantBeMade, " +
                "but no source building can produce it.", f.checkMyRule(invalidFactory));
        FactorySimulationData validFactory = buildMap("src/test/resources/doors1.json");
        assertNull(f.checkMyRule(validFactory));
    }
}