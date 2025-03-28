package ece651.FactorySimulator.InputValidators;


import ece651.FactorySimulator.FactorySimulationData;

import org.junit.jupiter.api.Test;

import java.io.IOException;

import static ece651.FactorySimulator.InputValidators.BuildingTypeValidatorTest.buildMap;

import static ece651.FactorySimulator.InputValidators.InputValidator.buildChain;
import static org.junit.jupiter.api.Assertions.*;

class AllValidatorsTest {
    @Test
    void checkMyRule() throws IOException {
        InputValidator chain = buildChain();
        FactorySimulationData data = buildMap("src/test/resources/doors1.json");
        //FactorySimulationData data = buildMap("src/test/resources/ValidatorJsonFiles/doors1_invalid_building.json");
        String msg = chain.validateInput(data);
        //assertEquals("Error: The recipe SomethingCantBeMade specified in Type type \"ICantMakeThis\" : [SomethingCantBeMade] is not defined in Types section", msg);
        assertNull(msg);
        FactorySimulationData data1 = buildMap("src/test/resources/ValidatorJsonFiles/dup_recipe.json");
        assertEquals("Error: The Ingredient wood specified in Recipe\"door\" : [wood=1] is not defined in the recipes section", chain.validateInput(data1));
    }

    @Test
    void checkRecipeSingleQuote() throws IOException {
        InputValidator chain = buildChain();
        FactorySimulationData data = buildMap("src/test/resources/ValidatorJsonFiles/1_3_recipe_single_quote.json");
        String msg = chain.validateInput(data);
        assertEquals("Error: Invalid character ' found in Recipe: 'door", msg);
    }

    @Test
    void checkTypeSingleQuote() throws IOException {
        InputValidator chain = buildChain();
        FactorySimulationData data = buildMap("src/test/resources/ValidatorJsonFiles/1_2_type_single_quote.json");
        String msg = chain.validateInput(data);
        assertEquals("Error: Invalid character ' found in Type: d'o'o'r'", msg);
    }

    @Test
    void checkLackOfSourceFactory() throws IOException {
        InputValidator chain = buildChain();
        FactorySimulationData data = buildMap("src/test/resources/ValidatorJsonFiles/doors1_lack_of_source_factory.json");
        String msg = chain.validateInput(data);
        assertEquals("Error: Factory Ha requires ingredient hinge for recipe handle, but no source building can produce it.", msg);
    }
}