package ece651.FactorySimulator.Requests;

// Singleton
public class UidGenerator {
    // Single instance of UidGenerator
    private static UidGenerator instance;
    private static int uid = 0;

    // Private constructor to prevent instantiation
    private UidGenerator() {
    }

    /**
     * Gets the single instance of UidGenerator.
     *
     * @return the single instance of UidGenerator
     */
    public static synchronized UidGenerator getInstance() {
        if (instance == null) {
            instance = new UidGenerator();
        }
        return instance;
    }

    public synchronized int getUid() {
        return uid++;
    }
}
