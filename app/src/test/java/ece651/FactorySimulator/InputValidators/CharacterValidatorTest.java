package ece651.FactorySimulator.InputValidators;

import ece651.FactorySimulator.FactorySimulationData;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class CharacterValidatorTest {
    @Test
    void checkMyRuleTest() throws IOException {
        FactorySimulationData invalidBuilding = FactorySimulationData.loadJsonToData("src/test/resources/ValidatorJsonFiles/doors1_invalid_building.json");
        FactorySimulationData invalidType = FactorySimulationData.loadJsonToData("src/test/resources/ValidatorJsonFiles/doors1_invalid_type_name.json");
        FactorySimulationData invalidRecipe = FactorySimulationData.loadJsonToData("src/test/resources/ValidatorJsonFiles/doors1_invalid_recipe_name.json");
        FactorySimulationData validRecipe = FactorySimulationData.loadJsonToData("src/test/resources/doors1.json");
        InputValidator iv = new CharacterValidator(null);
        assertEquals("Error: Invalid character ' found in Building: D'", iv.checkMyRule(invalidBuilding));
        assertEquals("Error: Invalid character ' found in Type: han'dle", iv.checkMyRule(invalidType));
        assertEquals("Error: Invalid character ' found in Recipe: 'metal", iv.checkMyRule(invalidRecipe));
        assertNull(iv.checkMyRule(validRecipe));
    }
}