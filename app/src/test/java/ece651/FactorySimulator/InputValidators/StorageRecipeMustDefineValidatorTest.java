package ece651.FactorySimulator.InputValidators;

import ece651.FactorySimulator.Events.EventQueue;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Recipes.Recipe;
import ece651.FactorySimulator.TestUtility;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;

class StorageRecipeMustDefineValidatorTest {
    private static final String VALID_STORAGE_JSON = TestUtility.storage1;
    private static final String INVALID_STORAGE_RECIPE_JSON = "src/test/resources/StorageJsonFiles/undefinedStorageRecipe.json";
    
    @Test
    void testValid() throws IOException {
        StorageRecipeMustDefineValidator validator = new StorageRecipeMustDefineValidator(null);
        
        // Test with a valid storage configuration where the item stored is defined in recipes
        FactorySimulationData data = TestUtility.getBuiltData(VALID_STORAGE_JSON, new EventQueue());
        assertNull(validator.checkMyRule(data));
    }

    @Test
    void testInvalid() throws IOException {
        StorageRecipeMustDefineValidator validator = new StorageRecipeMustDefineValidator(null);
        
        FactorySimulationData data = TestUtility.getBuiltData(INVALID_STORAGE_RECIPE_JSON, new EventQueue());
        String errorMsg = validator.checkMyRule(data);
        assertNotNull(errorMsg);
        assertTrue(errorMsg.contains("MetalStorage stores undefined_material"));
    }
    
    @Test
    void testEmptyRecipeMap() throws IOException, NoSuchFieldException, IllegalAccessException {
        StorageRecipeMustDefineValidator validator = new StorageRecipeMustDefineValidator(null);
        
        // Test with a valid storage configuration but after clearing the recipe map
        FactorySimulationData data = TestUtility.getBuiltData(VALID_STORAGE_JSON, new EventQueue());
        
        // Use reflection to access and replace the recipeMap with an empty one
        Field recipeMapField = FactorySimulationData.class.getDeclaredField("recipeMap");
        recipeMapField.setAccessible(true);
        recipeMapField.set(data, new HashMap<String, Recipe>());
        
        String errorMsg = validator.checkMyRule(data);
        assertNotNull(errorMsg);
        assertTrue(errorMsg.contains("but the item stored is not defined in the Recipes section"));
    }
    
    @Test
    void testChaining() throws NoSuchFieldException, IllegalAccessException {
        // Test that the validator chains correctly
        InputValidator nextValidator = new UniqueNameValidator(null);
        StorageRecipeMustDefineValidator validator = new StorageRecipeMustDefineValidator(nextValidator);
        
        // Access the private 'next' field in InputValidator
        Field nextField = InputValidator.class.getDeclaredField("next");
        nextField.setAccessible(true);
        InputValidator actualNext = (InputValidator) nextField.get(validator);
        
        assertSame(nextValidator, actualNext);
    }
} 