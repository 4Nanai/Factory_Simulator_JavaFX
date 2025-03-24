package ece651.FactorySimulator;

import ece651.FactorySimulator.Builders.DataBuilder;
import ece651.FactorySimulator.Events.IEventProducer;

import java.io.IOException;

public class TestUtility {
    public static FactorySimulationData getBuiltData(String fileName, IEventProducer eventProducer) throws IOException {
        FactorySimulationData data = FactorySimulationDataTest.loadJsonToData(fileName);
        DataBuilder db = new DataBuilder(data);
        db.setEventProducer(eventProducer);
        db.build();
        return data;
    }

    public static void buildData(FactorySimulationData data, IEventProducer eventProducer) {
        DataBuilder db = new DataBuilder(data);
        db.setEventProducer(eventProducer);
        db.build();
    }
}
