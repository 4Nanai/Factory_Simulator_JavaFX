package ece651.FactorySimulator.Buildings;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Board.Visitors.IPlaceableVisitor;
import ece651.FactorySimulator.Builders.BuildingBuilder;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Resources.Drone;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Objects;

/**
 * Represents a drone port building that can hold and construct drones.
 * A drone port has a radius of 20 tiles and can hold up to 10 drones.
 */
public class DronePort extends Building {
    @JsonProperty("drone_capacity")
    private final int droneCapacity = 10;
    
    @JsonProperty("drones")
    private List<Drone> drones = new ArrayList<>();
    
    @JsonProperty("radius")
    private final int radius = 20;
    
    @JsonProperty("drone_construction_time")
    private int droneConstructionTime = 5; // Time to construct a new drone
    
    @JsonProperty("current_construction_progress")
    private int currentConstructionProgress = 0;
    
    @JsonProperty("is_constructing_drone")
    private boolean isConstructingDrone = false;

    public DronePort() {
        super();
    }
    
    public DronePort(String name, Coordinate coordinate, FactorySimulationData data) {
        super();
        this.name = name;
        this.setCoordinate(coordinate);
        this.data = data;
        this.eventQueue = data.getEventQueue();
        BuildingBuilder.setDefaultPolicies(data, this);
    }
    
    @JsonIgnore
    public boolean isInRange(Building building) {
        if (building == null || building.getCoordinate() == null || this.getCoordinate() == null) {
            return false;
        }
        
        int dx = Math.abs(this.getCoordinate().getRow() - building.getCoordinate().getRow());
        int dy = Math.abs(this.getCoordinate().getColumn() - building.getCoordinate().getColumn());
        
        return dx + dy <= radius;
    }
    
    @JsonIgnore
    public List<Building> getBuildingsInRange() {
        return data.getBuildings().stream()
            .filter(this::isInRange)
            .collect(Collectors.toList());
    }
    
    @JsonIgnore
    public boolean hasDroneAvailable() {
        return drones.stream().anyMatch(Drone::isAvailable);
    }
    
    @JsonIgnore
    public Drone getAvailableDrone() {
        return drones.stream()
            .filter(Drone::isAvailable)
            .findFirst()
            .orElse(null);
    }
    
    public void constructNewDrone() {
        if (drones.size() < droneCapacity && !isConstructingDrone) {
            isConstructingDrone = true;
            currentConstructionProgress = 0;
        }
    }
    
    @Override
    public void workWork(int GLOBAL_TIME) {
        super.workWork(GLOBAL_TIME);
        
        // Process drone construction
        if (isConstructingDrone) {
            currentConstructionProgress++;
            if (currentConstructionProgress >= droneConstructionTime) {
                Drone newDrone = new Drone(this);
                drones.add(newDrone);
                data.getSequenceStepper().attach(newDrone);
                isConstructingDrone = false;
                currentConstructionProgress = 0;
            }
        }
        
        // Update all drones
        for (Drone drone : drones) {
            drone.workWork(GLOBAL_TIME);
        }
    }
    
    @JsonIgnore
    public int getDroneCount() {
        return drones.size();
    }
    
    @JsonIgnore
    public int getAvailableDroneCount() {
        return (int) drones.stream().filter(Drone::isAvailable).count();
    }
    
    @JsonIgnore
    public int getDroneCapacity() {
        return droneCapacity;
    }
    
    @JsonIgnore
    public int getRadius() {
        return radius;
    }
    
    @JsonIgnore
    public boolean isConstructingDrone() {
        return isConstructingDrone;
    }
    
    @JsonIgnore
    public int getCurrentConstructionProgress() {
        return currentConstructionProgress;
    }
    
    @JsonIgnore
    public List<Drone> getDrones() {
        return new ArrayList<>(drones);
    }
    
    @Override
    public void accept(IPlaceableVisitor visitor) {
        visitor.visit(this);
    }
    
    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        DronePort dronePort = (DronePort) o;
        return droneCapacity == dronePort.droneCapacity && 
               radius == dronePort.radius && 
               droneConstructionTime == dronePort.droneConstructionTime;
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), droneCapacity, radius, droneConstructionTime);
    }
    
    @Override
    @JsonIgnore
    public String getBuildingType() {
        return "DRONE_PORT";
    }
} 