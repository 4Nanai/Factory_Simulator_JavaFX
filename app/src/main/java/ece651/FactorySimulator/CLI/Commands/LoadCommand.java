package ece651.FactorySimulator.CLI.Commands;

import ece651.FactorySimulator.Builders.DataBuilder;
import ece651.FactorySimulator.Events.IEventProducer;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.JsonUtility;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;

public class LoadCommand implements ICLICommand {
    private final IEventProducer eventProducer;

    @Override
    public String getKeyword() {
        return "load";
    }

    @Override
    public boolean execute(String[] args, FactorySimulationData data) {
        if(args.length != 1) {
            throw new IllegalArgumentException("Syntax error: save <filename>");
        }

        StringBuilder json = new StringBuilder();
        try (FileReader fileReader = new FileReader(args[0])) {
            BufferedReader bufferedReader = new BufferedReader(fileReader);
            while (bufferedReader.ready()) {
                json.append(bufferedReader.readLine());
            }
            JsonUtility.deserializeInPlace(json.toString(), data);
            DataBuilder dataBuilder = new DataBuilder(data);
            dataBuilder.setEventProducer(eventProducer);
            dataBuilder.build();
        }
        catch(IOException e) {
            throw new RuntimeException(e.getMessage());
        }
        catch (Exception e) {
            throw new RuntimeException(e);
        }

        return false;
    }

    public LoadCommand(IEventProducer eventProducer) {
        this.eventProducer = eventProducer;
    }
}
