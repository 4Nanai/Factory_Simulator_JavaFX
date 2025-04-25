package ece651.FactorySimulator.Resources;

import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Buildings.DronePort;
import ece651.FactorySimulator.Board.Path.Path;
import ece651.FactorySimulator.FactorySimulationData;

import java.util.List;
import java.util.Comparator;
import java.util.stream.Collectors;

/**
 * Manager class responsible for making decisions about how resources are transported between buildings.
 * Decides whether to use roads or drones based on availability and efficiency.
 */
public class ResourceTransportManager {
    private final FactorySimulationData data;
    
    /**
     * Creates a new ResourceTransportManager with the provided simulation data.
     * 
     * @param data The factory simulation data
     */
    public ResourceTransportManager(FactorySimulationData data) {
        this.data = data;
    }
    
    /**
     * Creates an appropriate resource pipe for transporting a resource between buildings.
     * Determines whether to use drone or road transportation based on availability and efficiency.
     * 
     * @param source The source building
     * @param destination The destination building
     * @param resource The resource to transport
     * @return A ResourcePipe to handle the transportation
     */
    public ResourcePipe createTransportPipe(Building source, Building destination, String resource) {
        // Check if drone transport is available and more efficient
        DronePort dronePort = findBestDronePort(source, destination);
        
        if (dronePort != null) {
            return new DroneResourcePipe(source, destination, resource, dronePort);
        } else {
            // Fall back to road transportation
            Path roadPath = data.getSimulationBoard().findPath(source.getCoordinate(), destination.getCoordinate());
            return new RoadResourcePipe(source, destination, resource, roadPath);
        }
    }
    
    /**
     * Finds the best drone port to use for transportation between two buildings.
     * Considers available drones and proximity to both source and destination.
     * 
     * @param source The source building
     * @param destination The destination building
     * @return The best drone port to use, or null if none are available/suitable
     */
    public DronePort findBestDronePort(Building source, Building destination) {
        // Get all drone ports that have both source and destination in range
        List<DronePort> eligibleDronePorts = data.getBuildings().stream()
            .filter(b -> b instanceof DronePort)
            .map(b -> (DronePort) b)
            .filter(dp -> dp.isInRange(source) && dp.isInRange(destination) && dp.hasDroneAvailable())
            .collect(Collectors.toList());
            
        if (eligibleDronePorts.isEmpty()) {
            return null;
        }
        
        // Find the drone port with the shortest combined distance to source and destination
        return eligibleDronePorts.stream()
            .min(Comparator.comparingInt(dp -> {
                int dxToSource = Math.abs(dp.getCoordinate().getRow() - source.getCoordinate().getRow());
                int dyToSource = Math.abs(dp.getCoordinate().getColumn() - source.getCoordinate().getColumn());
                int dxToDest = Math.abs(dp.getCoordinate().getRow() - destination.getCoordinate().getRow());
                int dyToDest = Math.abs(dp.getCoordinate().getColumn() - destination.getCoordinate().getColumn());
                return (dxToSource + dyToSource + dxToDest + dyToDest);
            }))
            .orElse(null);
    }
    
    /**
     * Determines whether drone transportation would be more efficient than road transportation.
     * 
     * @param source The source building
     * @param destination The destination building
     * @param dronePort The drone port to use
     * @return true if drone transportation would be more efficient, false otherwise
     */
    public boolean isDroneTransportMoreEfficient(Building source, Building destination, DronePort dronePort) {
        // Calculate road path length
        Path roadPath = data.getSimulationBoard().findPath(source.getCoordinate(), destination.getCoordinate());
        int roadPathLength = roadPath != null ? roadPath.getPathLength() : Integer.MAX_VALUE;
        
        // Calculate drone path length (drone port to source + source to destination + destination to drone port)
        int dxToSource = Math.abs(dronePort.getCoordinate().getRow() - source.getCoordinate().getRow());
        int dyToSource = Math.abs(dronePort.getCoordinate().getColumn() - source.getCoordinate().getColumn());
        int distanceToSource = dxToSource + dyToSource;
        
        int dxToTarget = Math.abs(source.getCoordinate().getRow() - destination.getCoordinate().getRow());
        int dyToTarget = Math.abs(source.getCoordinate().getColumn() - destination.getCoordinate().getColumn());
        int distanceToTarget = dxToTarget + dyToTarget;
        
        int dxToPort = Math.abs(destination.getCoordinate().getRow() - dronePort.getCoordinate().getRow());
        int dyToPort = Math.abs(destination.getCoordinate().getColumn() - dronePort.getCoordinate().getColumn());
        int distanceToPort = dxToPort + dyToPort;
        
        int totalDistance = distanceToSource + distanceToTarget + distanceToPort;
        int droneSpeed = 5;
        int droneTime = (int) Math.ceil((double) totalDistance / droneSpeed) + 2; // +2 for pickup and delivery
        
        return droneTime < roadPathLength;
    }
} 