package ece651.FactorySimulator.Requests;

import org.junit.jupiter.api.Test;

import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

class UidGeneratorTest {
    UidGenerator uidGenerator = UidGenerator.getInstance();

    @Test
    void testUniqueID() {
        int numThreads = 100;
        Thread[] threads = new Thread[numThreads];
        int[] uids = new int[numThreads];

        for (int i = 0; i < numThreads; i++) {
            final int index = i;
            threads[i] = new Thread(() -> uids[index] = uidGenerator.getUid());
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
}