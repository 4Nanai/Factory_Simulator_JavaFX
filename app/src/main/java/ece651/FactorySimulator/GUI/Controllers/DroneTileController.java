package ece651.FactorySimulator.GUI.Controllers;

import ece651.FactorySimulator.GUI.ControlPairs;
import ece651.FactorySimulator.Resources.Drone;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.io.IOException;

/**
 * Controller for the drone tile UI component.
 * Handles drone animations and visual state.
 */
public class DroneTileController extends BaseTileController {
    @FXML
    private Circle droneBody;
    
    @FXML
    private Circle leftPropeller;
    
    @FXML
    private Circle rightPropeller;
    
    @FXML
    private Rectangle cargoIndicator;
    
    private Drone drone;
    private Timeline propellerAnimation;
    
    public DroneTileController(Drone drone) {
        this.drone = drone;
    }
    
    @FXML
    public void initialize() {
        // Setup propeller animation
        propellerAnimation = new Timeline(
            new KeyFrame(Duration.ZERO, 
                new KeyValue(leftPropeller.radiusProperty(), 3),
                new KeyValue(rightPropeller.radiusProperty(), 3)
            ),
            new KeyFrame(Duration.millis(250), 
                new KeyValue(leftPropeller.radiusProperty(), 5),
                new KeyValue(rightPropeller.radiusProperty(), 5)
            ),
            new KeyFrame(Duration.millis(500), 
                new KeyValue(leftPropeller.radiusProperty(), 3),
                new KeyValue(rightPropeller.radiusProperty(), 3)
            )
        );
        propellerAnimation.setCycleCount(Timeline.INDEFINITE);
        propellerAnimation.play();
        
        // Show/hide cargo indicator based on drone state
        updateCargoStatus();
    }
    
    /**
     * Updates the cargo indicator visibility based on whether the drone is carrying cargo.
     */
    private void updateCargoStatus() {
        boolean isCarrying = drone.getCarryingResource() != null;
        cargoIndicator.setVisible(isCarrying);
    }
    
    /**
     * Updates the drone's visual state when its state changes.
     * 
     * @param newDrone The updated drone object
     */
    public void updateDrone(Drone newDrone) {
        this.drone = newDrone;
        
        // Update on JavaFX thread to ensure thread safety
        Platform.runLater(() -> {
            updateCargoStatus();
            
            // Adjust animation speed based on drone state
            boolean isMoving = drone.getState() != Drone.DroneState.IDLE;
            if (isMoving && propellerAnimation.getRate() < 2.0) {
                propellerAnimation.setRate(2.0);  // Faster during flight
            } else if (!isMoving && propellerAnimation.getRate() > 1.0) {
                propellerAnimation.setRate(1.0);  // Normal when idle
            }
        });
    }
    
    /**
     * Stops the animation when the drone is no longer needed.
     */
    public void cleanup() {
        if (propellerAnimation != null) {
            propellerAnimation.stop();
        }
    }
    
    /**
     * Factory method to create a new DroneTileController instance.
     * 
     * @param drone The drone to visualize
     * @return A ControlPairs object containing the created node and controller
     */
    public static ControlPairs<DroneTileController> createInstance(Drone drone) {
        try {
            FXMLLoader loader = new FXMLLoader(DroneTileController.class.getResource("/ui/ucDroneTile.fxml"));
            loader.setControllerFactory(param -> new DroneTileController(drone));
            Node node = loader.load();
            DroneTileController controller = loader.getController();
            return new ControlPairs<>(node, controller);
        }
        catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
} 