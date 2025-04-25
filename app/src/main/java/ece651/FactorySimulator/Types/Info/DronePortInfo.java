package ece651.FactorySimulator.Types.Info;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Objects;

/**
 * Information about a drone port building.
 * Contains details needed to create and configure a drone port.
 */
public class DronePortInfo extends BuildingInfo {
    @JsonProperty("radius")
    private int radius = 20;

    @JsonProperty("drone_capacity")
    private int droneCapacity = 10;

    @JsonProperty("construction_time")
    private int droneConstructionTime = 5;

    private int maxDrones;
    private int droneRange;

    /**
     * Creates a drone port info with the specified values.
     *
     * @param radius                The operational radius of the drone port
     * @param droneCapacity         The maximum number of drones this port can hold
     * @param droneConstructionTime The time needed to construct a new drone
     */
    @JsonCreator
    public DronePortInfo(
            @JsonProperty("radius") Integer radius,
            @JsonProperty("drone_capacity") Integer droneCapacity,
            @JsonProperty("construction_time") Integer droneConstructionTime) {
        super("DronePort");
        if (radius != null) {
            this.radius = radius;
        }
        if (droneCapacity != null) {
            this.droneCapacity = droneCapacity;
        }
        if (droneConstructionTime != null) {
            this.droneConstructionTime = droneConstructionTime;
        }
    }

    public int getRadius() {
        return radius;
    }

    @JsonIgnore
    @Override
    public List<String> getRecipesName() {
        // Drone ports don't have recipes
        return List.of();
    }

    @Override
    public boolean equals(Object object) {
        if (object == null || getClass() != object.getClass()) return false;
        DronePortInfo that = (DronePortInfo) object;
        return radius == that.radius &&
                droneCapacity == that.droneCapacity &&
                droneConstructionTime == that.droneConstructionTime;
    }

    @Override
    public int hashCode() {
        return Objects.hash(radius, droneCapacity, droneConstructionTime);
    }
}