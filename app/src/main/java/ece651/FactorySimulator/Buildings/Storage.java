package ece651.FactorySimulator.Buildings;

import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.Events.IEventProducer;
import ece651.FactorySimulator.FactorySimulationData;

public class Storage extends Building {
    @JsonProperty("stores")
    private String itemTypeStored;

    @JsonProperty("capacity")
    private int capacity;

    @JsonProperty("priority")
    private double priority;



    public Storage(Building building, FactorySimulationData data, IEventProducer event) {
        super(building, data, event);
    }
}
