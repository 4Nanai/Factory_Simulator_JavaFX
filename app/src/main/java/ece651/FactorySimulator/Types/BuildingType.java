package ece651.FactorySimulator.Types;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import ece651.FactorySimulator.Types.Info.BuildingInfo;
import ece651.FactorySimulator.Types.Deserializer.BuildingTypeClassDeserializer;
import ece651.FactorySimulator.Types.Serializer.CostSerializer;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@JsonDeserialize(using = BuildingTypeClassDeserializer.class)
public class BuildingType {
    public static final String TYPE_FACTORY = "factory";
    public static final String TYPE_MINE = "mine";
    public static final String TYPE_STORAGE = "storage";
    public static final String TYPE_DRONE_PORT = "drone_port";

    @JsonProperty("name")
    private String name;
    @JsonProperty("type")
    private String type;
    @JsonProperty("cost")
    @JsonSerialize(using = CostSerializer.class)
    private final Map<String, Integer> cost = new HashMap<>();
    @JsonProperty("info")
    private BuildingInfo buildingInfo;

    public BuildingType() {
        // Default constructor for deserialization
    }

    public BuildingType(String name, String type, BuildingInfo buildingInfo) {
        this.name = name;
        this.type = type;
        this.buildingInfo = buildingInfo;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setBuildingInfo(BuildingInfo buildingInfo) {
        this.buildingInfo = buildingInfo;
    }

    public String getName() {
        return name;
    }

    public String getType() {
        return type;
    }

    public Map<String, Integer> getCost() {
        return cost;
    }

    public BuildingInfo getBuildingInfo() {
        return buildingInfo;
    }

    @JsonIgnore
    public List<String> getRecipesName() {
        return this.buildingInfo.getRecipesName();
    }

    @JsonIgnore
    public boolean hasRecipe(String recipeName) {
        return this.getRecipesName().contains(recipeName);
    }

    @Override
    public String toString() {
        return "type \"" + name + "\" : " + getRecipesName();
    }

    @Override
    public boolean equals(Object object) {
        if (object == null || getClass() != object.getClass()) return false;
        BuildingType that = (BuildingType) object;
        return Objects.equals(name, that.name) && Objects.equals(type, that.type) && Objects.equals(buildingInfo, that.buildingInfo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, type, buildingInfo);
    }
}
