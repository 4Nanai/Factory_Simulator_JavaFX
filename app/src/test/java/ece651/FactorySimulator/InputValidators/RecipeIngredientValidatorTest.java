package ece651.FactorySimulator.InputValidators;

import ece651.FactorySimulator.FactorySimulationData;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static ece651.FactorySimulator.InputValidators.BuildingTypeValidatorTest.buildMap;

class RecipeIngredientValidatorTest {

    @Test
    void checkMyRule() throws IOException {
        FactorySimulationData invalidRecipe = buildMap("src/test/resources/ValidatorJsonFiles/doors1_invalid_recipe_name.json");
        RecipeIngredientValidator riv = new RecipeIngredientValidator(null);
        assertEquals("Error: The Ingredient metal specified in Recipe\"handle\" : [metal=1] is not defined in the recipes section", riv.checkMyRule(invalidRecipe));
        FactorySimulationData validRecipe = buildMap("src/test/resources/doors1.json");
        assertNull(riv.checkMyRule(validRecipe));
    }

    @Test
    void checkCircularDependency() throws IOException {
        FactorySimulationData invalidRecipe = buildMap("src/test/resources/ValidatorJsonFiles/doors1_circular_dependency.json");
        RecipeIngredientValidator riv = new RecipeIngredientValidator(null);
        assertEquals("Error: The Ingredient hinge specified in Recipe\"handle\" : [hinge=1] is not able to be produced by building \"Ha\"", riv.checkMyRule(invalidRecipe));
        FactorySimulationData validRecipe = buildMap("src/test/resources/doors1.json");
        assertNull(riv.checkMyRule(validRecipe));
    }
}