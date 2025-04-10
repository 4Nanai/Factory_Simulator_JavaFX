package ece651.FactorySimulator.Buildings.Info;

import com.fasterxml.jackson.annotation.JsonIgnore;

public abstract class BuildingInfo {
    @JsonIgnore
    protected String infoName;

    @JsonIgnore
    public String getInfoName() {
        return infoName;
    }

    public BuildingInfo(String name) {
        this.infoName = name;
    }
}