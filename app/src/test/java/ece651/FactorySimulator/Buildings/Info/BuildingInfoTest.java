package ece651.FactorySimulator.Buildings.Info;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
class BuildingInfoTest {

    @Test
    void getInfoName() {
        BuildingInfo buildingInfo = new BuildingInfo("TestBuilding") {
            // Anonymous class to instantiate the abstract class
        };
        assertEquals("TestBuilding", buildingInfo.getInfoName());
    }
}