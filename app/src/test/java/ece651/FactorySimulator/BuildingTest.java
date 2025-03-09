package ece651.FactorySimulator;

import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Builders.BuildingBuilder;
import ece651.FactorySimulator.Buildings.Factory;
import ece651.FactorySimulator.Buildings.Mine;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;

public class BuildingTest {

    @Test
    void testReconstructBuilding() throws IOException {
        FactorySimulationData data = FactorySimulationDataTest.getSimulationData("src/test/resources/doors1.json");
        BuildingBuilder bb = new BuildingBuilder();
        bb.build(data);
        List<Building> buildings = data.getBuildings();
        assertEquals(5, buildings.size());
        testBuildingsUsingDoors1(buildings);
    }

    public static void testBuildingsUsingDoors1(List<Building> buildings) {
        for (Building building : buildings) {
            if (Objects.equals(building.getName(), "D")) {
                assertEquals(Factory.class, building.getClass());
            }
            if (Objects.equals(building.getName(), "Ha")) {
                assertEquals(Factory.class, building.getClass());
            }
            if (Objects.equals(building.getName(), "Hi")) {
                assertEquals(Factory.class, building.getClass());
            }
            if (Objects.equals(building.getName(), "W")) {
                assertEquals(Mine.class, building.getClass());
            }
            if (Objects.equals(building.getName(), "M")) {
                assertEquals(Mine.class, building.getClass());
            }
        }
    }

    @Test
    void testHashCode() {
        Building building1 = new Building();
        Building building2 = new Building();
        Object obj = new Object();
        assertEquals(building1, building2);
        assertEquals(building1.hashCode(), building2.hashCode());
        assertFalse(building1.equals(obj));
    }
}