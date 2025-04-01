package ece651.FactorySimulator.InputValidators;

import ece651.FactorySimulator.Events.EventQueue;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.TestUtility;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class BuildingCoordinateIntegrityValidatorTest {
    @Test
    void testValid() throws IOException {
        FactorySimulationData data = TestUtility.getBuiltData("src/test/resources/ValidatorJsonFiles/doors2_full_coord.json", new EventQueue());
        BuildingCoordinateIntegrityValidator validator = new BuildingCoordinateIntegrityValidator(null);
        assertNull(validator.checkMyRule(data));
    }

    @Test
    void testInvalid() throws IOException {
        FactorySimulationData data = TestUtility.getBuiltData("src/test/resources/ValidatorJsonFiles/doors2_incomplete_coord.json", new EventQueue());
        BuildingCoordinateIntegrityValidator validator = new BuildingCoordinateIntegrityValidator(null);
        assertEquals("Building Hw1 has incomplete coordinate information", validator.checkMyRule(data));
    }
}
