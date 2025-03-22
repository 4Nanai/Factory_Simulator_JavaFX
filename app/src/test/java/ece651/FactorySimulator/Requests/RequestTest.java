package ece651.FactorySimulator.Requests;

import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.FactorySimulationData;
import org.junit.jupiter.api.Test;

import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

public class RequestTest {
    FactorySimulationData data = new FactorySimulationData();

    public static void addRequestToPendingList(FactorySimulationData data, Request request, Building target) {
        data.getRequests().add(request);
        data.getRequestMap().put(request.getUid(), request);
        target.addPendingRequest(request.getUid());
    }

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
                requests[index] = new Request("Type", "Source", "Target", 1, data);
                uids[index] = requests[index].getUid();
            });
        }

        for (Thread thread : threads) {
            thread.start();
        }

        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException ignored) {}
        }

        HashSet<Integer> set = new HashSet<>();
        for (int i = 0; i < numThreads; i++) {
            assertFalse(set.contains(uids[i]));
            set.add(uids[i]);
        }
    }

    @Test
    void testGetters() {
        Request request = new Request("Recipe", "Source", "Target", 2, data) {
        };
        assertEquals(0, request.getCreateTime());
        assertEquals("Recipe", request.getRecipeName());
        assertEquals("Source", request.getSourceFactoryName());
        assertEquals("Target", request.getTargetFactoryName());
        assertEquals(RequestStatus.PENDING, request.getStatus());
    }

    @Test
    void testUserRequest() {
        Request request = new UserRequest("Recipe", "Target", 1, data);
        Request request1 = new Request("Recipe", null, "Target", 2, data);
        assertEquals("Recipe", request.getRecipeName());
        assertEquals("Target", request.getTargetFactoryName());
        assertEquals(RequestStatus.PENDING, request.getStatus());
        assertNull(request.getSourceFactoryName());
        assertNotEquals(request1, request);
    }

    @Test
    void testToString() {

        Request request = new Request("Recipe", "Source", "Target", 2, data);
        String expected = "Request " + request.getUid() + " : " + request.getStatus() + " (Created at " + request.getCreateTime() + ")";
        assertEquals(expected, request.toString());
        Request request1 = new Request("Recipe", "Source", "Target", 2 ,data);
        assertNotEquals(request1, request);
        expected = "Request " + request1.getUid() + " : " + request1.getStatus() + " (Created at " + request1.getCreateTime() + ")";
        assertEquals(expected, request1.toString());
    }
}