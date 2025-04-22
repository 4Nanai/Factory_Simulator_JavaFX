package ece651.FactorySimulator.Types.Deserializer;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class CostDeserializer extends JsonDeserializer<Map<String, Integer>> {
    @Override
    public Map<String, Integer> deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        Map<String, Integer> costMap = new HashMap<>();

        JsonNode node = p.getCodec().readTree(p);
        if (node.isArray()) {
            for (JsonNode costItem : node) {
                String item = costItem.get("item").asText();
                int count = costItem.get("count").asInt();
                costMap.put(item, count);
            }
        }

        return costMap;
    }
}