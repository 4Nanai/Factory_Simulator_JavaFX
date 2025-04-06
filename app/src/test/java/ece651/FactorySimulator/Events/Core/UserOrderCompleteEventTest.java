package ece651.FactorySimulator.Events.Core;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UserOrderCompleteEventTest {

    @Test
    void constructor_initializesFieldsCorrectly() {
        UserOrderCompleteEvent event = new UserOrderCompleteEvent(1, "ItemA", 123456);

        assertEquals(1, event.getOrderID());
        assertEquals("ItemA", event.getItemName());
        assertEquals(123456, event.getTimestamp());
    }

    @Test
    void equals_sameObject_returnsTrue() {
        UserOrderCompleteEvent event = new UserOrderCompleteEvent(1, "ItemA", 123456);

        assertTrue(event.equals(event));
    }

    @Test
    void equals_differentObjectSameValues_returnsTrue() {
        UserOrderCompleteEvent event1 = new UserOrderCompleteEvent(1, "ItemA", 123456);
        UserOrderCompleteEvent event2 = new UserOrderCompleteEvent(1, "ItemA", 123456);

        assertTrue(event1.equals(event2));
    }

    @Test
    void equals_differentObjectDifferentValues_returnsFalse() {
        UserOrderCompleteEvent event1 = new UserOrderCompleteEvent(1, "ItemA", 123456);
        UserOrderCompleteEvent event2 = new UserOrderCompleteEvent(2, "ItemB", 654321);

        assertFalse(event1.equals(event2));
    }

    @Test
    void hashCode_sameObject_returnsSameHashCode() {
        UserOrderCompleteEvent event = new UserOrderCompleteEvent(1, "ItemA", 123456);

        assertEquals(event.hashCode(), event.hashCode());
    }

    @Test
    void hashCode_differentObjectSameValues_returnsSameHashCode() {
        UserOrderCompleteEvent event1 = new UserOrderCompleteEvent(1, "ItemA", 123456);
        UserOrderCompleteEvent event2 = new UserOrderCompleteEvent(1, "ItemA", 123456);

        assertEquals(event1.hashCode(), event2.hashCode());
    }

    @Test
    void hashCode_differentObjectDifferentValues_returnsDifferentHashCode() {
        UserOrderCompleteEvent event1 = new UserOrderCompleteEvent(1, "ItemA", 123456);
        UserOrderCompleteEvent event2 = new UserOrderCompleteEvent(2, "ItemB", 654321);

        assertNotEquals(event1.hashCode(), event2.hashCode());
    }
}