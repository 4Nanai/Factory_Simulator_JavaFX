package ece651.FactorySimulator.Events.Core;

import org.junit.jupiter.api.Test;
import java.util.Map;
import java.util.HashMap;
import static org.junit.jupiter.api.Assertions.*;

class SourceSelectionResultEventTest {

    @Test
    void constructor_initializesFieldsCorrectly() {
        Map<String, Integer> factoryScores = new HashMap<>();
        factoryScores.put("Factory1", 10);
        SourceSelectionResultEvent event = new SourceSelectionResultEvent("BuildingA", "RecipeX", 1, "IngredientY", factoryScores, "Factory1");

        assertEquals("BuildingA", event.getBuildingName());
        assertEquals("RecipeX", event.getRecipeName());
        assertEquals(1, event.getIngredientIndex());
        assertEquals("IngredientY", event.getIngredientName());
        assertEquals(factoryScores, event.getFactoryScores());
        assertEquals("Factory1", event.getSelectedFactoryName());
    }

    @Test
    void equals_sameObject_returnsTrue() {
        Map<String, Integer> factoryScores = new HashMap<>();
        factoryScores.put("Factory1", 10);
        SourceSelectionResultEvent event = new SourceSelectionResultEvent("BuildingA", "RecipeX", 1, "IngredientY", factoryScores, "Factory1");

        assertTrue(event.equals(event));
    }

    @Test
    void equals_differentObjectSameValues_returnsTrue() {
        Map<String, Integer> factoryScores1 = new HashMap<>();
        factoryScores1.put("Factory1", 10);
        Map<String, Integer> factoryScores2 = new HashMap<>();
        factoryScores2.put("Factory1", 10);
        SourceSelectionResultEvent event1 = new SourceSelectionResultEvent("BuildingA", "RecipeX", 1, "IngredientY", factoryScores1, "Factory1");
        SourceSelectionResultEvent event2 = new SourceSelectionResultEvent("BuildingA", "RecipeX", 1, "IngredientY", factoryScores2, "Factory1");

        assertTrue(event1.equals(event2));
    }

    @Test
    void equals_differentObjectDifferentValues_returnsFalse() {
        Map<String, Integer> factoryScores1 = new HashMap<>();
        factoryScores1.put("Factory1", 10);
        Map<String, Integer> factoryScores2 = new HashMap<>();
        factoryScores2.put("Factory2", 20);
        SourceSelectionResultEvent event1 = new SourceSelectionResultEvent("BuildingA", "RecipeX", 1, "IngredientY", factoryScores1, "Factory1");
        SourceSelectionResultEvent event2 = new SourceSelectionResultEvent("BuildingB", "RecipeY", 2, "IngredientZ", factoryScores2, "Factory2");

        assertFalse(event1.equals(event2));
    }

    @Test
    void hashCode_sameObject_returnsSameHashCode() {
        Map<String, Integer> factoryScores = new HashMap<>();
        factoryScores.put("Factory1", 10);
        SourceSelectionResultEvent event = new SourceSelectionResultEvent("BuildingA", "RecipeX", 1, "IngredientY", factoryScores, "Factory1");

        assertEquals(event.hashCode(), event.hashCode());
    }

    @Test
    void hashCode_differentObjectSameValues_returnsSameHashCode() {
        Map<String, Integer> factoryScores1 = new HashMap<>();
        factoryScores1.put("Factory1", 10);
        Map<String, Integer> factoryScores2 = new HashMap<>();
        factoryScores2.put("Factory1", 10);
        SourceSelectionResultEvent event1 = new SourceSelectionResultEvent("BuildingA", "RecipeX", 1, "IngredientY", factoryScores1, "Factory1");
        SourceSelectionResultEvent event2 = new SourceSelectionResultEvent("BuildingA", "RecipeX", 1, "IngredientY", factoryScores2, "Factory1");

        assertEquals(event1.hashCode(), event2.hashCode());
    }

    @Test
    void hashCode_differentObjectDifferentValues_returnsDifferentHashCode() {
        Map<String, Integer> factoryScores1 = new HashMap<>();
        factoryScores1.put("Factory1", 10);
        Map<String, Integer> factoryScores2 = new HashMap<>();
        factoryScores2.put("Factory2", 20);
        SourceSelectionResultEvent event1 = new SourceSelectionResultEvent("BuildingA", "RecipeX", 1, "IngredientY", factoryScores1, "Factory1");
        SourceSelectionResultEvent event2 = new SourceSelectionResultEvent("BuildingB", "RecipeY", 2, "IngredientZ", factoryScores2, "Factory2");

        assertNotEquals(event1.hashCode(), event2.hashCode());
    }
}