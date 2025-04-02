package ece651.FactorySimulator.Builders;

import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Events.EventQueue;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.TestUtility;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class BuildingCoordinateBuilderTest {
    private void assertBuildingDistance(FactorySimulationData data, Building target) {
        // No buildings are less than 5 units in either coordinate
        for(Building b : data.getBuildings()) {
            if(b == target) {
                continue;
            }
            int dX = Math.abs(b.getX() - target.getX());
            int dY = Math.abs(b.getY() - target.getY());
            if(dX < 5 || dY < 5) {
                fail("Building is too close: " +
                        String.format("%s: (%d, %d) <-> %s: (%d, %d)",
                                target.getName(), target.getX(), target.getY(), b.getName(), b.getX(), b.getY()));
            }
        }

        // At least one building should be within 10 units in either coordinate
        for(Building b : data.getBuildings()) {
            if(b == target) {
                continue;
            }
            int dX = Math.abs(b.getX() - target.getX());
            int dY = Math.abs(b.getY() - target.getY());
            if(dX <= 10 && dY <= 10) {
                return;
            }
        }
        fail("No building is within 10 units of " + target.getName());
    }

    @Test
    void test() throws IOException {
        for(int i = 0; i < 1000; ++i) {
            FactorySimulationData data = TestUtility.getBuiltData(TestUtility.doors2, new EventQueue());
            BuildingCoordinateBuilder builder = new BuildingCoordinateBuilder(data);
            assertDoesNotThrow(builder::build);
            for (Building b : data.getBuildings()) {
                assertNotNull(b.getX());
                assertNotNull(b.getY());
                assertBuildingDistance(data, b);
            }
        }
    }
}
