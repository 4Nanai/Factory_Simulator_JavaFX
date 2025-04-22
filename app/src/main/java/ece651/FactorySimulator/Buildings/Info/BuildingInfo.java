package ece651.FactorySimulator.Buildings.Info;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.List;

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

    @JsonIgnore
    abstract public List<String> getRecipesName();
}