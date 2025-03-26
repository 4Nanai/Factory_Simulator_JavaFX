package ece651.FactorySimulator.Requests;

import ece651.FactorySimulator.Builders.DataBuilder;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.FactorySimulationDataTest;
import ece651.FactorySimulator.TestUtility;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

public class RequestTest {

    FactorySimulationData initialData() throws IOException {
        FactorySimulationData data = FactorySimulationData.loadJsonToData(TestUtility.doors1);
        DataBuilder builder = new DataBuilder(data);
        builder.build();
        return data;
    }

    @Test
//    @Disabled
    void testUniqueRequestID() throws IOException {
        FactorySimulationData data = initialData();
        int numThreads = 100;
        Thread[] threads = new Thread[numThreads];
        Request[] requests = new Request[numThreads];
        int[] uids = new int[numThreads];

        for (int i = 0; i < numThreads; i++) {
            final int index = i;
            threads[i] = new Thread(() -> {
                requests[index] = new Request("door", "Source", "Target", 1, data);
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
    void testGetters() throws IOException {
        FactorySimulationData data = initialData();
        Request request = new Request("door", "Source", "Target", 2, data) {
        };
        assertEquals(0, request.getCreateTime());
        assertEquals("door", request.getRecipeName());
        assertEquals("Source", request.getSourceFactoryName());
        assertEquals("Target", request.getTargetFactoryName());
        assertEquals(RequestStatus.PENDING, request.getStatus());
    }

    @Test
    void testUserRequest() throws IOException {
        FactorySimulationData data = initialData();
        Request request = new UserRequest("door", "Target", 1, data);
        Request request1 = new Request("door", null, "Target", 2, data);
        assertEquals("door", request.getRecipeName());
        assertEquals("Target", request.getTargetFactoryName());
        assertEquals(RequestStatus.PENDING, request.getStatus());
        assertNull(request.getSourceFactoryName());
        assertNotEquals(request1, request);
    }

    @Test
    void testToString() throws IOException {
        FactorySimulationData data = initialData();
        Request request = new Request("door", "Source", "Target", 2, data);
        String expected = "Request " + request.getUid() + " : " + request.getStatus() + " (Created at " + request.getCreateTime() + ")";
        assertEquals(expected, request.toString());
        Request request1 = new Request("door", "Source", "Target", 2 ,data);
        assertNotEquals(request1, request);
        expected = "Request " + request1.getUid() + " : " + request1.getStatus() + " (Created at " + request1.getCreateTime() + ")";
        assertEquals(expected, request1.toString());
    }

    @Test
    void testInvalidRecipe() throws IOException {
        FactorySimulationData data = FactorySimulationData.loadJsonToData(TestUtility.doors1);
        DataBuilder builder = new DataBuilder(data);
        builder.build();
        assertThrows(IllegalArgumentException.class, () -> new Request("InvalidRecipe", "Source", "Target", 2, data));
    }
}