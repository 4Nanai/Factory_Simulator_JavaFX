package ece651.FactorySimulator.Events.Core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IngredientAssignmentEventTest {
    @Test
    void ingredientAssignmentEventHasCorrectProperties() {
        IngredientAssignmentEvent event = new IngredientAssignmentEvent("Recipe", "Source", "Target");
        assertEquals("Recipe", event.getRecipe());
        assertEquals("Source", event.getSourceBuilding());
        assertEquals("Target", event.getTargetBuilding());
    }
    @Test
    void ingredientAssignmentEventEqualsReturnsTrueForEqualEvents() {
        IngredientAssignmentEvent event1 = new IngredientAssignmentEvent("Recipe", "Source", "Target");
        IngredientAssignmentEvent event2 = new IngredientAssignmentEvent("Recipe", "Source", "Target");
        assertEquals(event1, event2);
    }
    @Test
    void ingredientAssignmentEventEqualsReturnsFalseForDifferentEvents() {
        IngredientAssignmentEvent event1 = new IngredientAssignmentEvent("Recipe", "Source", "Target");
        IngredientAssignmentEvent event2 = new IngredientAssignmentEvent("Recipe", "Source", "DifferentTarget");
        assertNotEquals(event1, event2);
    }
    @Test
    void ingredientAssignmentEventEqualsReturnsFalseForNull() {
        IngredientAssignmentEvent event = new IngredientAssignmentEvent("Recipe", "Source", "Target");
        assertNotEquals(event, null);
    }
    @Test
    void ingredientAssignmentEventEqualsReturnsFalseForDifferentClass() {
        IngredientAssignmentEvent event = new IngredientAssignmentEvent("Recipe", "Source", "Target");
        assertNotEquals(event, new Object());
    }
    @Test
    void ingredientAssignmentEventHashCodeIsConsistentWithEquals() {
        IngredientAssignmentEvent event1 = new IngredientAssignmentEvent("Recipe", "Source", "Target");
        IngredientAssignmentEvent event2 = new IngredientAssignmentEvent("Recipe", "Source", "Target");
        assertEquals(event1.hashCode(), event2.hashCode());
    }
}