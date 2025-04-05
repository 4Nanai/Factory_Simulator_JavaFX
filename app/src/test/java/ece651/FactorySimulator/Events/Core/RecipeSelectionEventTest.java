package ece651.FactorySimulator.Events.Core;

import ece651.FactorySimulator.Requests.RequestRecorder;
import ece651.FactorySimulator.Requests.RequestStatus;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Collections;
import static org.junit.jupiter.api.Assertions.*;

class RecipeSelectionEventTest {

    @Test
    void constructor_initializesFieldsCorrectly() {
        List<RequestRecorder> requestRecorders = Collections.emptyList();
        RecipeSelectionEvent event = new RecipeSelectionEvent("Factory1", "PolicyA", 123456, requestRecorders, 5);

        assertEquals("Factory1", event.getFactoryName());
        assertEquals("PolicyA", event.getPolicyName());
        assertEquals(123456, event.getTimestamp());
        assertEquals(requestRecorders, event.getRequestRecorders());
        assertEquals(5, event.getSelectedRecipe());
    }

    @Test
    void equals_sameObject_returnsTrue() {
        List<RequestRecorder> requestRecorders = Collections.emptyList();
        RecipeSelectionEvent event = new RecipeSelectionEvent("Factory1", "PolicyA", 123456, requestRecorders, 5);

        assertTrue(event.equals(event));
    }

    @Test
    void equals_differentObjectSameValues_returnsTrue() {
        List<RequestRecorder> requestRecorders = Collections.emptyList();
        RecipeSelectionEvent event1 = new RecipeSelectionEvent("Factory1", "PolicyA", 123456, requestRecorders, 5);
        RecipeSelectionEvent event2 = new RecipeSelectionEvent("Factory1", "PolicyA", 123456, requestRecorders, 5);

        assertTrue(event1.equals(event2));
    }

    @Test
    void equals_differentObjectDifferentValues_returnsFalse() {
        List<RequestRecorder> requestRecorders1 = Collections.emptyList();
        List<RequestRecorder> requestRecorders2 = Collections.singletonList(new RequestRecorder(new HashMap<>(), RequestStatus.READY));
        RecipeSelectionEvent event1 = new RecipeSelectionEvent("Factory1", "PolicyA", 123456, requestRecorders1, 5);
        RecipeSelectionEvent event2 = new RecipeSelectionEvent("Factory2", "PolicyB", 654321, requestRecorders2, 10);

        assertFalse(event1.equals(event2));
    }

    @Test
    void hashCode_sameObject_returnsSameHashCode() {
        List<RequestRecorder> requestRecorders = Collections.emptyList();
        RecipeSelectionEvent event = new RecipeSelectionEvent("Factory1", "PolicyA", 123456, requestRecorders, 5);

        assertEquals(event.hashCode(), event.hashCode());
    }

    @Test
    void hashCode_differentObjectSameValues_returnsSameHashCode() {
        List<RequestRecorder> requestRecorders = Collections.emptyList();
        RecipeSelectionEvent event1 = new RecipeSelectionEvent("Factory1", "PolicyA", 123456, requestRecorders, 5);
        RecipeSelectionEvent event2 = new RecipeSelectionEvent("Factory1", "PolicyA", 123456, requestRecorders, 5);

        assertEquals(event1.hashCode(), event2.hashCode());
    }

    @Test
    void hashCode_differentObjectDifferentValues_returnsDifferentHashCode() {
        List<RequestRecorder> requestRecorders1 = Collections.emptyList();
        List<RequestRecorder> requestRecorders2 = Collections.singletonList(new RequestRecorder(new HashMap<>(), RequestStatus.READY));
        RecipeSelectionEvent event1 = new RecipeSelectionEvent("Factory1", "PolicyA", 123456, requestRecorders1, 5);
        RecipeSelectionEvent event2 = new RecipeSelectionEvent("Factory2", "PolicyB", 654321, requestRecorders2, 10);

        assertNotEquals(event1.hashCode(), event2.hashCode());
    }
}