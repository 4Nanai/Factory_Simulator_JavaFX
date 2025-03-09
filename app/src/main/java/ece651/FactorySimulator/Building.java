package ece651.FactorySimulator;

import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.TimeStamp.IStepable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Building implements IStepable {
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

    public int stepCount = 0;

    @Override
    public String toString() {
        return "\n  Building{" +
                "\n   name='" + name + '\'' +
                "\n   typeName='" + typeName + '\'' +
                "\n   mineName='" + mineName + '\'' +
                "\n   sourcesName=" + sourcesName +
                "\n  }";
    }

    @Override
    public void step() {
        stepCount++;
        System.out.println("Not yet implemented");
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Building building = (Building) o;
        return Objects.equals(name, building.name) &&
                Objects.equals(typeName, building.typeName) &&
                Objects.equals(mineName, building.mineName) &&
                Objects.equals(sourcesName, building.sourcesName) &&
                Objects.equals(type, building.type) &&
                Objects.equals(mine, building.mine) &&
                Objects.equals(sources, building.sources);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, typeName, mineName, sourcesName, type, mine, sources);
    }
}
