package ece651.FactorySimulator.Requests;

import ece651.FactorySimulator.FactorySimulationData;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RecipeWrappedRequestTest {
    @Test
    void recipeWrappedRequestEqualsAndHashCode() {
        Request request1 = new Request("door", "Source", "Target", 2, new FactorySimulationData());
        RecipeWrappedRequest wrappedRequest1 = new RecipeWrappedRequest(request1);
        RecipeWrappedRequest wrappedRequest2 = new RecipeWrappedRequest("door", 2);

        assertEquals(wrappedRequest1, wrappedRequest2);
        assertEquals(wrappedRequest1.hashCode(), wrappedRequest2.hashCode());
    }

    @Test
    void recipeWrappedRequestNotEquals() {
        Request request1 = new Request("door", "Source", "Target", 2, new FactorySimulationData());
        RecipeWrappedRequest wrappedRequest1 = new RecipeWrappedRequest(request1);
        RecipeWrappedRequest wrappedRequest2 = new RecipeWrappedRequest("window", 3);

        assertNotEquals(wrappedRequest1, wrappedRequest2);
    }

    @Test
    void recipeWrappedRequestEqualsSameObject() {
        RecipeWrappedRequest wrappedRequest = new RecipeWrappedRequest("door", 2);
        assertEquals(wrappedRequest, wrappedRequest);
    }

    @Test
    void recipeWrappedRequestNotEqualsDifferentClass() {
        RecipeWrappedRequest wrappedRequest = new RecipeWrappedRequest("door", 2);
        Request request = new Request("door", "Source", "Target", 2, new FactorySimulationData());

        assertNotEquals(wrappedRequest, request);
    }
}