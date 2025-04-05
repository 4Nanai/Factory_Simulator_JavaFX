package ece651.FactorySimulator.Buildings;

import com.fasterxml.jackson.annotation.JsonProperty;


public class Storage extends Building {
    @JsonProperty("stores")
    private String itemTypeStored;

    @JsonProperty("capacity")
    private int capacity;

    @JsonProperty("priority")
    private double priority;



    public Storage() {
        super();
    }

    public double getPriority() {
        return priority;
    }

    public int getCapacity() {
        return capacity;
    }

    public String getItemTypeStored() {
        return itemTypeStored;
    }
}
