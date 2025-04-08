package ece651.FactorySimulator.GUI.Controllers;

import ece651.FactorySimulator.GUI.ControlPairs;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Text;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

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
    private Text up_in;
    @FXML
    private Text up_out;
    @FXML
    private Text down_in;
    @FXML
    private Text down_out;
    @FXML
    private Text left_in;
    @FXML
    private Text left_out;
    @FXML
    private Text right_in;
    @FXML
    private Text right_out;

    private Map<Direction, Text> directionIndicators;

    // Placement mode flag
    private boolean inPlacementMode = false;

    private void initiaizeDirectionIndicators() {
        directionIndicators = new HashMap<>();
        directionIndicators.put(Direction.UP_IN, up_in);
        directionIndicators.put(Direction.UP_OUT, up_out);
        directionIndicators.put(Direction.DOWN_IN, down_in);
        directionIndicators.put(Direction.DOWN_OUT, down_out);
        directionIndicators.put(Direction.LEFT_IN, left_in);
        directionIndicators.put(Direction.LEFT_OUT, left_out);
        directionIndicators.put(Direction.RIGHT_IN, right_in);
        directionIndicators.put(Direction.RIGHT_OUT, right_out);
    }

    @FXML
    public void initialize() {
        initiaizeDirectionIndicators();
        deactivateAllDirections();
    }

    public void activateDirection(Direction direction) {
        Text indicator = directionIndicators.get(direction);
        if (indicator != null) {
            indicator.getStyleClass().add("active");
        }
    }

    public void deactivateDirection(Direction direction) {
        Text indicator = directionIndicators.get(direction);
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

    public static ControlPairs<RoadTileController> createInstance() throws IOException {
        FXMLLoader loader = new FXMLLoader(RoadTileController.class.getResource("/ui/ucRoadTile.fxml"));
        Node node = loader.load();
        RoadTileController controller = loader.getController();
        return new ControlPairs<>(node, controller);
    }
}
