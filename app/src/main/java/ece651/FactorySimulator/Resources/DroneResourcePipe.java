package ece651.FactorySimulator.Resources;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Buildings.DronePort;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Requests.Request;

/**
 * Represents a resource pipe that uses drones for transportation.
 * This class handles the scheduling and management of drone-based transportation
 * between buildings within range of a drone port.
 */
public class DroneResourcePipe extends ResourcePipe {
    @JsonProperty("drone_port")
    private final DronePort dronePort;
    
    @JsonProperty("assigned_drone")
    private Drone assignedDrone;
    
    @JsonProperty("delivery_time")
    private int estimatedDeliveryTime;
    
    @JsonProperty("is_assigned")
    private boolean isDroneAssigned = false;
    
    @JsonProperty("source_building_name")
    private String sourceBuildingName;
    
    @JsonProperty("target_building_name")
    private String targetBuildingName;
    
    @JsonIgnore
    private FactorySimulationData simulationData;
    
    /**
     * Default constructor for JSON deserialization.
     */
    public DroneResourcePipe() {
        super();
        this.dronePort = null;
    }
    
    /**
     * Creates a new drone resource pipe.
     * 
     * @param source The source building
     * @param destination The destination building
     * @param resourceName The resource being transported
     * @param dronePort The drone port managing the transportation
     */
    public DroneResourcePipe(Building source, Building destination, String resourceName, DronePort dronePort) {
        super();
        this.sourceBuildingName = source.getName();
        this.targetBuildingName = destination.getName();
        setResource(resourceName);
        setDestination(destination.getName());
        setStatus(PipeStatus.INITIALIZED);
        setCurrentPosition(dronePort.getCoordinate());
        this.dronePort = dronePort;
        calculateEstimatedDeliveryTime(source, destination);
    }
    
    /**
     * Creates a new drone resource pipe from a request.
     * 
     * @param request The request containing resource and destination information
     * @param startPoint The starting coordinate
     * @param endPoint The ending coordinate
     * @param data The simulation data
     * @param dronePort The drone port managing the transportation
     */
    public DroneResourcePipe(Request request, Coordinate startPoint, Coordinate endPoint, FactorySimulationData data, DronePort dronePort) {
        super();
        setResource(request.getRecipeName());
        setDestination(request.getSourceFactoryName());
        setCurrentPosition(startPoint);
        setData(data);
        this.simulationData = data;
        setStatus(PipeStatus.INITIALIZED);
        this.dronePort = dronePort;
        this.sourceBuildingName = request.getTargetFactoryName();
        this.targetBuildingName = request.getSourceFactoryName();
        calculateEstimatedDeliveryTime(
            data.getExactBuilding(sourceBuildingName),
            data.getExactBuilding(targetBuildingName)
        );
    }
    
    /**
     * Set the data when rebuilding the DroneResourcePipe.
     * @param data the FactorySimulationData object to set
     */
    @Override
    public void setData(FactorySimulationData data) {
        super.setData(data);
        this.simulationData = data;
    }
    
    /* Getters and setters for ResourcePipe private fields */
    
    private void setResource(String resource) {
        try {
            java.lang.reflect.Field field = ResourcePipe.class.getDeclaredField("resource");
            field.setAccessible(true);
            field.set(this, resource);
        } catch (Exception e) {

        }
    }
    
    private void setDestination(String destination) {
        try {
            java.lang.reflect.Field field = ResourcePipe.class.getDeclaredField("destination");
            field.setAccessible(true);
            field.set(this, destination);
        } catch (Exception e) {
            // Fall back to constructor if reflection fails
        }
    }
    
    private void setStatus(PipeStatus status) {
        try {
            java.lang.reflect.Field field = ResourcePipe.class.getDeclaredField("status");
            field.setAccessible(true);
            field.set(this, status);
        } catch (Exception e) {
            // Fall back to constructor if reflection fails
        }
    }
    
    private void setCurrentPosition(Coordinate position) {
        try {
            java.lang.reflect.Field field = ResourcePipe.class.getDeclaredField("currentPosition");
            field.setAccessible(true);
            field.set(this, position);
        } catch (Exception e) {
            // Fall back to constructor if reflection fails
        }
    }
    
    private void setPipeLatency(int latency) {
        try {
            java.lang.reflect.Field field = ResourcePipe.class.getDeclaredField("pipeLatency");
            field.setAccessible(true);
            field.set(this, latency);
        } catch (Exception e) {
            // Fall back to constructor if reflection fails
        }
    }
    
    private int getPipeLatency() {
        try {
            java.lang.reflect.Field field = ResourcePipe.class.getDeclaredField("pipeLatency");
            field.setAccessible(true);
            return (int) field.get(this);
        } catch (Exception e) {
            return 0;
        }
    }
    
    private int getCurrentTime() {
        try {
            java.lang.reflect.Field field = ResourcePipe.class.getDeclaredField("CURRENT_TIME");
            field.setAccessible(true);
            return (int) field.get(this);
        } catch (Exception e) {
            return 0;
        }
    }
    
