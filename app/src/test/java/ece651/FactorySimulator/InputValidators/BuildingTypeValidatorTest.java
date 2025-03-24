package ece651.FactorySimulator.InputValidators;

import ece651.FactorySimulator.Builders.DataBuilder;
import ece651.FactorySimulator.Builders.TypeBuilder;
import ece651.FactorySimulator.FactorySimulationData;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static ece651.FactorySimulator.FactorySimulationDataTest.loadJsonToData;

import static org.junit.jupiter.api.Assertions.*;

class BuildingTypeValidatorTest {

    @Test
    void checkMyRule() throws IOException {
        FactorySimulationData invalidBuilding = buildMap("src/test/resources/ValidatorJsonFiles/doors1_type_not_defined.json");
        BuildingTypeValidator btv = new BuildingTypeValidator(null);
        assertEquals("Error: The type NoSuchType of building Ha is not defined", btv.checkMyRule(invalidBuilding));
        FactorySimulationData validBuilding = buildMap("src/test/resources/doors1.json");
        assertNull(btv.checkMyRule(validBuilding));
    }

    public static FactorySimulationData buildMap(String fileName) throws IOException {
        FactorySimulationData data = loadJsonToData(fileName);
        DataBuilder db = new DataBuilder(data);
        db.build();
        return data;
    }
}