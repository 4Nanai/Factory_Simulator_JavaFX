package ece651.FactorySimulator;

import com.fasterxml.jackson.core.JsonProcessingException;
import ece651.FactorySimulator.Builders.DataBuilder;
import ece651.FactorySimulator.Events.EventQueue;
import ece651.FactorySimulator.Requests.UserRequest;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class JsonUtilityTest {
    public static final String save_load_test = "src/test/resources/save_load_test.json";

    @Test
    void testInvalidDeserialize() {
        String json = "{\"name\":}"; // invalid JSON
        assertThrows(JsonProcessingException.class, () -> {JsonUtility.deserialize(json, FactorySimulationData.class);});
    }

    @Test
    void testInvalidSerialize() {
        Object invalidObject = new Object(); // invalid object
        assertThrows(JsonProcessingException.class, () -> {JsonUtility.serialize(invalidObject);});
    }

    @Test
    void testDeserializeInPlaceEquality() throws IOException {
        // Dump to JSON
        EventQueue queue = new EventQueue();
        FactorySimulationData toSave = TestUtility.getBuiltData(TestUtility.doors2, queue);
        toSave.addRequestToPendingList(new UserRequest("door", "D", 10, toSave));
        toSave.getSequenceStepper().stepTo(3);
        toSave.saveJsonToFile(save_load_test);

        // Load from JSON
        FactorySimulationData loaded = new FactorySimulationData();
        StringBuilder json = new StringBuilder();
        FileReader fileReader = new FileReader(save_load_test);
        BufferedReader bufferedReader = new BufferedReader(fileReader);
        while (bufferedReader.ready()) {
            json.append(bufferedReader.readLine());
        }
        JsonUtility.deserializeInPlace(json.toString(), loaded);
        DataBuilder builder = new DataBuilder(loaded);
        builder.setEventProducer(queue);
        builder.build();

        assertEquals(toSave, loaded);
    }
}