package ece651.FactorySimulator;

import ece651.FactorySimulator.Builders.DataBuilder;
import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Builders.BuildingBuilder;
import ece651.FactorySimulator.Buildings.Factory;
import ece651.FactorySimulator.Buildings.Mine;
import ece651.FactorySimulator.Types.Type;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;

public class BuildingTest {

    @Test
    void testReconstructBuilding() throws IOException {
        FactorySimulationData data = FactorySimulationDataTest.loadJsonToData("src/test/resources/doors1.json");
        BuildingBuilder bb = new BuildingBuilder(data);
        bb.build();
        List<Building> buildings = data.getBuildings();
        assertEquals(5, buildings.size());
        testBuildingsUsingDoors1(buildings);
    }

    public static void testBuildingsUsingDoors1(List<Building> buildings) {
        for (Building building : buildings) {
            if (Objects.equals(building.getName(), "D")) {
                assertTrue(building.isFactory());
                assertEquals(Factory.class, building.getClass());
            }
            if (Objects.equals(building.getName(), "Ha")) {
                assertTrue(building.isFactory());
                assertEquals(Factory.class, building.getClass());
            }
            if (Objects.equals(building.getName(), "Hi")) {
                assertTrue(building.isFactory());
                assertEquals(Factory.class, building.getClass());
            }
            if (Objects.equals(building.getName(), "W")) {
                assertTrue(building.isMine());
                assertEquals(Mine.class, building.getClass());
            }
            if (Objects.equals(building.getName(), "M")) {
                assertTrue(building.isMine());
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
        assertNotEquals(building1, obj);
    }

    @Test
    void testGetExact() throws IOException {
        FactorySimulationData data = FactorySimulationDataTest.loadJsonToData("src/test/resources/doors1.json");
        DataBuilder ab = new DataBuilder(data);
        List<Building> buildings = data.getBuildings();
        for (Building building : buildings) {
            assertThrows(UnsupportedOperationException.class, building::getType);
            assertThrows(UnsupportedOperationException.class, () -> building.getMine(""));
            assertThrows(UnsupportedOperationException.class, () -> building.getRequest(0));
        }

        ab.build();
        buildings = data.getBuildings();
        assertThrows(IllegalArgumentException.class, () -> data.getExactBuilding("A"));
        assertThrows(IllegalArgumentException.class, () -> data.getExactRecipe("Key"));
        assertThrows(IllegalArgumentException.class, () -> data.getExactType("bush"));
        assertThrows(IllegalArgumentException.class, () -> data.getExactRequest(114514));


        List<Type> types = data.getTypes();
        for (Building building : buildings) {
            Type type = null;
            try {
                type = building.getType();
            } catch (UnsupportedOperationException ignored) {}
            List<String> outputs = null;
            try {
                outputs = building.getMineName();
            } catch (UnsupportedOperationException ignored) {}
            assertFalse(type == null && outputs == null);
            if (type != null) assertTrue(types.contains(type));
            if (outputs != null && !outputs.isEmpty()) {
                for (String output : outputs) {
                    assertDoesNotThrow(() -> data.getExactRecipe(output));
                }
            }
        }
        for (Building building : buildings) {
            assertDoesNotThrow(() -> building.getMine("wood"));
            assertEquals(data.getExactBuilding(building.getName()), building);
            for (String s : building.getSourcesName()) {
                assertTrue(buildings.contains(data.getExactBuilding(s)));
            }
        }
    }

    @Test
    void testSimpleStep() {

    }
}