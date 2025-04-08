package ece651.FactorySimulator.Buildings;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import ece651.FactorySimulator.Buildings.Info.BuildingInfo;
import ece651.FactorySimulator.Buildings.Info.BuildingTypeDeserializer;

import java.util.List;
import java.util.Objects;

@JsonDeserialize(using = BuildingTypeDeserializer.class)
public class BuildingType {
    @JsonProperty("name")
    private String name;
    @JsonProperty("type")
    private String type;
    @JsonProperty("info")
    private List<BuildingInfo> buildingInfoList;

    public void setName(String name) {
        this.name = name;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setBuildingInfoList(List<BuildingInfo> buildingInfoList) {
        this.buildingInfoList = buildingInfoList;
    }

    public String getName() {
        return name;
    }

    public String getType() {
        return type;
    }

    public List<BuildingInfo> getBuildingInfoList() {
        return buildingInfoList;
    }

    @Override
    public boolean equals(Object object) {
        if (object == null || getClass() != object.getClass()) return false;
        BuildingType that = (BuildingType) object;
        return Objects.equals(name, that.name) && Objects.equals(type, that.type) && Objects.equals(buildingInfoList, that.buildingInfoList);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, type, buildingInfoList);
    }
}
