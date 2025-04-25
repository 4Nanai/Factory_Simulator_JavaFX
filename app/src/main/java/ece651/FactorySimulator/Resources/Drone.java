package ece651.FactorySimulator.Resources;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Buildings.DronePort;
import ece651.FactorySimulator.TimeStamp.ISteppable;

/**
 * Represents a drone that can transport resources between buildings.
 * Drones fly at a speed of 5 tiles per timestep and must return to their home drone port.
 */
public class Drone implements ISteppable {
    public enum DroneState {
        IDLE,
        FLYING_TO_SOURCE,
        PICKING_UP,
        FLYING_TO_DESTINATION,
        DELIVERING,
        RETURNING
    }
    
    @JsonProperty("id")
    private final int id;
    
    @JsonProperty("state")
    private DroneState state = DroneState.IDLE;
    
    @JsonProperty("current_position")
    private Coordinate currentPosition;
    
    @JsonProperty("target_position")
    private Coordinate targetPosition;
    
    @JsonProperty("speed")
    private final int speed = 5;
    
    @JsonProperty("source_building")
    private Building sourceBuilding;
    
    @JsonProperty("destination_building")
    private Building destinationBuilding;
    
    @JsonProperty("carrying_resource")
    private String carryingResource;
    
    @JsonIgnore
    private DronePort homePort;
    
    // Track movement progress
    @JsonIgnore
    private int movementProgress = 0;
    
    @JsonIgnore
    private int totalMovementNeeded = 0;
    
    @JsonIgnore
    private int currentTime = 0;
    
    private static int nextId = 0;
    
    public Drone() {
        this.id = nextId++;
    }
    
    public Drone(DronePort homePort) {
        this.id = nextId++;
        this.homePort = homePort;
        this.currentPosition = homePort.getCoordinate();
    }
    
    @JsonIgnore
    public boolean isAvailable() {
        return state == DroneState.IDLE;
    }
    
    public void assignDelivery(Building source, Building destination, String resource) {
        if (!isAvailable()) {
            throw new IllegalStateException("Drone is not available for assignment");
        }
        
        this.sourceBuilding = source;
        this.destinationBuilding = destination;
        this.carryingResource = resource;
        this.state = DroneState.FLYING_TO_SOURCE;
        this.targetPosition = source.getCoordinate();
        
        calculateMovementNeeded();
    }
    
    private void calculateMovementNeeded() {
        if (targetPosition == null || currentPosition == null) {
            return;
        }
        
        int dx = Math.abs(targetPosition.getRow() - currentPosition.getRow());
        int dy = Math.abs(targetPosition.getColumn() - currentPosition.getColumn());
        totalMovementNeeded = dx + dy;
        movementProgress = 0;
    }
    
    @Override
    public void workWork(int GLOBAL_TIME) {
        if (state == DroneState.IDLE || currentTime == GLOBAL_TIME) {
            currentTime = GLOBAL_TIME;
            return;
        }
        
        currentTime = GLOBAL_TIME;
        
        // Update movement progress
        movementProgress += speed;
        
        if (movementProgress >= totalMovementNeeded) {
            // Arrived at destination
            currentPosition = targetPosition;
            
            switch (state) {
                case FLYING_TO_SOURCE:
                    state = DroneState.PICKING_UP;
                    break;
                case PICKING_UP:
                    // Pickup the resource (resource was already removed from source)
                    state = DroneState.FLYING_TO_DESTINATION;
                    targetPosition = destinationBuilding.getCoordinate();
                    calculateMovementNeeded();
                    break;
                case FLYING_TO_DESTINATION:
                    state = DroneState.DELIVERING;
                    break;
                case DELIVERING:
                    // Deliver the resource
                    deliverResource();
                    state = DroneState.RETURNING;
                    targetPosition = homePort.getCoordinate();
                    calculateMovementNeeded();
                    break;
                case RETURNING:
                    state = DroneState.IDLE;
                    break;
                default:
                    break;
            }
        }
    }
    
    private void deliverResource() {
        if (destinationBuilding != null && carryingResource != null) {
            destinationBuilding.addResource(carryingResource);
            carryingResource = null;
        }
    }
    
    @Override
    public void resetDeliverable() {
        // Drones don't need to implement this as they don't store resources
    }
    
    @Override
    public void deliverResource(int GLOBAL_TIME) {
        // Drones handle delivery in workWork method
    }
    
    @Override
    public void stopObserving() {
        // No observers to stop for drones
    }
    
    @Override
    public String getName() {
        return "Drone-" + id;
    }
    
    @JsonIgnore
    public DroneState getState() {
        return state;
    }
    
    @JsonIgnore
    public Coordinate getCurrentPosition() {
        return currentPosition;
    }
    
    @JsonIgnore
    public String getCarryingResource() {
        return carryingResource;
    }
    
    @JsonIgnore
    public int getId() {
        return id;
    }
    
    @JsonIgnore
    public DronePort getHomePort() {
        return homePort;
    }
    
    @JsonIgnore
    public void setHomePort(DronePort homePort) {
        this.homePort = homePort;
        this.currentPosition = homePort.getCoordinate();
    }
} 