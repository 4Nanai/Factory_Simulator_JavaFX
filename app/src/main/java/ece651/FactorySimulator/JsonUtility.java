package ece651.FactorySimulator;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public class JsonUtility {
    // static ObjectMapper object to convert JSON strings to objects
    private static final ObjectMapper objectMapper = new ObjectMapper();

    // This method is used to convert a JSON string to an object of a given class.
    public static <T> T deserialize(String json, Class<T> tClass) {
        try {
            return objectMapper.readValue(json, tClass);
        } catch (Exception e) {
            System.err.println(e.getMessage());
            return null;
        }
    }

    public static <T> void deserializeInPlace(String json, T object) throws JsonProcessingException {
        objectMapper.readerForUpdating(object).readValue(json);
    }

    // This method is used to convert an object to a JSON string.
    public static String serialize(Object object) {
        try {
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(object);
        } catch (Exception e) {
            System.err.println(e.getMessage());
            return null;
        }
    }
}
