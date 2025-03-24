package ece651.FactorySimulator.InputValidators;

import ece651.FactorySimulator.Builders.BuildingBuilder;
import ece651.FactorySimulator.Events.EventQueue;
import ece651.FactorySimulator.FactorySimulationData;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class SourceBuildingValidatorTest {

    @Test
    void checkMyRule() throws IOException {
        FactorySimulationData invalidBuilding = FactorySimulationData.loadJsonToData("src/test/resources/ValidatorJsonFiles/doors1_invalid_building.json");
        FactorySimulationData validBuilding = FactorySimulationData.loadJsonToData("src/test/resources/doors1.json");

        SourceBuildingValidator sbv = new SourceBuildingValidator(null);
        BuildingBuilder bb = new BuildingBuilder(invalidBuilding, new EventQueue());
        bb.build();
        assertEquals("Error: The source NonExistedSource is not defined in the buildings section", sbv.checkMyRule(invalidBuilding));
        bb = new BuildingBuilder(validBuilding, new EventQueue());
        bb.build();
        assertNull(sbv.checkMyRule(validBuilding));
    }
}