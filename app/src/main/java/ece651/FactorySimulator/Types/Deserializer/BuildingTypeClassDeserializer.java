package ece651.FactorySimulator.Types.Deserializer;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import ece651.FactorySimulator.Types.BuildingType;
import ece651.FactorySimulator.Types.Info.BuildingInfo;
import ece651.FactorySimulator.Types.Info.FactoryInfo;
import ece651.FactorySimulator.Types.Info.MineInfo;
import ece651.FactorySimulator.Types.Info.StorageInfo;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
public class BuildingTypeClassDeserializer extends JsonDeserializer<BuildingType> {
    @Override
    public BuildingType deserialize(JsonParser parser, DeserializationContext context) throws IOException {
        JsonNode node = parser.getCodec().readTree(parser);

        // parse name and type fields
        String name = node.get("name").asText();
        String type = node.get("type").asText();

        // parse cost field
        Map<String, Integer> cost = new HashMap<>();
        JsonNode costNode = node.get("cost");
        if (costNode != null && costNode.isArray()) {
            for (JsonNode costItem : costNode) {
                String item = costItem.get("item").asText();
                int count = costItem.get("count").asInt();
                cost.put(item, count);
            }
        }

        // parse info field
        BuildingInfo buildingInfo = null;
        JsonNode infoNode = node.get("info");
        if (infoNode != null) {
            if ("factory".equals(type)) {
                buildingInfo = parser.getCodec().treeToValue(infoNode, FactoryInfo.class);
            } else if ("mine".equals(type)) {
                buildingInfo = parser.getCodec().treeToValue(infoNode, MineInfo.class);
            } else if ("storage".equals(type)) {
                buildingInfo = parser.getCodec().treeToValue(infoNode, StorageInfo.class);
            }
        }

        // build the BuildingType object
        BuildingType buildingType = new BuildingType();
        buildingType.setName(name);
        buildingType.setType(type);
        buildingType.getCost().putAll(cost);
        buildingType.setBuildingInfo(buildingInfo);

        return buildingType;
    }
}
