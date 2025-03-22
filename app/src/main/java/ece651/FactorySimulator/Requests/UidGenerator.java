package ece651.FactorySimulator.Requests;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

/**
 * UidGenerator class to generate unique IDs for requests.
 * This class is injected into the FactorySimulationData class.
 */
public class UidGenerator {
    // Unique ID for each request
    @JsonProperty("uid")
    private int uid = 0;

    // Constructor
    public UidGenerator() {
    }

    // Method to get a unique ID
    @JsonIgnore
    public synchronized int getUid() {
        return uid++;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        UidGenerator that = (UidGenerator) o;
        return uid == that.uid;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(uid);
    }
}
