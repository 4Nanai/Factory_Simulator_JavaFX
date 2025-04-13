package ece651.FactorySimulator.Builders;

import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Events.EventQueue;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.JsonUtility;
import ece651.FactorySimulator.TestUtility;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BuildingCoordinateBuilderTest {
    private void assertBuildingDistance(FactorySimulationData data, Building target) {
        // No buildings are less than 5 units in either coordinate
        for(Building b : data.getBuildings()) {
            if(b == target) {
                continue;
            }
            int dX = Math.abs(b.getRow() - target.getRow());
            int dY = Math.abs(b.getColumn() - target.getColumn());
            if(dX < 5 || dY < 5) {
                fail("Building is too close: " +
                        String.format("%s: (%d, %d) <-> %s: (%d, %d)",
                                target.getName(), target.getRow(), target.getColumn(), b.getName(), b.getRow(), b.getColumn()));
            }
        }

        // At least one building should be within 10 units in either coordinate
        for(Building b : data.getBuildings()) {
            if(b == target) {
                continue;
            }
            int dX = Math.abs(b.getRow() - target.getRow());
            int dY = Math.abs(b.getColumn() - target.getColumn());
            if(dX <= 10 && dY <= 10) {
                return;
            }
        }
        fail("No building is within 10 units of " + target.getName());
    }

    @Test
    void testNotThrow() throws IOException {
        for(int i = 0; i < 1000; ++i) {
            FactorySimulationData data = TestUtility.getBuiltData(TestUtility.doors2, new EventQueue());
            BuildingCoordinateBuilder builder = new BuildingCoordinateBuilder(data);
            assertDoesNotThrow(builder::build);
            for (Building b : data.getBuildings()) {
                assertNotNull(b.getRow());
                assertNotNull(b.getColumn());
                assertBuildingDistance(data, b);
            }
        }
    }

    @Test
    void testConsistency() throws IOException {
        FactorySimulationData data1 = TestUtility.getBuiltData(TestUtility.doors2, new EventQueue());
        FactorySimulationData data2 = TestUtility.getBuiltData(TestUtility.doors2, new EventQueue());
        assertEquals(data1, data2);
        BuildingCoordinateBuilder builder1 = new BuildingCoordinateBuilder(data1);
        assertDoesNotThrow(builder1::build);
        BuildingCoordinateBuilder builder2 = new BuildingCoordinateBuilder(data2);
        assertDoesNotThrow(builder2::build);
        assertEquals(data1, data2);
    }

    @Test
    void testPlaceWeirdBuilding() throws IOException {
        FactorySimulationData data = TestUtility.getBuiltData(TestUtility.doors2_valid_but_weird_placement, new EventQueue());
        String json = JsonUtility.serialize(data);
        JsonUtility.deserializeInPlace(json, data);
        DataBuilder builder = new DataBuilder(data);
        builder.build();
        Building lastBuilding = data.getBuildings().get(data.getBuildings().size() - 1);
        assertEquals(new Coordinate(9, 9), lastBuilding.getCoordinate());

    }

    @Test
    void testCannotPlaceBuilding() throws IOException {
        FactorySimulationData data = FactorySimulationData.loadJsonToData("src/test/resources/BuildingPlacementTestFile/doors2_invalid_placement_of_size_100.json");
        BuildingCoordinateBuilder builder = new BuildingCoordinateBuilder(data);
        assertThrows(RuntimeException.class, builder::build);
    }

    @Test
    void testTriggerLastReturnFalse() {
        Building building1 = new Building();
        building1.setCoordinate(new Coordinate(0, 0));
        Building building2 = new Building();
        building2.setCoordinate(new Coordinate(10, 10));
        List<Building> placedBuildings = Arrays.asList(
                building1,
                building2
        );
        BuildingCoordinateBuilder builder = new BuildingCoordinateBuilder(new FactorySimulationData());
        Coordinate newCoordinate = new Coordinate(30, 30);

        boolean result = builder.validateCoordinate(placedBuildings, newCoordinate);
        assertFalse(result, "Expected validateCoordinate to return false");
    }
}
