package ece651.FactorySimulator.GUI.Controllers;

import ece651.FactorySimulator.Board.Path.Routes.RouteFlow;
import ece651.FactorySimulator.GUI.ControlPairs;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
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

    public void setDirectionIndicator(Direction direction, boolean isActive) {
        Text indicator = directionIndicators.get(direction);
        if (indicator != null) {
            if (isActive) {
                indicator.getStyleClass().add("active");
            } else {
                indicator.getStyleClass().remove("active");
            }
        }
    }

    public void activateDirection(Direction direction) {
        setDirectionIndicator(direction, true);
    }

    public void deactivateDirection(Direction direction) {
        setDirectionIndicator(direction, false);
    }

    public void deactivateAllDirections() {
        for (Direction direction : Direction.values()) {
            deactivateDirection(direction);
        }
    }

    public void setRouteDirection(RouteFlow directions) {
        setDirectionIndicator(Direction.UP_IN, directions.isNORTH_IN());
        setDirectionIndicator(Direction.UP_OUT, directions.isNORTH_OUT());
        setDirectionIndicator(Direction.DOWN_IN, directions.isSOUTH_IN());
        setDirectionIndicator(Direction.DOWN_OUT, directions.isSOUTH_OUT());
        setDirectionIndicator(Direction.LEFT_IN, directions.isWEST_IN());
        setDirectionIndicator(Direction.LEFT_OUT, directions.isWEST_OUT());
        setDirectionIndicator(Direction.RIGHT_IN, directions.isEAST_IN());
        setDirectionIndicator(Direction.RIGHT_OUT, directions.isEAST_OUT());
    }

    public static ControlPairs<RoadTileController> createInstance() {
        try {
            FXMLLoader loader = new FXMLLoader(RoadTileController.class.getResource("/ui/ucRoadTile.fxml"));
            Node node = loader.load();
            RoadTileController controller = loader.getController();
            return new ControlPairs<>(node, controller);
        }
        catch (IOException e) {
            return null;
        }
    }
}
