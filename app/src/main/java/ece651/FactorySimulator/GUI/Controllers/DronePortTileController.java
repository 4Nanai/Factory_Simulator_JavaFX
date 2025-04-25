package ece651.FactorySimulator.GUI.Controllers;

import ece651.FactorySimulator.Buildings.DronePort;
import ece651.FactorySimulator.GUI.ControlPairs;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import java.io.IOException;

/**
 * Controller for the DronePort tile UI component.
 * Displays the drone port name, available drones, and capacity.
 */
public class DronePortTileController extends BaseTileController {
    @FXML
    private Label dronePortNameLabel;
    
    @FXML
    private Circle droneIndicator;
    
    @FXML
    private Label droneCapacityLabel;

    private String dronePortName;
    private int droneCount;
    private int droneCapacity;
    private boolean isConstructingDrone;

    public DronePortTileController(String dronePortName, int droneCount, int droneCapacity, boolean isConstructingDrone) {
        this.dronePortName = dronePortName;
        this.droneCount = droneCount;
        this.droneCapacity = droneCapacity;
        this.isConstructingDrone = isConstructingDrone;
    }

    /**
     * Initializes the UI components with the drone port information.
     */
    @FXML
    public void initialize() {
        dronePortNameLabel.setText(dronePortName);
        updateDroneStatus();
    }
    
    /**
     * Updates the drone indicator color and capacity label.
     */
    private void updateDroneStatus() {
        droneCapacityLabel.setText(droneCount + "/" + droneCapacity);
        
        // Change color based on drone availability and construction status
        if (isConstructingDrone) {
            droneIndicator.setFill(Color.ORANGE);
        } else if (droneCount > 0) {
            droneIndicator.setFill(Color.LIGHTGREEN);
        } else {
            droneIndicator.setFill(Color.RED);
        }
    }
    
    /**
     * Updates the drone count and construction status.
     * 
     * @param droneCount The current number of drones
     * @param isConstructingDrone Whether a drone is being constructed
     */
    public void updateDroneInfo(int droneCount, boolean isConstructingDrone) {
        this.droneCount = droneCount;
        this.isConstructingDrone = isConstructingDrone;
        updateDroneStatus();
    }

    /**
     * Factory method to create a new DronePortTileController instance from a DronePort.
     * 
     * @param dronePort The DronePort to create a tile for
     * @return A ControlPairs object containing the created node and controller
     */
    public static ControlPairs<DronePortTileController> createInstance(DronePort dronePort) {
        try {
            FXMLLoader loader = new FXMLLoader(DronePortTileController.class.getResource("/ui/ucDronePortTile.fxml"));
            loader.setControllerFactory(param -> new DronePortTileController(
                dronePort.getName(), 
                dronePort.getDroneCount(), 
                dronePort.getDroneCapacity(),
                dronePort.isConstructingDrone()
            ));
            Node node = loader.load();
            DronePortTileController controller = loader.getController();
            return new ControlPairs<>(node, controller);
        }
        catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
} 