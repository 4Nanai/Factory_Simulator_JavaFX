package ece651.FactorySimulator.Buildings;

import ece651.FactorySimulator.Events.IEventConsumer;
import ece651.FactorySimulator.Events.IEventProducer;
import ece651.FactorySimulator.FactorySimulationData;

import java.util.List;

public class Factory extends Building{

    public Factory(Building building, FactorySimulationData data, IEventProducer eventProducer) {
        super(building, data, eventProducer);
    }

    @Override
    public List<String> getMineName() {
        throw new UnsupportedOperationException("Call getMineName() on a Factory, which has no Mine");
    }
}
