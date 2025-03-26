package ece651.FactorySimulator;

import ece651.FactorySimulator.Builders.DataBuilder;
import ece651.FactorySimulator.Events.IEventProducer;

import java.io.BufferedReader;
import java.io.FileReader;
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

    public static String readFile(String filePath) throws IOException {
        StringBuilder json = new StringBuilder();
        try (FileReader fileReader = new FileReader(filePath)) {
            BufferedReader bufferedReader = new BufferedReader(fileReader);
            while (bufferedReader.ready()) {
                json.append(bufferedReader.readLine());
            }
            return json.toString();
        }
    }
}
