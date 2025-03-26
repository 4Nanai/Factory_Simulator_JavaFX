package ece651.FactorySimulator.InputValidators;

import ece651.FactorySimulator.FactorySimulationData;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static ece651.FactorySimulator.FactorySimulationDataTest.loadJsonToData;

class UniqueNameValidatorTest {
    @Test
    void duplicateRecipeNameTest() throws Exception {
        FactorySimulationData duplicateRecipeData = loadJsonToData("src/test/resources/ValidatorJsonFiles/dup_recipe.json");
        InputValidator validator = new UniqueNameValidator(null);
        assertEquals("Error: Duplicate recipe name found: door", validator.checkMyRule(duplicateRecipeData));
    }

    @Test
    void duplicateTypeNameTest() throws Exception {
        FactorySimulationData duplicateTypeData = loadJsonToData("src/test/resources/ValidatorJsonFiles/dup_type.json");
        InputValidator validator = new UniqueNameValidator(null);
        assertEquals("Error: Duplicate type name found: door", validator.checkMyRule(duplicateTypeData));
    }

    @Test
    void duplicateBuildingNameTest() throws Exception {
        FactorySimulationData duplicateBuildingData = loadJsonToData("src/test/resources/ValidatorJsonFiles/dup_building.json");
        InputValidator validator = new UniqueNameValidator(null);
        assertEquals("Error: Duplicate building name found: Factory1", validator.checkMyRule(duplicateBuildingData));
    }

    @Test
    void uniqueNamesTest() throws Exception {
        FactorySimulationData validData = loadJsonToData("src/test/resources/doors1.json");
        InputValidator validator = new UniqueNameValidator(null);
        assertNull(validator.checkMyRule(validData));
    }
}