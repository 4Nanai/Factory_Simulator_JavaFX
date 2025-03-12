package ece651.FactorySimulator.Requests;

import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Recipes.Recipe;
import org.junit.jupiter.api.Test;

import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

class RequestTest {
    @Test
//    @Disabled
    void testUniqueRequestID() {
        int numThreads = 100;
        Thread[] threads = new Thread[numThreads];
        Request[] requests = new Request[numThreads];
        int[] uids = new int[numThreads];

        for (int i = 0; i < numThreads; i++) {
            final int index = i;
            threads[i] = new Thread(() -> {
                requests[index] = new Request(new Recipe(), new Building(), new Building());
                uids[index] = requests[index].getUid();
            });
        }

        for (Thread thread : threads) {
            thread.start();
        }

        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                System.err.println(e.getMessage());
            }
        }

        HashSet<Integer> set = new HashSet<>();
        for (int i = 0; i < numThreads; i++) {
            assertFalse(set.contains(uids[i]));
            set.add(uids[i]);
        }
    }

    @Test
    void testGetters() {
        Request request = new Request(new Recipe(), new Building(), new Building()) {
        };
        assertEquals(new Recipe(), request.getRecipe());
        assertEquals(new Building(), request.getSource());
        assertEquals(new Building(), request.getDest());
    }

    @Test
    void testUserRequest() {
        Request request = new UserRequest(new Recipe(), new Building());
        assertEquals(new Recipe(), request.getRecipe());
        assertEquals(new Building(), request.getDest());
        assertNull(request.getSource());
    }
}