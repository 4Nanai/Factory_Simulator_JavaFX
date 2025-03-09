package ece651.FactorySimulator.Buildings;

import com.fasterxml.jackson.annotation.JsonIgnore;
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

    // There is a placeholders for the source building
    // which will be set after all Factory and Mines are created
    private final List<Building> sources = new ArrayList<>();

    // This is a placeholder for the step count
    public int stepCount = 0;

    /**
     * Default constructor.
     */
    public Building() {
    }

    /**
     * Copy constructor.
     *
     * @param building the Building object to copy
     */
    public Building(Building building) {
        this.name = building.name;
        this.typeName = building.typeName;
        this.mineName = building.mineName;
        this.sourcesName.addAll(building.sourcesName);
    }

    /**
     * Gets the name of the building.
     *
     * @return the name of the building
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the type name of the building.
     *
     * @return the type name of the building
     */
    public String getTypeName() {
        return typeName;
    }

    /**
     * Gets the mine name of the building.
     *
     * @return the mine name of the building
     */
    public String getMineName() {
        return mineName;
    }

    /**
     * Increments the step count of the building.
     */
    @Override
    public void step() {
        stepCount++;
        System.out.println("Not yet implemented");
    }

    /**
     * Checks if the building is a mine.
     *
     * @return true if the building is a mine, false otherwise
     */
    @JsonIgnore
    public boolean isMine() {
        return this.mineName != null;
    }

    /**
     * Checks if the building is a factory.
     *
     * @return true if the building is a factory, false otherwise
     */
    @JsonIgnore
    public boolean isFactory() {
        return this.typeName != null;
    }

    /**
     * Returns a string representation of the building.
     *
     * @return a string representation of the building
     */
    @Override
    public String toString() {
        return "\n  Building{" +
                "\n   name='" + name + '\'' +
                "\n   typeName='" + typeName + '\'' +
                "\n   mineName='" + mineName + '\'' +
                "\n   sourcesName=" + sourcesName +
                "\n  }";
    }

    /**
     * Checks if this building is equal to another object.
     *
     * @param o the object to compare with
     * @return true if this building is equal to the other object, false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Building building = (Building) o;
        return Objects.equals(name, building.name) &&
                Objects.equals(typeName, building.typeName) &&
                Objects.equals(mineName, building.mineName) &&
                Objects.equals(sourcesName, building.sourcesName) &&
                Objects.equals(sources, building.sources);
    }

    /**
     * Returns the hash code of this building.
     *
     * @return the hash code of this building
     */
    @Override
    public int hashCode() {
        return Objects.hash(name, typeName, mineName, sourcesName, sources);
    }
}