package ece651.FactorySimulator.InputValidators;

import ece651.FactorySimulator.FactorySimulationData;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static ece651.FactorySimulator.InputValidators.BuildingTypeValidatorTest.buildMap;
import static org.junit.jupiter.api.Assertions.*;

class RecipeIngredientCircularDependencyValidatorTest {
    @Test
    void checkCircularDependency() throws IOException {
        FactorySimulationData invalidRecipe = buildMap("src/test/resources/ValidatorJsonFiles/doors1_invalid_circular_dependency.json");
        RecipeIngredientCircularDependencyValidator ricdv = new RecipeIngredientCircularDependencyValidator(null);
        assertEquals("Error: the following ingredient path forms a circular dependency: handle - hinge - handle", ricdv.checkMyRule(invalidRecipe));
        FactorySimulationData validRecipe = buildMap("src/test/resources/doors1.json");
        assertNull(ricdv.checkMyRule(validRecipe));
    }

    @Test
    void checkValidCircularDependency() throws IOException {
        FactorySimulationData validRecipe = buildMap("src/test/resources/ValidatorJsonFiles/doors1_valid_circular_dependency.json");
        InputValidator inputValidator = InputValidator.buildChain();
        assertNull(inputValidator.checkMyRule(validRecipe));
    }
}
