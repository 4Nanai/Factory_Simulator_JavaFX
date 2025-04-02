package ece651.FactorySimulator.InputValidators;

import ece651.FactorySimulator.Events.EventQueue;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.TestUtility;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class BuildingOverlapValidatorTest {
    @Test
    void testValid() throws IOException {
        BuildingOverlapValidator validator = new BuildingOverlapValidator(null);

        FactorySimulationData data = TestUtility.getBuiltData("src/test/resources/ValidatorJsonFiles/doors2_full_coord.json", new EventQueue());
        assertNull(validator.checkMyRule(data));

        FactorySimulationData data2 = TestUtility.getBuiltData("src/test/resources/ValidatorJsonFiles/doors2_incomplete_coord.json", new EventQueue());
        assertNull(validator.checkMyRule(data2));
    }

    @Test
    void testInvalid() throws IOException {
        FactorySimulationData data = TestUtility.getBuiltData("src/test/resources/ValidatorJsonFiles/doors2_overlap_coord.json", new EventQueue());
        BuildingOverlapValidator validator = new BuildingOverlapValidator(null);
        assertEquals("Building Hw2 overlaps with building Hw1 at (3, 4)", validator.checkMyRule(data));
    }
}
