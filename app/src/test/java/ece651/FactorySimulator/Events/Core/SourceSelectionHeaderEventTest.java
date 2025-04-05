package ece651.FactorySimulator.Events.Core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SourceSelectionHeaderEventTest {

    @Test
    void constructor_initializesFieldsCorrectly() {
        SourceSelectionHeaderEvent event = new SourceSelectionHeaderEvent("BuildingA", "PolicyX", "RecipeY", 123456);

        assertEquals("BuildingA", event.getBuildingName());
        assertEquals("PolicyX", event.getPolicyName());
        assertEquals("RecipeY", event.getRecipeName());
        assertEquals(123456, event.getTimestamp());
    }

    @Test
    void equals_sameObject_returnsTrue() {
        SourceSelectionHeaderEvent event = new SourceSelectionHeaderEvent("BuildingA", "PolicyX", "RecipeY", 123456);

        assertTrue(event.equals(event));
    }

    @Test
    void equals_differentObjectSameValues_returnsTrue() {
        SourceSelectionHeaderEvent event1 = new SourceSelectionHeaderEvent("BuildingA", "PolicyX", "RecipeY", 123456);
        SourceSelectionHeaderEvent event2 = new SourceSelectionHeaderEvent("BuildingA", "PolicyX", "RecipeY", 123456);

        assertTrue(event1.equals(event2));
    }

    @Test
    void equals_differentObjectDifferentValues_returnsFalse() {
        SourceSelectionHeaderEvent event1 = new SourceSelectionHeaderEvent("BuildingA", "PolicyX", "RecipeY", 123456);
        SourceSelectionHeaderEvent event2 = new SourceSelectionHeaderEvent("BuildingB", "PolicyY", "RecipeZ", 654321);

        assertFalse(event1.equals(event2));
    }

    @Test
    void hashCode_sameObject_returnsSameHashCode() {
        SourceSelectionHeaderEvent event = new SourceSelectionHeaderEvent("BuildingA", "PolicyX", "RecipeY", 123456);

        assertEquals(event.hashCode(), event.hashCode());
    }

    @Test
    void hashCode_differentObjectSameValues_returnsSameHashCode() {
        SourceSelectionHeaderEvent event1 = new SourceSelectionHeaderEvent("BuildingA", "PolicyX", "RecipeY", 123456);
        SourceSelectionHeaderEvent event2 = new SourceSelectionHeaderEvent("BuildingA", "PolicyX", "RecipeY", 123456);

        assertEquals(event1.hashCode(), event2.hashCode());
    }

    @Test
    void hashCode_differentObjectDifferentValues_returnsDifferentHashCode() {
        SourceSelectionHeaderEvent event1 = new SourceSelectionHeaderEvent("BuildingA", "PolicyX", "RecipeY", 123456);
        SourceSelectionHeaderEvent event2 = new SourceSelectionHeaderEvent("BuildingB", "PolicyY", "RecipeZ", 654321);

        assertNotEquals(event1.hashCode(), event2.hashCode());
    }
}