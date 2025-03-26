package ece651.FactorySimulator.InputValidators;

import ece651.FactorySimulator.Builders.BuildingBuilder;
import ece651.FactorySimulator.Events.EventQueue;
import ece651.FactorySimulator.FactorySimulationData;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static ece651.FactorySimulator.InputValidators.BuildingTypeValidatorTest.buildMap;
import static org.junit.jupiter.api.Assertions.*;

class SourceBuildingValidatorTest {

    @Test
    void checkMyRule() throws IOException {
        FactorySimulationData invalidBuilding = buildMap("src/test/resources/ValidatorJsonFiles/doors1_invalid_building.json");
        SourceBuildingValidator sbv = new SourceBuildingValidator(null);
        assertEquals("Error: The source NonExistedSource is not defined in the buildings section", sbv.checkMyRule(invalidBuilding));

        FactorySimulationData validBuilding = buildMap("src/test/resources/doors1.json");
        assertNull(sbv.checkMyRule(validBuilding));
    }
}