    private void setCurrentTime(int time) {
        try {
            java.lang.reflect.Field field = ResourcePipe.class.getDeclaredField("CURRENT_TIME");
            field.setAccessible(true);
            field.set(this, time);
        } catch (Exception e) {
            // Fall back to constructor if reflection fails
        }
    }
    
    /**
     * Calculates the estimated time for a drone to complete the delivery.
     * This includes flight to source, pickup, flight to destination, and return to drone port.
     */
    private void calculateEstimatedDeliveryTime(Building source, Building destination) {
        if (dronePort == null || source == null || destination == null) {
            estimatedDeliveryTime = Integer.MAX_VALUE;
            return;
        }
        
        // Calculate Manhattan distance from drone port to source
        int dxToSource = Math.abs(dronePort.getCoordinate().getRow() - source.getCoordinate().getRow());
        int dyToSource = Math.abs(dronePort.getCoordinate().getColumn() - source.getCoordinate().getColumn());
        int distanceToSource = dxToSource + dyToSource;
        
        // Calculate Manhattan distance from source to target
        int dxToTarget = Math.abs(source.getCoordinate().getRow() - destination.getCoordinate().getRow());
        int dyToTarget = Math.abs(source.getCoordinate().getColumn() - destination.getCoordinate().getColumn());
        int distanceToTarget = dxToTarget + dyToTarget;
        
        // Calculate Manhattan distance from target back to drone port
        int dxToPort = Math.abs(destination.getCoordinate().getRow() - dronePort.getCoordinate().getRow());
        int dyToPort = Math.abs(destination.getCoordinate().getColumn() - dronePort.getCoordinate().getColumn());
        int distanceToPort = dxToPort + dyToPort;
        
        // Total distance divided by drone speed (5 tiles per time step)
        int totalDistance = distanceToSource + distanceToTarget + distanceToPort;
        int droneSpeed = 5;
        
        estimatedDeliveryTime = (int) Math.ceil((double) totalDistance / droneSpeed);
        
        // Add 2 time steps for pickup and delivery operations
        estimatedDeliveryTime += 2;
        
        // Set the pipe latency to the estimated delivery time
        setPipeLatency(estimatedDeliveryTime);
    }
    
    /**
     * Attempts to assign a drone to this transport task.
     * 
     * @return true if a drone was successfully assigned, false otherwise
     */
    private boolean assignDrone() {
        if (isDroneAssigned) {
            return true;
        }
        
        Drone drone = dronePort.getAvailableDrone();
        if (drone != null) {
            assignedDrone = drone;
            Building source = simulationData.getExactBuilding(sourceBuildingName);
            Building destination = simulationData.getExactBuilding(targetBuildingName);
            drone.assignDelivery(source, destination, getResource());
            isDroneAssigned = true;
            return true;
        }
        
        return false;
    }
    
    @Override
    public void pushPipe(int GLOBAL_TIME) {
        if (getCurrentTime() == GLOBAL_TIME) {
            return;
        }
        
        setStatus(PipeStatus.IN_PROGRESS);
        
        if (!isDroneAssigned) {
            if (!assignDrone()) {
                // No drone available, try again next time
                setCurrentTime(GLOBAL_TIME);
                return;
            }
        }
        
        // If we have a drone assigned, let it handle the transportation
        int pipeLatency = getPipeLatency();
        if (pipeLatency > 0) {
            setPipeLatency(pipeLatency - 1);
            
            // Update current position based on drone's progress
            if (assignedDrone != null) {
                setCurrentPosition(assignedDrone.getCurrentPosition());
            }
        }
        
        if (getPipeLatency() == 0) {
            setStatus(PipeStatus.ARRIVED);
            
            // Deliver the resource to the destination building
            simulationData.getExactBuilding(getDestination()).addResource(getResource());
            simulationData.removeResourcePipe(this);
        }
        
        setCurrentTime(GLOBAL_TIME);
    }
    
    @JsonIgnore
    public DronePort getDronePort() {
        return dronePort;
    }
    
    @JsonIgnore
    public Drone getAssignedDrone() {
        return assignedDrone;
    }
    
    @JsonIgnore
    public int getEstimatedDeliveryTime() {
        return estimatedDeliveryTime;
    }
    
    @JsonIgnore
    public boolean isDroneAssigned() {
        return isDroneAssigned;
    }
    
    @JsonIgnore
    public String getDestination() {
        try {
            java.lang.reflect.Field field = ResourcePipe.class.getDeclaredField("destination");
            field.setAccessible(true);
            return (String) field.get(this);
        } catch (Exception e) {
            return "";
        }
    }
    
    @Override
    public String toString() {
        return "Drone Pipe for " + getResource() + " to: " + getDestination() + 
               " using drone port: " + (dronePort != null ? dronePort.getName() : "unknown");
    }
} 