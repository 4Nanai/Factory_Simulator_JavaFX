package ece651.FactorySimulator.Buildings.Info;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Objects;

public class StorageInfo extends BuildingInfo {

    @JsonProperty("stores")
    private String itemTypeStored;

    @JsonProperty("capacity")
    private int capacity;

    @JsonProperty("priority")
    private double priority;

    public StorageInfo() {
        super("Storage");
    }

    public StorageInfo(String itemTypeStored, int capacity, double priority) {
        super("Storage");
        this.itemTypeStored = itemTypeStored;
        this.capacity = capacity;
        this.priority = priority;
    }

    public String getItemTypeStored() {
        return itemTypeStored;
    }

    public int getCapacity() {
        return capacity;
    }

    public double getPriority() {
        return priority;
    }

    @JsonIgnore
    @Override
    public List<String> getRecipesName() {
        return List.of(itemTypeStored);
    }

    @Override
    public boolean equals(Object object) {
        if (object == null || getClass() != object.getClass()) return false;
        StorageInfo that = (StorageInfo) object;
        return capacity == that.capacity &&
               Double.compare(that.priority, priority) == 0 &&
               Objects.equals(itemTypeStored, that.itemTypeStored);
    }

    @Override
    public int hashCode() {
        return Objects.hash(itemTypeStored, capacity, priority);
    }
} 