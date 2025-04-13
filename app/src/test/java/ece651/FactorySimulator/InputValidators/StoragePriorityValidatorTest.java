package ece651.FactorySimulator.InputValidators;

import ece651.FactorySimulator.Events.EventQueue;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.TestUtility;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class StoragePriorityValidatorTest {
    private static final String VALID_STORAGE_JSON = TestUtility.storage1;
    private static final String INVALID_PRIORITY_JSON = "src/test/resources/StorageJsonFiles/negativePriorityStorage.json";
    
    @Test
    void testValid() throws IOException {
        StoragePriorityValidator validator = new StoragePriorityValidator(null);
        
        // Test with a valid storage configuration with positive priority
        FactorySimulationData data = TestUtility.getBuiltData(VALID_STORAGE_JSON, new EventQueue());
        assertNull(validator.checkMyRule(data));
    }

    @Test
    void testInvalid() throws IOException {
        StoragePriorityValidator validator = new StoragePriorityValidator(null);
        
        // Test with a storage having negative priority
        FactorySimulationData data = TestUtility.getBuiltData(INVALID_PRIORITY_JSON, new EventQueue());
        String errorMsg = validator.checkMyRule(data);
        assertNotNull(errorMsg);
        assertTrue(errorMsg.contains("must have positive priority"));
        assertTrue(errorMsg.contains("MetalStorage"));
    }
    
    @Test
    void testZeroPriority() throws IOException, NoSuchFieldException, IllegalAccessException {
        StoragePriorityValidator validator = new StoragePriorityValidator(null);
        
        // Create a test case by modifying a valid storage building to have zero priority
        FactorySimulationData data = TestUtility.getBuiltData(VALID_STORAGE_JSON, new EventQueue());
        data.getBuildings().stream()
            .filter(b -> b instanceof ece651.FactorySimulator.Buildings.Storage)
            .findFirst()
            .ifPresent(storage -> {
                try {
                    // Use reflection to access and modify the priority field
                    Field priorityField = ece651.FactorySimulator.Buildings.Storage.class.getDeclaredField("priority");
                    priorityField.setAccessible(true);
                    priorityField.set(storage, 0.0);
                } catch (Exception e) {
                    fail("Failed to set priority field: " + e.getMessage());
                }
            });
            
        String errorMsg = validator.checkMyRule(data);
        assertNotNull(errorMsg);
        assertTrue(errorMsg.contains("must have positive priority"));
    }
    
    @Test
    void testChaining() throws NoSuchFieldException, IllegalAccessException {
        // Test that the validator chains correctly
        InputValidator nextValidator = new UniqueNameValidator(null);
        StoragePriorityValidator validator = new StoragePriorityValidator(nextValidator);
        
        // Access the private 'next' field in InputValidator
        Field nextField = InputValidator.class.getDeclaredField("next");
        nextField.setAccessible(true);
        InputValidator actualNext = (InputValidator) nextField.get(validator);
        
        assertSame(nextValidator, actualNext);
    }
} 