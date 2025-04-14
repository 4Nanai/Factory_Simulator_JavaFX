package ece651.FactorySimulator.InputValidators;

import ece651.FactorySimulator.Events.EventQueue;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.TestUtility;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class StorageCapacityValidatorTest {
    private static final String VALID_STORAGE_JSON = TestUtility.storage1;
    private static final String INVALID_CAPACITY_JSON = "src/test/resources/StorageJsonFiles/negativeCapacityStorage.json";
    
    @Test
    void testValid() throws IOException {
        StorageCapacityValidator validator = new StorageCapacityValidator(null);
        
        // Test with a valid storage configuration with positive capacity
        FactorySimulationData data = TestUtility.getBuiltData(VALID_STORAGE_JSON, new EventQueue());
        assertNull(validator.checkMyRule(data));
    }

    @Test
    void testInvalid() throws IOException {
        StorageCapacityValidator validator = new StorageCapacityValidator(null);
        
        // Test with a storage having negative capacity
        FactorySimulationData data = TestUtility.getBuiltData(INVALID_CAPACITY_JSON, new EventQueue());
        String errorMsg = validator.checkMyRule(data);
        assertNotNull(errorMsg);
        assertTrue(errorMsg.contains("must have a positive capacity"));
        assertTrue(errorMsg.contains("MetalStorage"));
    }
    
    @Test
    void testZeroCapacity() throws IOException {
        StorageCapacityValidator validator = new StorageCapacityValidator(null);
        
        // Create a test case by modifying a valid storage building to have zero capacity
        FactorySimulationData data = TestUtility.getBuiltData(VALID_STORAGE_JSON, new EventQueue());
        data.getBuildings().stream()
            .filter(b -> b instanceof ece651.FactorySimulator.Buildings.Storage)
            .findFirst()
            .ifPresent(storage -> {
                try {
                    // Use reflection to access and modify the capacity field
                    Field capacityField = ece651.FactorySimulator.Buildings.Storage.class.getDeclaredField("capacity");
                    capacityField.setAccessible(true);
                    capacityField.set(storage, 0);
                } catch (Exception e) {
                    fail("Failed to set capacity field: " + e.getMessage());
                }
            });
            
        String errorMsg = validator.checkMyRule(data);
        assertNotNull(errorMsg);
        assertTrue(errorMsg.contains("must have a positive capacity"));
    }
    
    @Test
    void testChaining() throws NoSuchFieldException, IllegalAccessException {
        // Test that the validator chains correctly
        InputValidator nextValidator = new UniqueNameValidator(null);
        StorageCapacityValidator validator = new StorageCapacityValidator(nextValidator);
        
        // Access the private 'next' field in InputValidator
        Field nextField = InputValidator.class.getDeclaredField("next");
        nextField.setAccessible(true);
        InputValidator actualNext = (InputValidator) nextField.get(validator);
        
        assertSame(nextValidator, actualNext);
    }
} 