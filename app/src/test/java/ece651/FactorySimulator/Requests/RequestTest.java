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
                requests[index] = new Request("Type", "Source", "Target");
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
        Request request = new Request("Type", "Source", "Target") {
        };
        assertEquals("Type", request.getType());
        assertEquals("Source", request.getSourceFactory());
        assertEquals("Target", request.getTargetFactory());
        assertEquals(RequestStatus.PENDING, request.getStatus());
    }

    @Test
    void testUserRequest() {
        Request request = new UserRequest("Type", "Target");
        Request request1 = new Request("Type", null, "Target");
        assertEquals("Type", request.getType());
        assertEquals("Target", request.getTargetFactory());
        assertEquals(RequestStatus.PENDING, request.getStatus());
        assertNull(request.getSourceFactory());
        assertNotEquals(request1, request);
    }

    @Test
    void testToString() {
        Request request = new Request("Type", "Source", "Target");
        String expected = "[Request uid=" + request.getUid() + "]: createTime=" + request.getCreateTime() + ", type='Type', sourceFactory='Source', targetFactory='Target', state=PENDING";
        assertEquals(expected, request.toString());
        SequenceStepper sequenceStepper = SequenceStepper.getInstance();
        sequenceStepper.step(1);
        Request request1 = new Request("Type", "Source", "Target");
        assertNotEquals(request1, request);
        expected = "[Request uid=" + (request.getUid() + 1) + "]: createTime=" + (request.getCreateTime() + 1) + ", type='Type', sourceFactory='Source', targetFactory='Target', state=PENDING";
        assertEquals(expected, request1.toString());
    }
}