package ece651.FactorySimulator.Buildings.Info;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import ece651.FactorySimulator.Buildings.BuildingType;

import java.io.IOException;
import java.util.Map;

public class BuildingTypeMapSerializer extends JsonSerializer<Map<String, BuildingType>> {
    @Override
    public void serialize(Map<String, BuildingType> stringBuildingTypeMap, JsonGenerator jsonGenerator, SerializerProvider serializerProvider) throws IOException {
        jsonGenerator.writeStartArray();
        for (BuildingType buildingType : stringBuildingTypeMap.values()) {
            jsonGenerator.writeObject(buildingType);
        }
        jsonGenerator.writeEndArray();
    }
}
