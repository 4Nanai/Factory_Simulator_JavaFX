package ece651.FactorySimulator;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.List;

public class Building {
    @JsonProperty("name")
    private String name;
    @JsonProperty("type")
    private String typeName;
    @JsonProperty("mine")
    private String mineName;
    @JsonProperty("sources")
    private final List<String> sourcesName = new ArrayList<>();

    private Type type;
    private Recipe mine;
    private final List<Building> sources = new ArrayList<>();

    @Override
    public String toString() {
        return "\n  Building{" +
                "\n   name='" + name + '\'' +
                "\n   typeName='" + typeName + '\'' +
                "\n   mineName='" + mineName + '\'' +
                "\n   sourcesName=" + sourcesName +
                "\n  }";
    }
}
