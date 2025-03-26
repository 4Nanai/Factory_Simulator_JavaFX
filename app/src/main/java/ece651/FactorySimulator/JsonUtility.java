package ece651.FactorySimulator;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;

public class JsonUtility {
    // static ObjectMapper object to convert JSON strings to objects
    private static final ObjectMapper objectMapper = new ObjectMapper();

    // This method is used to convert a JSON string to an object of a given class.
    public static <T> T deserialize(String json, Class<T> tClass) throws JsonProcessingException {
            return objectMapper.readValue(json, tClass);
    }
    
    public static <T> T deserializeFile(String filePath, Class<T> tClass) throws IOException {
        return deserialize(Utils.readFile(filePath), tClass);
    }

    public static <T> void deserializeInPlace(String json, T object) throws JsonProcessingException {
        objectMapper.readerForUpdating(object).readValue(json);
    }

    public static <T> void deserializeFileInPlace(String filePath, T object) throws IOException {
        deserializeInPlace(Utils.readFile(filePath), object);
    }

    // This method is used to convert an object to a JSON string.
    public static String serialize(Object object) throws JsonProcessingException {
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(object);
    }

    public static void serializeToFile(String filePath, Object object) throws IOException {
        Utils.writeFile(filePath, serialize(object));
    }
}
