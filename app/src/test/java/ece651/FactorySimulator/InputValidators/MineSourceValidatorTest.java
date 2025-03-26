package ece651.FactorySimulator.InputValidators;

import ece651.FactorySimulator.FactorySimulationData;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static ece651.FactorySimulator.FactorySimulationDataTest.loadJsonToData;

import static org.junit.jupiter.api.Assertions.*;

class MineSourceValidatorTest {

    @Test
    void checkMyRule() throws IOException {
        FactorySimulationData invalidBuilding = loadJsonToData("src/test/resources/ValidatorJsonFiles/doors1_invalid_building.json");
        FactorySimulationData validBuilding = loadJsonToData("src/test/resources/doors1.json");
        MineSourceValidator msv = new MineSourceValidator(null);
        assertEquals("Error: The mine M is not supposed to have any source, but it has: [someSourcesThatMineShouldNotHave]", msv.checkMyRule(invalidBuilding));
        assertNull(msv.checkMyRule(validBuilding));
    }
}