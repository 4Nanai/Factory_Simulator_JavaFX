package ece651.FactorySimulator.InputValidators;

import ece651.FactorySimulator.Builders.BuildingBuilder;
import ece651.FactorySimulator.FactorySimulationData;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static ece651.FactorySimulator.FactorySimulationDataTest.loadJsonToData;
import static org.junit.jupiter.api.Assertions.*;

class SourceBuildingValidatorTest {

    @Test
    void checkMyRule() throws IOException {
        FactorySimulationData invalidBuilding = loadJsonToData("src/test/resources/ValidatorJsonFiles/doors1_invalid_building.json");
        FactorySimulationData validBuilding = loadJsonToData("src/test/resources/doors1.json");

        SourceBuildingValidator sbv = new SourceBuildingValidator(null);
        BuildingBuilder bb = new BuildingBuilder(invalidBuilding);
        bb.build();
        assertEquals("Error: The source NonExistedSourceis not defined in the buildings section", sbv.checkMyRule(invalidBuilding));
        bb = new BuildingBuilder(validBuilding);
        bb.build();
        assertNull(sbv.checkMyRule(validBuilding));
    }
}