package ece651.FactorySimulator.Buildings.Info;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import ece651.FactorySimulator.Buildings.BuildingType;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class BuildingTypeDeserializer extends JsonDeserializer<BuildingType> {

    @Override
    public BuildingType deserialize(JsonParser parser, DeserializationContext context) throws IOException {
        JsonNode node = parser.getCodec().readTree(parser);

        // 解析基本字段
        String name = node.get("name").asText();
        String type = node.get("type").asText();

        // 解析 info 列表
        List<BuildingInfo> buildingInfoList = new ArrayList<>();
        JsonNode infoNode = node.get("info");
        if (infoNode != null) {
            if (infoNode.isArray()) {
                for (JsonNode infoElement : infoNode) {
                    if ("factory".equals(type)) {
                        FactoryInfo factoryInfo = parser.getCodec().treeToValue(infoElement, FactoryInfo.class);
                        buildingInfoList.add(factoryInfo);
                    }
                    // 可以在这里添加其他类型的 BuildingInfo 子类处理逻辑
                }
            } else {
                if ("factory".equals(type)) {
                    FactoryInfo factoryInfo = parser.getCodec().treeToValue(infoNode, FactoryInfo.class);
                    buildingInfoList.add(factoryInfo);
                }
                // 可以在这里添加其他类型的 BuildingInfo 子类处理逻辑
            }
        }

        // 构建 BuildingType 对象
        BuildingType buildingType = new BuildingType();
        buildingType.setName(name);
        buildingType.setType(type);
        buildingType.setBuildingInfoList(buildingInfoList);

        return buildingType;
    }
}
