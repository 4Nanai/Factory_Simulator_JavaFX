package ece651.FactorySimulator.Buildings;

import ece651.FactorySimulator.Events.EventQueue;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.JsonUtility;
import ece651.FactorySimulator.TestUtility;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class MergeTypeAndBuildingTypeTest {
    @Test
    void testSimpleLoadData() throws IOException {
        FactorySimulationData data = TestUtility.getBuiltData(TestUtility.doors1_new_type, new EventQueue());
        assertNotNull(data);
        JsonUtility.serializeToFile("src/test/resources/NewBuildingTypeTestFile/doors1_new_type_save.json", data);
    }

    @Test
    void testNewTypeWithCost() throws IOException {
        FactorySimulationData data = TestUtility.getBuiltData(TestUtility.doors1_new_type_with_cost, new EventQueue());
        assertNotNull(data);
        JsonUtility.serializeToFile("src/test/resources/NewBuildingTypeTestFile/doors1_new_type_with_cost_save.json", data);
    }
}