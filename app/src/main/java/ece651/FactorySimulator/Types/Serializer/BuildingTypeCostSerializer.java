package ece651.FactorySimulator.Types.Serializer;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;
import java.util.Map;

public class BuildingTypeCostSerializer extends JsonSerializer<Map<String, Integer>> {
    @Override
    public void serialize(Map<String, Integer> stringIntegerMap, JsonGenerator jsonGenerator, SerializerProvider serializerProvider) throws IOException {
        jsonGenerator.writeStartArray();
        for (Map.Entry<String, Integer> entry : stringIntegerMap.entrySet()) {
            jsonGenerator.writeStartObject();
            jsonGenerator.writeStringField("item", entry.getKey());
            jsonGenerator.writeNumberField("count", entry.getValue());
            jsonGenerator.writeEndObject();
        }
        jsonGenerator.writeEndArray();
    }
}
