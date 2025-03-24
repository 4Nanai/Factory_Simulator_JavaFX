package ece651.FactorySimulator.InputValidators;

import ece651.FactorySimulator.Builders.TypeBuilder;
import ece651.FactorySimulator.FactorySimulationData;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static ece651.FactorySimulator.FactorySimulationDataTest.loadJsonToData;

import static org.junit.jupiter.api.Assertions.*;

class BuildingTypeValidatorTest {

    @Test
    void checkMyRule() throws IOException {
        FactorySimulationData invalidBuilding = loadJsonToData("src/test/resources/ValidatorJsonFiles/doors1_type_not_defined.json");
        FactorySimulationData validBuilding = loadJsonToData("src/test/resources/doors1.json");
        BuildingTypeValidator btv = new BuildingTypeValidator(null);
        TypeBuilder tb = new TypeBuilder(invalidBuilding);
        tb.build();
        tb = new TypeBuilder(validBuilding);
        tb.build();
        assertEquals("Error: The type NoSuchType of building Ha is not defined", btv.checkMyRule(invalidBuilding));
        assertNull(btv.checkMyRule(validBuilding));
    }
}