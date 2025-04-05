package ece651.FactorySimulator.Buildings;

import ece651.FactorySimulator.Builders.DataBuilder;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.TestUtility;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class StorageTest {

    @Test
    void loadStorageFromJSONTest() throws IOException {
        // Load the test data with a Storage building
        FactorySimulationData data = FactorySimulationData.loadJsonToData(TestUtility.storage1);
        DataBuilder builder = new DataBuilder(data);
        builder.build();
        
        Building building = data.getExactBuilding("MetalStorage");
        
        assertTrue(building instanceof Storage);
        Storage storage = (Storage) building;
        
        assertEquals("MetalStorage", storage.getName());
        assertEquals("Storage", storage.getBuildingType());
        
        assertEquals("metal", storage.getItemTypeStored());
        assertEquals(50, storage.getCapacity());
        assertEquals(1.5, storage.getPriority());

        assertEquals(1, storage.getSourcesName().size());
        assertEquals("M", storage.getSourcesName().get(0));

        Building notStorage = data.getExactBuilding("D");
        assertFalse(notStorage instanceof Storage);
    }

}