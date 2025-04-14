package ece651.FactorySimulator.Buildings.Info;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import ece651.FactorySimulator.Buildings.BuildingType;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class BuildingTypeMapDeserializer extends JsonDeserializer<Map<String, BuildingType>> {
    @Override
    public Map<String, BuildingType> deserialize(JsonParser p, DeserializationContext deserializationContext) throws IOException {
        ObjectMapper mapper = (ObjectMapper) p.getCodec();
        List<BuildingType> buildingTypeList = mapper.readValue(p, new TypeReference<>() {
        });
        return buildingTypeList.stream()
                .collect(Collectors.toMap(BuildingType::getName, buildingType -> buildingType));
    }
}
