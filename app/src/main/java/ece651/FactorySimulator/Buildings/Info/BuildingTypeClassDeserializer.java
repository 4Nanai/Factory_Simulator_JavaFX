package ece651.FactorySimulator.Buildings.Info;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import ece651.FactorySimulator.Buildings.BuildingType;

import java.io.IOException;

public class BuildingTypeClassDeserializer extends JsonDeserializer<BuildingType> {

    @Override
    public BuildingType deserialize(JsonParser parser, DeserializationContext context) throws IOException {
        JsonNode node = parser.getCodec().readTree(parser);

        // parse name and type
        String name = node.get("name").asText();
        String type = node.get("type").asText();

        // parse info field
        BuildingInfo buildingInfo = null;
        JsonNode infoNode = node.get("info");
        if (infoNode != null) {
            if ("factory".equals(type)) {
                buildingInfo = parser.getCodec().treeToValue(infoNode, FactoryInfo.class);
            }
            if ("mine".equals(type)) {
                buildingInfo = parser.getCodec().treeToValue(infoNode, MineInfo.class);
            }
            if ("storage".equals(type)) {
                buildingInfo = parser.getCodec().treeToValue(infoNode, StorageInfo.class);
            }
            // add other subclass of BuildingInfo
        }

        // construct BuildingType object
        BuildingType buildingType = new BuildingType();
        buildingType.setName(name);
        buildingType.setType(type);
        buildingType.setBuildingInfo(buildingInfo);

        return buildingType;
    }
}
