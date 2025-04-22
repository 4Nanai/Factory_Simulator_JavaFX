package ece651.FactorySimulator.Buildings.Info;

import ece651.FactorySimulator.Types.Info.BuildingInfo;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
class BuildingInfoTest {

    @Test
    void getInfoName() {
        BuildingInfo buildingInfo = new BuildingInfo("TestBuilding") {
            @Override
            public List<String> getRecipesName() {
                return List.of();
            }
            // Anonymous class to instantiate the abstract class
        };
        assertEquals("TestBuilding", buildingInfo.getInfoName());
    }
}