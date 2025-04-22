package ece651.FactorySimulator.Buildings.Info;

import ece651.FactorySimulator.Types.Info.StorageInfo;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StorageInfoTest {
    @Test
    void testEquals() {
        StorageInfo storage1 = new StorageInfo("Iron", 100, 1.5);
        StorageInfo storage2 = new StorageInfo("Iron", 100, 1.5);
        StorageInfo storage3 = new StorageInfo("Wood", 50, 2.0);

        assertEquals(storage1, storage2); // Should be equal
        assertNotEquals(storage1, storage3); // Should not be equal
        assertNotEquals(storage2, null); // Should not be equal to null
        assertNotEquals(storage2, new Object()); // Should not be equal to a different class
    }

    @Test
    void testHashCode() {
        StorageInfo storage1 = new StorageInfo("Iron", 100, 1.5);
        StorageInfo storage2 = new StorageInfo("Iron", 100, 1.5);
        StorageInfo storage3 = new StorageInfo("Wood", 50, 2.0);

        assertEquals(storage1.hashCode(), storage2.hashCode()); // Hash codes should match
        assertNotEquals(storage1.hashCode(), storage3.hashCode()); // Hash codes should not match
    }
}