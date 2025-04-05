package ece651.FactorySimulator.Events;

import ece651.FactorySimulator.Events.Core.IngredientAssignmentEvent;
import ece651.FactorySimulator.Events.Core.IngredientDeliveredEvent;
import org.junit.jupiter.api.Test;

import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;

class EventQueueTest {
    @Test
    void equalsReturnsTrueForEqualQueues() {
        EventQueue queue1 = new EventQueue();
        EventQueue queue2 = new EventQueue();
        queue1.post(new IngredientAssignmentEvent("Recipe", "Source", "Target"));
        queue2.post(new IngredientAssignmentEvent("Recipe", "Source", "Target"));
        assertEquals(queue1, queue2);
    }

    @Test
    void equalsReturnsFalseForDifferentQueues() {
        EventQueue queue1 = new EventQueue();
        EventQueue queue2 = new EventQueue();
        queue1.post(new IngredientAssignmentEvent("Recipe", "Source", "Target"));
        queue2.post(new IngredientDeliveredEvent("Ingredient", "Source", "Target", 114, new HashMap<>()));
        assertNotEquals(queue1, queue2);
    }

    @Test
    void equalsReturnsFalseForNull() {
        EventQueue queue = new EventQueue();
        assertNotEquals(queue, null);
    }

    @Test
    void equalsReturnsFalseForDifferentClass() {
        EventQueue queue = new EventQueue();
        assertNotEquals(queue, new Object());
    }

    @Test
    void hashCodeIsConsistentWithEquals() {
        EventQueue queue1 = new EventQueue();
        EventQueue queue2 = new EventQueue();
        queue1.post(new IngredientAssignmentEvent("Recipe", "Source", "Target"));
        queue2.post(new IngredientAssignmentEvent("Recipe", "Source", "Target"));
        assertEquals(queue1.hashCode(), queue2.hashCode());
    }
}