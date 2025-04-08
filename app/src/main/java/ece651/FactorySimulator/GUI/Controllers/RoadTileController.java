package ece651.FactorySimulator.GUI.Controllers;

import ece651.FactorySimulator.GUI.ControlPairs;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Text;

import java.io.IOException;

public class RoadTileController extends BaseTileController {
    // Enum for the different road directions
    public enum Direction {
        UP_IN, UP_OUT,
        DOWN_IN, DOWN_OUT,
        LEFT_IN, LEFT_OUT,
        RIGHT_IN, RIGHT_OUT
    }

    @FXML
    private StackPane rootPane;

    // Direction indicators
    @FXML
    private Text upIn;
    @FXML
    private Text upOut;
    @FXML
    private Text downIn;
    @FXML
    private Text downOut;
    @FXML
    private Text leftIn;
    @FXML
    private Text leftOut;
    @FXML
    private Text rightIn;
    @FXML
    private Text rightOut;

    // Placement mode flag
    private boolean inPlacementMode = false;

    @FXML
    public void initialize() {
        deactivateAllDirections();
    }

    // Methods to activate/deactivate direction indicators
    public void activateDirection(Direction direction) {
        Text indicator = getIndicatorForDirection(direction);
        if (indicator != null) {
            indicator.getStyleClass().add("active");
        }
    }

    public void deactivateDirection(Direction direction) {
        Text indicator = getIndicatorForDirection(direction);
        if (indicator != null) {
            indicator.getStyleClass().remove("active");
        }
    }

    public void deactivateAllDirections() {
        for (Direction direction : Direction.values()) {
            deactivateDirection(direction);
        }
    }

    public void setPlacementMode(boolean active) {
        inPlacementMode = active;
        if (active) {
            rootPane.getStyleClass().add("placement-mode");
        } else {
            rootPane.getStyleClass().remove("placement-mode");
        }
    }

    public boolean isInPlacementMode() {
        return inPlacementMode;
    }

    private Text getIndicatorForDirection(Direction direction) {
        switch (direction) {
            case UP_IN: return upIn;
            case UP_OUT: return upOut;
            case DOWN_IN: return downIn;
            case DOWN_OUT: return downOut;
            case LEFT_IN: return leftIn;
            case LEFT_OUT: return leftOut;
            case RIGHT_IN: return rightIn;
            case RIGHT_OUT: return rightOut;
            default: return null;
        }
    }

    public static ControlPairs<RoadTileController> createInstance() throws IOException {
        FXMLLoader loader = new FXMLLoader(RoadTileController.class.getResource("/ui/ucRoadTile.fxml"));
        Node node = loader.load();
        RoadTileController controller = loader.getController();
        return new ControlPairs<>(node, controller);
    }
}
