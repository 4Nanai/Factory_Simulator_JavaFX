package ece651.FactorySimulator.Events.Core;

import org.junit.jupiter.api.Test;

import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;

class IngredientDeliveredEventTest {
    @Test
    void ingredientDeliveredEventHasCorrectProperties() {
        IngredientDeliveredEvent event = new IngredientDeliveredEvent("Ingredient", "Source", "Target", 114, new HashMap<>());
        assertEquals("Ingredient", event.getIngredientName());
        assertEquals("Source", event.getSourceBuildingName());
        assertEquals("Target", event.getTargetBuildingName());
        assertEquals(114, event.getTimestamp());
        assertNotNull(event.getReadyRecipes());
    }
    @Test
    void ingredientDeliveredEventEqualsReturnsTrueForEqualEvents() {
        IngredientDeliveredEvent event1 = new IngredientDeliveredEvent("Ingredient", "Source", "Target", 114, new HashMap<>());
        IngredientDeliveredEvent event2 = new IngredientDeliveredEvent("Ingredient", "Source", "Target", 114, new HashMap<>());
        assertEquals(event1, event2);
    }
    @Test
    void ingredientDeliveredEventEqualsReturnsFalseForDifferentEvents() {
        IngredientDeliveredEvent event1 = new IngredientDeliveredEvent("Ingredient", "Source", "Target", 114, new HashMap<>());
        IngredientDeliveredEvent event2 = new IngredientDeliveredEvent("Ingredient", "Source", "DifferentTarget", 114, new HashMap<>());
        assertNotEquals(event1, event2);
    }
    @Test
    void ingredientDeliveredEventEqualsReturnsFalseForNull() {
        IngredientDeliveredEvent event = new IngredientDeliveredEvent("Ingredient", "Source", "Target", 114, new HashMap<>());
        assertNotEquals(event, null);
    }
    @Test
    void ingredientDeliveredEventEqualsReturnsFalseForDifferentClass() {
        IngredientDeliveredEvent event = new IngredientDeliveredEvent("Ingredient", "Source", "Target", 114, new HashMap<>());
        assertNotEquals(event, new Object());
    }
    @Test
    void ingredientDeliveredEventHashCodeIsConsistentWithEquals() {
        IngredientDeliveredEvent event1 = new IngredientDeliveredEvent("Ingredient", "Source", "Target", 114, new HashMap<>());
        IngredientDeliveredEvent event2 = new IngredientDeliveredEvent("Ingredient", "Source", "Target", 114, new HashMap<>());
        assertEquals(event1.hashCode(), event2.hashCode());
    }
}