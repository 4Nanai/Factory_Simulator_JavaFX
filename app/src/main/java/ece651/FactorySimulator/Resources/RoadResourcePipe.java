package ece651.FactorySimulator.Resources;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Board.Path.Path;
import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Requests.Request;

/**
 * Represents a resource pipe that uses roads for transportation.
 * This class handles the transportation of resources via roads between buildings.
 */
public class RoadResourcePipe extends ResourcePipe {
    @JsonProperty("road_path")
    private Path roadPath;
    
    @JsonProperty("source_building_name")
    private String sourceBuildingName;
    
    @JsonProperty("target_building_name")
    private String targetBuildingName;
    
    @JsonIgnore
    private FactorySimulationData simulationData;
    
    /**
     * Default constructor for JSON deserialization.
     */
    public RoadResourcePipe() {
        super();
    }
    
    /**
     * Creates a new road resource pipe.
     * 
     * @param source The source building
     * @param destination The destination building
     * @param resourceName The resource being transported
     * @param roadPath The road path to follow
     */
    public RoadResourcePipe(Building source, Building destination, String resourceName, Path roadPath) {
        super();
        this.sourceBuildingName = source.getName();
        this.targetBuildingName = destination.getName();
        this.roadPath = roadPath;
        
        setResource(resourceName);
        setDestination(destination.getName());
        setStatus(PipeStatus.INITIALIZED);
        
        if (roadPath != null) {
            setCurrentPosition(roadPath.getStartPoint());
            
            // Set pipe length and latency
            int pipeLength = roadPath.getPathLength();
            setPipeLength(pipeLength);
            setPipeLatency(pipeLength + 1); // +1 for delivery time
            setPath(roadPath);
        }
    }
    
    /**
     * Creates a new road resource pipe from a request.
     * 
     * @param request The request containing resource and destination information
     * @param startPoint The starting coordinate
     * @param endPoint The ending coordinate
     * @param data The simulation data
     * @param roadPath The road path to follow
     */
    public RoadResourcePipe(Request request, Coordinate startPoint, Coordinate endPoint, FactorySimulationData data, Path roadPath) {
        super();
        setResource(request.getRecipeName());
        setDestination(request.getSourceFactoryName());
        setCurrentPosition(startPoint);
        setData(data);
        this.simulationData = data;
        setStatus(PipeStatus.INITIALIZED);
        this.roadPath = roadPath;
        this.sourceBuildingName = request.getTargetFactoryName();
        this.targetBuildingName = request.getSourceFactoryName();
        
        if (roadPath != null) {
            // Set pipe length and latency
            int pipeLength = roadPath.getPathLength();
            setPipeLength(pipeLength);
            setPipeLatency(pipeLength + 1); // +1 for delivery time
            setPath(roadPath);
        }
    }
    
    /**
     * Set the data when rebuilding the RoadResourcePipe.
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
            // Fall back to constructor if reflection fails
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
    
    private void setPipeLength(int length) {
        try {
            java.lang.reflect.Field field = ResourcePipe.class.getDeclaredField("pipeLength");
            field.setAccessible(true);
            field.set(this, length);
        } catch (Exception e) {
            // Fall back to constructor if reflection fails
        }
    }
    
    private void setPath(Path path) {
        try {
            java.lang.reflect.Field field = ResourcePipe.class.getDeclaredField("path");
            field.setAccessible(true);
            field.set(this, path);
        } catch (Exception e) {
            // Fall back to constructor if reflection fails
        }
    }
    
    private int getPipeLength() {
        try {
            java.lang.reflect.Field field = ResourcePipe.class.getDeclaredField("pipeLength");
            field.setAccessible(true);
            return (int) field.get(this);
        } catch (Exception e) {
            return 0;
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
    
    private Path getPath() {
        try {
            java.lang.reflect.Field field = ResourcePipe.class.getDeclaredField("path");
            field.setAccessible(true);
            return (Path) field.get(this);
        } catch (Exception e) {
            return null;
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
    
    @JsonIgnore
    public String getResource() {
        try {
            java.lang.reflect.Field field = ResourcePipe.class.getDeclaredField("resource");
            field.setAccessible(true);
            return (String) field.get(this);
        } catch (Exception e) {
            return "";
        }
    }
    
    @Override
    public String toString() {
        return "Road Pipe for " + getResource() + " to: " + getDestination();
    }
} 