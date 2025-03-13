package ece651.FactorySimulator.Requests;

import ece651.FactorySimulator.TimeStamp.SequenceStepper;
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
                requests[index] = new Request("Type", "Source", "Target", 1);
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
        Request request = new Request("Recipe", "Source", "Target", 2) {
        };
        assertEquals("Recipe", request.getRecipeName());
        assertEquals("Source", request.getSourceFactoryName());
        assertEquals("Target", request.getTargetFactoryName());
        assertEquals(RequestStatus.PENDING, request.getStatus());
    }

    @Test
    void testUserRequest() {
        Request request = new UserRequest("Recipe", "Target", 1);
        Request request1 = new Request("Recipe", null, "Target", 2);
        assertEquals("Recipe", request.getRecipeName());
        assertEquals("Target", request.getTargetFactoryName());
        assertEquals(RequestStatus.PENDING, request.getStatus());
        assertNull(request.getSourceFactoryName());
        assertNotEquals(request1, request);
    }

    @Test
    void testToString() {
        Request request = new Request("Recipe", "Source", "Target", 2);
        String expected = "[Request uid=" + request.getUid() + "]: createTime=" + request.getCreateTime() + ", recipe='Recipe', sourceFactory='Source', targetFactory='Target', state=PENDING";
        assertEquals(expected, request.toString());
        SequenceStepper sequenceStepper = SequenceStepper.getInstance();
        sequenceStepper.step(1);
        Request request1 = new Request("Recipe", "Source", "Target", 2);
        assertNotEquals(request1, request);
        expected = "[Request uid=" + (request.getUid() + 1) + "]: createTime=" + (request.getCreateTime() + 1) + ", recipe='Recipe', sourceFactory='Source', targetFactory='Target', state=PENDING";
        assertEquals(expected, request1.toString());
    }
}